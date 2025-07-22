package com.example.gymprogress.ui.events

import com.example.gymprogress.ui.state.DateFilter

sealed interface HistoryEvent {
    object LoadSessions: HistoryEvent
    data class FilerSessions(val filter: DateFilter): HistoryEvent
    //refrescar manualmente:
    // object RefreshSessions : HistoryEvent
    //acciones por sesión, como eliminar o ver detalle:
    // data class ViewSessionDetails(val sessionId: String) : HistoryEvent
    // data class DeleteSession(val sessionId: String) : HistoryEvent
}