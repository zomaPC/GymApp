package com.example.gymprogress.ui.events

import com.example.gymprogress.ui.state.DateFilter

sealed interface HistoryEvent {
    object LoadSessions: HistoryEvent
    data class FilerSessions(val filter: DateFilter): HistoryEvent

    data class DeleteSession(val sessionId: String) : HistoryEvent
}