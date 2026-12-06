package com.raulcatalinas.cakeday.widgets.models

import com.raulcatalinas.cakeday.shared.models.BirthdayModel

sealed interface BirthdaysWidgetState {
    data object Loading : BirthdaysWidgetState

    data class Success(
        val birthdays: List<BirthdayModel>
    ) : BirthdaysWidgetState

    data object Error : BirthdaysWidgetState
}