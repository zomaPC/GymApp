package com.example.gymprogress.ui.events

sealed class PrScreenEvent {
    data class DeleteSession(val sessionId: String) : PrScreenEvent()
}
