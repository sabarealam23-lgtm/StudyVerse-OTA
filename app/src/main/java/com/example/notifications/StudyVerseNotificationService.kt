package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.util.Log
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.R
import com.example.calling.CallSessionDoc
import com.example.calling.FirestoreCallSignaling
import com.example.data.preferences.StudyVersePreferences
import com.example.data.repository.FirestoreFriendsChatRepository
import com.example.data.repository.FirestoreUserProfileRepository
import com.example.data.repository.isIncomingCallFresh
import com.example.data.repository.isMissedOrCancelledCallStatus
import com.example.data.repository.observeAllCalleeCallsFromFirestore
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * Persistent foreground listener service while a user is signed in.
 * Keeps Firestore call and message listeners alive on Android / Xiaomi HyperOS
 * when backgrounded or locked, driving ringtone, vibration, and CallStyle alerts.
 */
class StudyVerseNotificationService : Service(), LifecycleOwner {

    private lateinit var lifecycleRegistry: LifecycleRegistry
    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    private val auth: FirebaseAuth by lazy { Firebase.auth }
    private val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(
            applicationContext.getString(R.string.firestore_database_id)
        )
    }
    private val chatRepository by lazy { FirestoreFriendsChatRepository(firestore, auth) }
    private val userProfileRepository by lazy { FirestoreUserProfileRepository(firestore, auth) }
    private val callSignaling by lazy { FirestoreCallSignaling(firestore, auth) }
    private val preferences by lazy { StudyVersePreferences(applicationContext) }
    private val tracker = LiveNotificationTracker()

    private var observerJob: Job? = null
    private var lastPostedCallNotificationId: String? = null
    private var activeObservedCallId: String? = null
    private val peerPhotoUrlCache = ConcurrentHashMap<String, String>()
    private val inFlightRingingAckIds = ConcurrentHashMap.newKeySet<String>()
    private val lastDeliveryAckElapsedMs = AtomicLong(0L)
    private var screenPresenceReceiver: BroadcastReceiver? = null
    private var registeredNetworkCallback: ConnectivityManager.NetworkCallback? = null

    @Volatile
    private var lastRingingCallSession: CallSessionDoc? = null

    private val processLifecycleObserver = LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_STOP) {
            val ringing = lastRingingCallSession
            if (ringing != null && lastPostedCallNotificationId != ringing.id) {
                lastPostedCallNotificationId = ringing.id
                StudyVerseNotificationContract.dispatchIncomingCallNotification(this, ringing)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        AppVisibilityTracker.bindAppContext(applicationContext)
        lifecycleRegistry = LifecycleRegistry(this)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        promoteToForeground()
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
        runCatching {
            ProcessLifecycleOwner.get().lifecycle.addObserver(processLifecycleObserver)
        }
        registerDeliverySyncSignals()
        startObservers()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        promoteToForeground()
        when (intent?.action) {
            StudyVerseNotificationContract.ACTION_STOP_LISTENER_SERVICE -> {
                stopAllAlertsAndSelf()
                return START_NOT_STICKY
            }

            StudyVerseNotificationContract.ACTION_DECLINE_CALL -> {
                val callId = intent.getStringExtra(StudyVerseNotificationContract.EXTRA_INCOMING_CALL_ID)
                    .orEmpty()
                AppVisibilityTracker.markCallHandledLocally(callId)
                IncomingCallRinger.stopRinging(callId.ifBlank { null })
                StudyVerseNotificationContract.cancelIncomingCallNotification(this)
                lastPostedCallNotificationId = null
                activeObservedCallId = null
                lastRingingCallSession = null
                if (callId.isNotBlank()) {
                    lifecycleScope.launch {
                        runCatching { callSignaling.declineCall(callId) }
                    }
                }
            }

            else -> {
                if (auth.currentUser == null) {
                    stopAllAlertsAndSelf()
                    return START_NOT_STICKY
                }
                startObservers()
            }
        }
        return START_STICKY
    }

    private fun promoteToForeground() {
        StudyVerseNotificationContract.ensureNotificationChannels(this)
        val notification = StudyVerseNotificationContract.buildForegroundServiceNotification(this)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceCompat.startForeground(
                    this,
                    StudyVerseNotificationContract.FOREGROUND_SERVICE_NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(
                    StudyVerseNotificationContract.FOREGROUND_SERVICE_NOTIFICATION_ID,
                    notification
                )
            }
        }.onFailure { err ->
            Log.w(TAG, "Unable to promote listener service to foreground", err)
        }
    }

    private fun stopAllAlertsAndSelf() {
        observerJob?.cancel()
        observerJob = null
        tracker.reset(null)
        IncomingCallRinger.stopRinging()
        StudyVerseNotificationContract.cancelIncomingCallNotification(this)
        lastPostedCallNotificationId = null
        activeObservedCallId = null
        lastRingingCallSession = null
        runCatching {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        }
        stopSelf()
    }

    private fun startObservers() {
        if (observerJob?.isActive == true) return
        observerJob = lifecycleScope.launch {
            launch {
                preferences.notifyWithChatPreview.collect { showPreview ->
                    AppVisibilityTracker.notifyWithChatPreview = showPreview
                }
            }

            authUidFlow().collectLatest { uid ->
                if (uid.isNullOrBlank()) {
                    tracker.reset(null)
                    IncomingCallRinger.stopRinging()
                    StudyVerseNotificationContract.cancelIncomingCallNotification(this@StudyVerseNotificationService)
                    lastPostedCallNotificationId = null
                    activeObservedCallId = null
                    lastRingingCallSession = null
                    return@collectLatest
                }

                tracker.reset(uid)
                coroutineScope {
                    launch {
                        chatRepository.observeConversations(uid)
                            .catch { err ->
                                val fsErr = generateSequence(err) { it.cause }
                                    .filterIsInstance<FirebaseFirestoreException>()
                                    .firstOrNull()
                                if (fsErr == null && err is CancellationException) throw err
                                Log.w(TAG, "Background conversations listener error", fsErr ?: err)
                            }
                            .collect { conversations ->
                                val hasIncomingPeerMessage = conversations.any { convo ->
                                    convo.lastMessageSenderUid.isNotBlank() &&
                                        convo.lastMessageSenderUid != uid &&
                                        convo.lastMessageText.isNotBlank()
                                }
                                if (hasIncomingPeerMessage) {
                                    acknowledgeDeliverySyncIfInteractiveAndOnline(uid, forceMinIntervalMs = 1_500L)
                                }
                                val alerts = tracker.onConversationsSnapshot(
                                    uid = uid,
                                    conversations = conversations,
                                    activeConversationId = if (
                                        AppVisibilityTracker.isAppInForeground() &&
                                        AppVisibilityTracker.isDeviceInteractive(this@StudyVerseNotificationService) &&
                                        !AppVisibilityTracker.isScreenLocked(this@StudyVerseNotificationService)
                                    ) {
                                        AppVisibilityTracker.activeConversationId
                                    } else {
                                        null
                                    }
                                )
                                alerts.forEach { alert ->
                                    val viewingChat = AppVisibilityTracker.isUserActivelyViewingConversation(
                                        this@StudyVerseNotificationService,
                                        alert.conversationId
                                    )
                                    if (!viewingChat) {
                                        launch {
                                            val photoUrl = alert.senderPhotoUrl ?: resolvePeerPhotoUrl(alert.senderUid)
                                            StudyVerseNotificationContract.dispatchLocalNotificationWithAvatar(
                                                context = this@StudyVerseNotificationService,
                                                alert = alert.copy(senderPhotoUrl = photoUrl),
                                                showChatPreview = AppVisibilityTracker.notifyWithChatPreview,
                                                currentUserUid = uid,
                                                currentUserName = auth.currentUser?.displayName
                                            )
                                        }
                                    }
                                }
                            }
                    }

                    launch {
                        chatRepository.observeFriendRequests(uid)
                            .catch { err ->
                                val fsErr = generateSequence(err) { it.cause }
                                    .filterIsInstance<FirebaseFirestoreException>()
                                    .firstOrNull()
                                if (fsErr == null && err is CancellationException) throw err
                                Log.w(TAG, "Background requests listener error", fsErr ?: err)
                            }
                            .collect { requests ->
                                val alerts = tracker.onFriendRequestsSnapshot(uid, requests)
                                alerts.forEach { alert ->
                                    if (!AppVisibilityTracker.isAppInForeground() ||
                                        !AppVisibilityTracker.isDeviceInteractive(this@StudyVerseNotificationService) ||
                                        AppVisibilityTracker.isScreenLocked(this@StudyVerseNotificationService)
                                    ) {
                                        launch {
                                            val photoUrl = alert.senderPhotoUrl ?: resolvePeerPhotoUrl(alert.senderUid)
                                            StudyVerseNotificationContract.dispatchLocalNotificationWithAvatar(
                                                context = this@StudyVerseNotificationService,
                                                alert = alert.copy(senderPhotoUrl = photoUrl),
                                                showChatPreview = true,
                                                currentUserUid = uid,
                                                currentUserName = auth.currentUser?.displayName
                                            )
                                        }
                                    }
                                }
                            }
                    }

                    launch {
                        val trackedRingingCalls = mutableMapOf<String, CallSessionDoc>()
                        val postedMissedCallIds = mutableSetOf<String>()
                        val tickerFlow = flow {
                            while (true) {
                                emit(System.currentTimeMillis())
                                delay(5_000L)
                            }
                        }
                        combine(
                            observeAllCalleeCallsFromFirestore(firestore, auth, uid),
                            tickerFlow
                        ) { allCalleeCalls, nowMs ->
                            allCalleeCalls to nowMs
                        }.collect { (allCalleeCalls, nowMs) ->
                            val callsById = allCalleeCalls
                                .filter { it.id.isNotBlank() && it.calleeUid == uid }
                                .associateBy { it.id }

                            // Detect ringing calls that transitioned to missed/cancelled without being answered
                            callsById.values.forEach { call ->
                                when {
                                    isMissedOrCancelledCallStatus(call.status) -> {
                                        val wasRinging = trackedRingingCalls.remove(call.id) != null
                                        if (wasRinging &&
                                            call.id !in AppVisibilityTracker.handledCallIds &&
                                            postedMissedCallIds.add(call.id)
                                        ) {
                                            IncomingCallRinger.stopRinging(call.id)
                                            if (lastPostedCallNotificationId == call.id) {
                                                StudyVerseNotificationContract.cancelIncomingCallNotification(
                                                    this@StudyVerseNotificationService
                                                )
                                                lastPostedCallNotificationId = null
                                            }
                                            val isAwayOrOutsideChat = !AppVisibilityTracker.isAppInForeground() ||
                                                !AppVisibilityTracker.isDeviceInteractive(this@StudyVerseNotificationService) ||
                                                AppVisibilityTracker.isScreenLocked(this@StudyVerseNotificationService) ||
                                                !AppVisibilityTracker.isUserActivelyViewingConversation(
                                                    this@StudyVerseNotificationService,
                                                    call.conversationId
                                                )
                                            if (isAwayOrOutsideChat) {
                                                launch {
                                                    val callerPhotoUrl = resolvePeerPhotoUrl(call.callerUid)
                                                    StudyVerseNotificationContract.dispatchMissedCallNotificationWithAvatar(
                                                        context = this@StudyVerseNotificationService,
                                                        call = call,
                                                        callerPhotoUrl = callerPhotoUrl
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    call.status == CallSessionDoc.STATUS_ACCEPTED ||
                                        call.status == CallSessionDoc.STATUS_DECLINED ||
                                        call.status == CallSessionDoc.STATUS_ENDED -> {
                                        trackedRingingCalls.remove(call.id)
                                    }

                                    call.status == CallSessionDoc.STATUS_CALLING ||
                                        call.status == CallSessionDoc.STATUS_RINGING -> {
                                        if (isIncomingCallFresh(call, nowMs)) {
                                            trackedRingingCalls[call.id] = call
                                            if (call.status == CallSessionDoc.STATUS_CALLING &&
                                                inFlightRingingAckIds.add(call.id)
                                            ) {
                                                launch {
                                                    try {
                                                        callSignaling.acknowledgeIncomingCallRinging(call.id)
                                                    } finally {
                                                        inFlightRingingAckIds.remove(call.id)
                                                    }
                                                }
                                            }
                                        } else {
                                            trackedRingingCalls.remove(call.id)
                                        }
                                    }
                                }
                            }

                            val ringingCalls = trackedRingingCalls.values.filter {
                                it.id in callsById && isIncomingCallFresh(it, nowMs)
                            }
                            val latestRinging = ringingCalls.maxByOrNull {
                                it.createdAt?.seconds ?: it.updatedAt?.seconds ?: Long.MAX_VALUE
                            }
                            if (latestRinging == null) {
                                val clearedCallId = activeObservedCallId
                                activeObservedCallId = null
                                lastRingingCallSession = null
                                if (clearedCallId != null) {
                                    IncomingCallRinger.stopRinging(clearedCallId)
                                }
                                if (lastPostedCallNotificationId != null) {
                                    StudyVerseNotificationContract.cancelIncomingCallNotification(
                                        this@StudyVerseNotificationService
                                    )
                                    lastPostedCallNotificationId = null
                                }
                            } else {
                                activeObservedCallId = latestRinging.id
                                lastRingingCallSession = latestRinging
                                IncomingCallRinger.startRinging(
                                    this@StudyVerseNotificationService,
                                    latestRinging.id
                                )
                                val shouldPostFullScreen = !AppVisibilityTracker.isAppInForeground() ||
                                    !AppVisibilityTracker.isDeviceInteractive(this@StudyVerseNotificationService) ||
                                    AppVisibilityTracker.isScreenLocked(this@StudyVerseNotificationService)
                                if (shouldPostFullScreen && lastPostedCallNotificationId != latestRinging.id) {
                                    lastPostedCallNotificationId = latestRinging.id
                                    StudyVerseNotificationContract.dispatchIncomingCallNotification(
                                        this@StudyVerseNotificationService,
                                        latestRinging
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun resolvePeerPhotoUrl(peerUid: String?): String? {
        if (peerUid.isNullOrBlank()) return null
        peerPhotoUrlCache[peerUid]?.let { cached ->
            return cached.ifBlank { null }
        }
        val fetched = withTimeoutOrNull(1_000L) {
            runCatching {
                val doc = firestore.collection("user_directory").document(peerUid).get().await()
                doc.getString("photoUrl")?.trim().orEmpty()
            }.getOrDefault("")
        }
        if (fetched != null) {
            peerPhotoUrlCache[peerUid] = fetched
            return fetched.ifBlank { null }
        }
        return null
    }

    private fun authUidFlow() = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.uid)
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser?.uid)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    @SuppressLint("MissingPermission")
    private fun registerDeliverySyncSignals() {
        if (screenPresenceReceiver == null) {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    when (intent?.action) {
                        Intent.ACTION_SCREEN_ON,
                        Intent.ACTION_USER_PRESENT -> {
                            AppVisibilityTracker.notifyVisibilityChanged()
                            val uid = auth.currentUser?.uid
                            if (!uid.isNullOrBlank()) {
                                acknowledgeDeliverySyncIfInteractiveAndOnline(uid, forceMinIntervalMs = 1_500L)
                            }
                        }
                    }
                }
            }
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
            }
            runCatching {
                ContextCompat.registerReceiver(
                    this,
                    receiver,
                    filter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
                screenPresenceReceiver = receiver
            }.onFailure { err ->
                Log.w(TAG, "Unable to register screen delivery receiver", err)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N &&
            registeredNetworkCallback == null &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_NETWORK_STATE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            runCatching {
                val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return@runCatching
                val callback = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        val uid = auth.currentUser?.uid ?: return
                        acknowledgeDeliverySyncIfInteractiveAndOnline(uid, forceMinIntervalMs = 1_500L)
                    }
                }
                cm.registerDefaultNetworkCallback(callback)
                registeredNetworkCallback = callback
            }.onFailure { err ->
                Log.w(TAG, "Unable to register delivery sync network callback", err)
            }
        }
    }

    private fun unregisterDeliverySyncSignals() {
        screenPresenceReceiver?.let { receiver ->
            runCatching { unregisterReceiver(receiver) }
            screenPresenceReceiver = null
        }
        registeredNetworkCallback?.let { callback ->
            runCatching {
                val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                cm?.unregisterNetworkCallback(callback)
            }
            registeredNetworkCallback = null
        }
    }

    private fun acknowledgeDeliverySyncIfInteractiveAndOnline(
        uid: String,
        forceMinIntervalMs: Long = 2_000L
    ) {
        if (uid.isBlank()) return
        if (!AppVisibilityTracker.isDeviceInteractive(this)) return
        if (!AppVisibilityTracker.isNetworkConnected(this)) return
        val nowElapsed = SystemClock.elapsedRealtime()
        val prevElapsed = lastDeliveryAckElapsedMs.get()
        if (nowElapsed - prevElapsed < forceMinIntervalMs) return
        if (!lastDeliveryAckElapsedMs.compareAndSet(prevElapsed, nowElapsed)) return
        lifecycleScope.launch {
            runCatching { userProfileRepository.acknowledgeDeliverySync(uid) }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        unregisterDeliverySyncSignals()
        runCatching {
            ProcessLifecycleOwner.get().lifecycle.removeObserver(processLifecycleObserver)
        }
        observerJob?.cancel()
        activeObservedCallId?.let { IncomingCallRinger.stopRinging(it) }
        activeObservedCallId = null
        lastRingingCallSession = null
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        super.onDestroy()
    }

    companion object {
        private const val TAG = "StudyVerseNotifSvc"

        fun startIfSignedIn(context: Context) {
            if (Firebase.auth.currentUser == null) return
            val appContext = context.applicationContext
            val intent = Intent(appContext, StudyVerseNotificationService::class.java)
            runCatching {
                ContextCompat.startForegroundService(appContext, intent)
            }.onFailure { err ->
                Log.w(TAG, "Unable to start foreground listener service", err)
            }
        }

        fun stop(context: Context) {
            val appContext = context.applicationContext
            runCatching {
                appContext.stopService(Intent(appContext, StudyVerseNotificationService::class.java))
            }
        }
    }
}
