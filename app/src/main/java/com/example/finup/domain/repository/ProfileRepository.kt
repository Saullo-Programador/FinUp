package com.example.finup.domain.repository

import com.example.finup.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun observeProfile(): Flow<UserProfile>
    suspend fun save(profile: UserProfile)
}
