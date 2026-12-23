package com.example.finup.data.mapper

import com.example.finup.data.local.entity.NotificationEntity
import com.example.finup.domain.model.AppNotification

fun NotificationEntity.toDomain(): AppNotification = AppNotification(
    id = id,
    packageName = packageName,
    bankName = bankName,
    title = title,
    content = content,
    timestamp = timestamp,
    isRead = isRead,
)

fun AppNotification.toEntity(): NotificationEntity = NotificationEntity(
    id = id,
    packageName = packageName,
    bankName = bankName,
    title = title,
    content = content,
    timestamp = timestamp,
    isRead = isRead,
)
