package com.example.finup.presentation.profile

import com.example.finup.domain.model.UserProfile

data class ProfileUiState(
    val profile: UserProfile = UserProfile("", "", ""),
    val isEditing: Boolean = false,
    val draftName: String = "",
    val draftEmail: String = "",
    val draftPhone: String = "",
    val error: String? = null,
    val isSaving: Boolean = false,
)
