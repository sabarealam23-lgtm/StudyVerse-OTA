package com.example.core.model

enum class AuthMode {
    SIGN_IN,
    REGISTER,
    FORGOT_PASSWORD
}

sealed interface AuthSessionState {
    data object Unauthenticated : AuthSessionState
    data class Authenticated(
        val uid: String,
        val displayName: String,
        val email: String,
        val photoUrl: String? = null,
        val isEmailVerified: Boolean = false,
        val createdAtMillis: Long? = null
    ) : AuthSessionState
}

sealed interface AuthResult {
    data class Success(val session: AuthSessionState.Authenticated) : AuthResult
    data object Cancelled : AuthResult
    data class ProviderNotConfigured(val message: String) : AuthResult
    data class ValidationError(val message: String) : AuthResult
    data class Error(val message: String) : AuthResult
}

enum class FriendInboxTab(val label: String) {
    DIRECT_MESSAGES("Chats"),
    REQUESTS("Requests"),
    FIND_PEERS("Find Peers")
}

enum class ReelFeedTab(val label: String) {
    FOR_YOU("For You"),
    EXAM_SHORTS("Exam Shorts"),
    QUICK_CONCEPTS("Quick Concepts")
}

enum class CameraCaptureMode(val label: String, val hint: String) {
    SOLVE_DOUBT("Solve Doubt", "Frame a math, science, or exam question to send to AI Tutor"),
    SCAN_NOTES("Scan Notes", "Capture handwritten or printed notes cleanly"),
    TEXT_EXTRACT("Text Capture", "Align printed paragraphs inside the frame")
}
