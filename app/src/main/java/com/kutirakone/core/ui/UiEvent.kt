package com.kutirakone.core.ui

sealed class UiEvent {
    data class ShowSnackbar(val message: String) : UiEvent()
    object NavigateUp : UiEvent()
}
