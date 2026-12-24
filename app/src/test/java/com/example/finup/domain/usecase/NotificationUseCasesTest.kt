package com.example.finup.domain.usecase

import com.example.finup.testing.FakeNotificationRepository
import com.example.finup.testing.testNotification
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationUseCasesTest {

    @Test
    fun `getNotifications emite notificacoes do repositorio`() = runTest {
        val repo = FakeNotificationRepository(initial = listOf(testNotification("n1")))
        val useCase = GetNotificationsUseCase(repo)

        assertEquals(listOf("n1"), useCase().first().map { it.id })
    }

    @Test
    fun `markNotificationsRead marca uma e todas`() = runTest {
        val repo = FakeNotificationRepository(
            initial = listOf(testNotification("n1"), testNotification("n2")),
        )
        val useCase = MarkNotificationsReadUseCase(repo)

        useCase.markOne("n1")
        assertTrue(repo.items["n1"]!!.isRead)
        assertFalse(repo.items["n2"]!!.isRead)

        useCase.markAll()
        assertTrue(repo.items.values.all { it.isRead })
    }

    @Test
    fun `removeNotification remove apenas a notificacao informada`() = runTest {
        val repo = FakeNotificationRepository(
            initial = listOf(testNotification("n1"), testNotification("n2")),
        )

        RemoveNotificationUseCase(repo)("n1")

        assertNull(repo.items["n1"])
        assertNotNull(repo.items["n2"])
    }

    @Test
    fun `clearNotifications limpa todo o historico`() = runTest {
        val repo = FakeNotificationRepository(
            initial = listOf(testNotification("n1"), testNotification("n2")),
        )

        ClearNotificationsUseCase(repo)()

        assertTrue(repo.items.isEmpty())
        assertTrue(GetNotificationsUseCase(repo)().first().isEmpty())
    }

    @Test
    fun `pruneNotifications remove registros antigos e limita a quantidade`() = runTest {
        val now = System.currentTimeMillis()
        val cutoff = 30L * 24 * 60 * 60 * 1000
        val recent = now - 1000L
        val old = now - cutoff - 5_000L
        val repo = FakeNotificationRepository(
            initial = listOf(
                testNotification("antiga", timestamp = old),
                testNotification("recente-1", timestamp = recent - 2_000L),
                testNotification("recente-2", timestamp = recent - 1_000L),
                testNotification("recente-3", timestamp = recent),
            ),
        )

        PruneNotificationsUseCase(repo)()

        assertNull(repo.items["antiga"])
        assertEquals(
            setOf("recente-1", "recente-2", "recente-3"),
            repo.items.keys,
        )
        assertEquals(SaveNotificationUseCase.MAX_STORED_NOTIFICATIONS, repo.lastPrune?.second)
    }
}
