package com.example.finup.data.repository

import com.example.finup.data.local.database.ProfileDao
import com.example.finup.data.local.entity.UserProfileEntity
import com.example.finup.domain.model.UserProfile
import com.example.finup.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val profileDao: ProfileDao,
) : ProfileRepository {

    override fun observeProfile(): Flow<UserProfile> =
        profileDao.observe().map { entity ->
            entity?.let { UserProfile(it.name, it.email, it.phone) } ?: UserProfile("", "", "")
        }

    override suspend fun save(profile: UserProfile) {
        profileDao.upsert(
            UserProfileEntity(
                name = profile.name.trim(),
                email = profile.email.trim(),
                phone = profile.phone.trim(),
            )
        )
    }
}
