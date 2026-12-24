package com.example.finup.data.mapper

import com.example.finup.data.local.entity.CategoryEntity
import com.example.finup.data.local.entity.GoalEntity
import com.example.finup.data.local.entity.NotificationEntity
import com.example.finup.data.local.entity.TransactionEntity
import com.example.finup.domain.model.CategoryIconKey
import com.example.finup.domain.model.CategoryTransaction
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.Goal
import com.example.finup.domain.model.GoalIcon
import com.example.finup.domain.model.TransactionType
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class EntityMappersTest {

    @Test
    fun `transaction faz roundtrip entre entity e domain`() {
        val domain = FinancialTransaction(
            id = "tx-1",
            sourceNotificationId = "notif-1",
            bankName = "Nubank",
            packageName = "com.nu.production",
            amountCents = 12345L,
            type = TransactionType.INCOME,
            merchant = "Maria",
            description = "Pix recebido",
            timestamp = 1000L,
            rawTitle = "Pix",
            rawContent = "Você recebeu R$ 123,45",
        )

        val entity = domain.toEntity()

        assertEquals("INCOME", entity.type)
        assertEquals(domain, entity.toDomain())
    }

    @Test
    fun `transaction com tipo invalido cai para EXPENSE`() {
        val entity = TransactionEntity(
            id = "tx-2",
            sourceNotificationId = "tx-2",
            bankName = "Inter",
            packageName = "br.com.intermedium",
            amountCents = 500L,
            type = "INVALIDO",
            merchant = "Loja",
            description = "Compra",
            timestamp = 0L,
            rawTitle = "",
            rawContent = "",
        )

        assertEquals(TransactionType.EXPENSE, entity.toDomain().type)
    }

    @Test
    fun `notification preserva estado de leitura no roundtrip`() {
        val entity = NotificationEntity(
            id = "n1",
            packageName = "com.nu.production",
            bankName = "Nubank",
            title = "Pix",
            content = "Recebido",
            timestamp = 999L,
            isRead = true,
        )

        assertEquals(entity, entity.toDomain().toEntity())
        assertEquals(true, entity.toDomain().isRead)
    }

    @Test
    fun `goal faz roundtrip com deadline e icone`() {
        val goal = Goal(
            id = "g1",
            name = "Viagem",
            icon = GoalIcon.TRAVEL,
            deadline = LocalDate.of(2026, 12, 31),
            savedCents = 5000L,
            targetCents = 20_000L,
        )

        val entity = goal.toEntity(createdAt = 123L)

        assertEquals("TRAVEL", entity.iconKey)
        assertEquals(LocalDate.of(2026, 12, 31).toEpochDay(), entity.deadlineEpochDay)
        assertEquals(123L, entity.createdAt)
        assertEquals(goal, entity.toDomain())
    }

    @Test
    fun `goal com icone invalido cai para STAR e deadline nulo`() {
        val entity = GoalEntity(
            id = "g2",
            name = "Reserva",
            iconKey = "DESCONHECIDO",
            deadlineEpochDay = null,
            savedCents = 0L,
            targetCents = 1000L,
            createdAt = 0L,
        )

        val domain = entity.toDomain()

        assertEquals(GoalIcon.STAR, domain.icon)
        assertEquals(null, domain.deadline)
    }

    @Test
    fun `category faz roundtrip e trata chaves invalidas`() {
        val category = CategoryTransaction(
            id = "c1",
            name = "Alimentação",
            type = TransactionType.EXPENSE,
            iconKey = CategoryIconKey.FOOD,
            colorHex = "#B0661F",
            timestamp = 55L,
        )

        assertEquals(category, category.toEntity().toDomain())

        val invalid = CategoryEntity(
            id = "c2",
            type = "OUTRO",
            name = "Teste",
            iconKey = "inexistente",
            colorHex = "#000000",
            timestamp = 0L,
        ).toDomain()

        assertEquals(TransactionType.EXPENSE, invalid.type)
        assertEquals(CategoryIconKey.CATEGORY, invalid.iconKey)
        assertEquals(CategoryIconKey.FOOD, CategoryIconKey.from("restaurant"))
        assertEquals(CategoryIconKey.CATEGORY, CategoryIconKey.from("nao-existe"))
    }
}
