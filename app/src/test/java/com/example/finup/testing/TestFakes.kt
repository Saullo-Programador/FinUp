package com.example.finup.testing

import com.example.finup.domain.model.AppNotification
import com.example.finup.domain.model.AppSettings
import com.example.finup.domain.model.AuthSession
import com.example.finup.domain.model.BankApp
import com.example.finup.domain.model.CategoryTransaction
import com.example.finup.domain.model.FinancialTransaction
import com.example.finup.domain.model.Goal
import com.example.finup.domain.model.TransactionType
import com.example.finup.domain.model.UserAccount
import com.example.finup.domain.model.UserProfile
import com.example.finup.domain.repository.AuthRepository
import com.example.finup.domain.repository.BankRepository
import com.example.finup.domain.repository.CategoryRepository
import com.example.finup.domain.repository.GoalRepository
import com.example.finup.domain.repository.NotificationRepository
import com.example.finup.domain.repository.ProfileRepository
import com.example.finup.domain.repository.SettingsRepository
import com.example.finup.domain.repository.TransactionRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Define o Main dispatcher para testes de ViewModels com viewModelScope. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

/**
 * Mantém uma assinatura ativa em um StateFlow de ViewModel (`stateIn` com
 * SharingStarted.WhileSubscribed só produz valores quando há assinantes).
 */
class StateObserver<T>(
    initial: T,
    source: StateFlow<T>,
    dispatcher: CoroutineDispatcher,
) {
    var value: T = initial
        private set

    private val scope = CoroutineScope(SupervisorJob() + dispatcher).apply {
        launch { source.collect { value = it } }
    }

    fun close() = scope.cancel()
}

fun <T> StateFlow<T>.observeWith(dispatcher: CoroutineDispatcher): StateObserver<T> =
    StateObserver(initial = value, source = this, dispatcher = dispatcher)

fun testTransaction(
    id: String = "tx-1",
    amountCents: Long = 1000L,
    type: TransactionType = TransactionType.EXPENSE,
    merchant: String = "Mercado",
    description: String = "Compra",
    bankName: String = "Nubank",
    timestamp: Long = 1_700_000_000_000L,
): FinancialTransaction = FinancialTransaction(
    id = id,
    sourceNotificationId = id,
    bankName = bankName,
    packageName = "com.nu.production",
    amountCents = amountCents,
    type = type,
    merchant = merchant,
    description = description,
    timestamp = timestamp,
    rawTitle = merchant,
    rawContent = "",
)

fun testNotification(
    id: String = "notif-1",
    timestamp: Long = 1_700_000_000_000L,
    title: String = "Pix recebido",
    content: String = "Você recebeu um Pix de R$ 50,00 de MARIA.",
    isRead: Boolean = false,
): AppNotification = AppNotification(
    id = id,
    packageName = "com.nu.production",
    bankName = "Nubank",
    title = title,
    content = content,
    timestamp = timestamp,
    isRead = isRead,
)

class FakeTransactionRepository(
    initial: List<FinancialTransaction> = emptyList(),
) : TransactionRepository {
    val items = linkedMapOf<String, FinancialTransaction>().apply {
        initial.forEach { put(it.id, it) }
    }
    private val flow = MutableStateFlow(initial)

    override fun observeTransactions(): Flow<List<FinancialTransaction>> = flow

    override suspend fun getById(id: String): FinancialTransaction? = items[id]

    override suspend fun upsert(transaction: FinancialTransaction) {
        items[transaction.id] = transaction
        flow.value = items.values.toList()
    }

    override suspend fun upsertAll(transactions: List<FinancialTransaction>) {
        transactions.forEach { items[it.id] = it }
        flow.value = items.values.toList()
    }

    override suspend fun deleteById(id: String) {
        items.remove(id)
        flow.value = items.values.toList()
    }

    override suspend fun clear() {
        items.clear()
        flow.value = emptyList()
    }
}

class FakeNotificationRepository(
    initial: List<AppNotification> = emptyList(),
) : NotificationRepository {
    val items = linkedMapOf<String, AppNotification>().apply {
        initial.forEach { put(it.id, it) }
    }
    private val flow = MutableStateFlow(initial)
    var lastPrune: Pair<Long, Int>? = null

    override fun observeNotifications(): Flow<List<AppNotification>> = flow

    override suspend fun save(notification: AppNotification) {
        items[notification.id] = notification
        flow.value = items.values.toList()
    }

    override suspend fun markAsRead(id: String) {
        items[id]?.let { items[id] = it.copy(isRead = true) }
        flow.value = items.values.toList()
    }

    override suspend fun markAllAsRead() {
        items.replaceAll { _, value -> value.copy(isRead = true) }
        flow.value = items.values.toList()
    }

    override suspend fun remove(id: String) {
        items.remove(id)
        flow.value = items.values.toList()
    }

    override suspend fun clear() {
        items.clear()
        flow.value = emptyList()
    }

    override suspend fun prune(cutoffTimestamp: Long, maxItems: Int) {
        lastPrune = cutoffTimestamp to maxItems
        val kept = items.values
            .filter { it.timestamp >= cutoffTimestamp }
            .sortedByDescending { it.timestamp }
            .take(maxItems)
        items.clear()
        kept.forEach { items[it.id] = it }
        flow.value = items.values.toList()
    }
}

class FakeAuthRepository : AuthRepository {
    private val accountFlow = MutableStateFlow<UserAccount?>(null)
    private val loggedInFlow = MutableStateFlow(false)
    private val lastUsernameFlow = MutableStateFlow("")
    private var password: String = ""

    override fun observeSession(): Flow<AuthSession> = combine(
        accountFlow,
        loggedInFlow,
        lastUsernameFlow,
    ) { account, loggedIn, lastUsername ->
        AuthSession(
            hasAccount = account != null,
            isLoggedIn = loggedIn && account != null,
            username = account?.username ?: lastUsername,
        )
    }

    override suspend fun hasAccount(): Boolean = accountFlow.value != null

    override suspend fun getAccount(): UserAccount? = accountFlow.value

    override suspend fun verifyPassword(password: String): Boolean =
        accountFlow.value != null && password == this.password

    override suspend fun register(name: String, username: String, email: String, password: String) {
        require(name.isNotBlank()) { "Informe seu nome" }
        require(username.trim().length >= 3) { "O usuário deve ter pelo menos 3 caracteres" }
        require(email.contains("@")) { "Informe um e-mail válido" }
        require(password.length >= 6) { "A senha deve ter pelo menos 6 caracteres" }
        this.password = password
        accountFlow.value = UserAccount(
            name = name.trim(),
            username = username.trim().lowercase(),
            email = email.trim().lowercase(),
        )
        lastUsernameFlow.value = accountFlow.value!!.username
        loggedInFlow.value = true
    }

    override suspend fun signIn(username: String, password: String): UserAccount {
        val account = accountFlow.value ?: error("Nenhuma conta cadastrada")
        require(account.username == username.trim().lowercase() && password == this.password) {
            "Usuário ou senha inválidos"
        }
        lastUsernameFlow.value = account.username
        loggedInFlow.value = true
        return account
    }

    override suspend fun resetPassword(username: String, email: String, newPassword: String) {
        val account = accountFlow.value ?: error("Nenhuma conta cadastrada")
        require(account.username == username.trim().lowercase() && account.email == email.trim().lowercase()) {
            "Usuário ou e-mail não conferem"
        }
        require(newPassword.length >= 6) { "A nova senha deve ter pelo menos 6 caracteres" }
        password = newPassword
    }

    override suspend fun setLoggedIn(loggedIn: Boolean) {
        loggedInFlow.value = loggedIn
    }

    override suspend fun logout() {
        loggedInFlow.value = false
    }
}

class FakeBankRepository(
    private val available: List<BankApp> = listOf(
        BankApp("com.nu.production", "Nubank"),
        BankApp("br.com.intermedium", "Inter"),
        BankApp("com.c6bank.app", "C6 Bank"),
    ),
    initialEnabled: Set<String> = emptySet(),
) : BankRepository {
    private val enabledFlow = MutableStateFlow(initialEnabled)

    override fun getAvailableBanks(): List<BankApp> = available

    override fun observeEnabledBankPackages(): Flow<Set<String>> = enabledFlow

    override suspend fun updateEnabledBank(packageName: String, enabled: Boolean) {
        enabledFlow.value = if (enabled) {
            enabledFlow.value + packageName
        } else {
            enabledFlow.value - packageName
        }
    }
}

class FakeSettingsRepository(initial: AppSettings = AppSettings()) : SettingsRepository {
    private val flow = MutableStateFlow(initial)
    var updateCount: Int = 0
        private set

    override fun observeSettings(): Flow<AppSettings> = flow

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        updateCount++
        flow.value = transform(flow.value)
    }
}

class FakeGoalRepository(initial: List<Goal> = emptyList()) : GoalRepository {
    private val flow = MutableStateFlow(initial)
    val saved = mutableListOf<Goal>()
    val deleted = mutableListOf<String>()

    override fun observeGoals(): Flow<List<Goal>> = flow

    override suspend fun save(goal: Goal) {
        saved.add(goal)
        flow.value = flow.value.filterNot { it.id == goal.id } + goal
    }

    override suspend fun delete(id: String) {
        deleted.add(id)
        flow.value = flow.value.filterNot { it.id == id }
    }
}

class FakeCategoryRepository(initial: List<CategoryTransaction> = emptyList()) : CategoryRepository {
    private val flow = MutableStateFlow(initial)
    val saved = mutableListOf<CategoryTransaction>()

    override fun observeCategories(type: TransactionType?): Flow<List<CategoryTransaction>> =
        if (type == null) flow else flow.map { list -> list.filter { it.type == type } }

    override suspend fun save(category: CategoryTransaction) {
        saved.add(category)
        flow.value = flow.value.filterNot { it.id == category.id } + category
    }

    override suspend fun remove(id: String) {
        flow.value = flow.value.filterNot { it.id == id }
    }

    override suspend fun clear() {
        flow.value = emptyList()
    }
}

class FakeProfileRepository(initial: UserProfile = UserProfile("", "", "")) : ProfileRepository {
    private val flow = MutableStateFlow(initial)
    val saved = mutableListOf<UserProfile>()

    override fun observeProfile(): Flow<UserProfile> = flow

    override suspend fun save(profile: UserProfile) {
        saved.add(profile)
        flow.value = profile
    }
}
