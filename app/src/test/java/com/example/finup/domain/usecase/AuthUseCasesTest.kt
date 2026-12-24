package com.example.finup.domain.usecase

import com.example.finup.testing.FakeAuthRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class AuthUseCasesTest {

    @Test
    fun `signUp registra conta e inicia sessao`() = runTest {
        val repo = FakeAuthRepository()

        SignUpUseCase(repo)("Ana", "ANA", "ana@email.com", "123456")

        val session = ObserveAuthSessionUseCase(repo)().first()
        assertTrue(session.hasAccount)
        assertTrue(session.isLoggedIn)
        assertEquals("ana", session.username)
        assertEquals("Ana", repo.getAccount()?.name)
    }

    @Test
    fun `signUp valida campos obrigatorios`() = runTest {
        val repo = FakeAuthRepository()
        val useCase = SignUpUseCase(repo)

        assertFailsWithMessage("Informe seu nome") {
            useCase(" ", "ana", "ana@email.com", "123456")
        }
        assertFailsWithMessage("O usuário deve ter pelo menos 3 caracteres") {
            useCase("Ana", "ab", "ana@email.com", "123456")
        }
        assertFailsWithMessage("Informe um e-mail válido") {
            useCase("Ana", "ana", "invalido", "123456")
        }
        assertFailsWithMessage("A senha deve ter pelo menos 6 caracteres") {
            useCase("Ana", "ana", "ana@email.com", "12345")
        }
        assertFalse(repo.hasAccount())
    }

    @Test
    fun `signIn autentica com credenciais corretas e rejeita invalidas`() = runTest {
        val repo = FakeAuthRepository()
        SignUpUseCase(repo)("Ana", "ana", "ana@email.com", "123456")
        LogoutUseCase(repo)()
        val signIn = SignInUseCase(repo)

        val account = signIn("ANA", "123456")
        assertEquals("ana", account.username)

        assertFailsWithMessage("Usuário ou senha inválidos") { signIn("ana", "errada") }
        assertFailsWithMessage("Usuário ou senha inválidos") { signIn("outro", "123456") }
    }

    @Test
    fun `verifyPassword confirma senha sem alterar sessao`() = runTest {
        val repo = FakeAuthRepository()
        SignUpUseCase(repo)("Ana", "ana", "ana@email.com", "123456")
        LogoutUseCase(repo)()
        LogoutUseCase(repo)()
        val verify = VerifyPasswordUseCase(repo)

        assertTrue(verify("123456"))
        assertFalse(verify("outra"))
        assertFalse(ObserveAuthSessionUseCase(repo)().first().isLoggedIn)
    }

    @Test
    fun `resetPassword exige usuario e email e atualiza a senha`() = runTest {
        val repo = FakeAuthRepository()
        SignUpUseCase(repo)("Ana", "ana", "ana@email.com", "123456")
        val reset = ResetPasswordUseCase(repo)

        assertFailsWithMessage("Usuário ou e-mail não conferem") {
            reset("ana", "outro@email.com", "654321")
        }
        assertFailsWithMessage("A nova senha deve ter pelo menos 6 caracteres") {
            reset("ana", "ana@email.com", "123")
        }

        reset("ANA", "ANA@EMAIL.COM", "654321")

        assertTrue(VerifyPasswordUseCase(repo)("654321"))
        assertFalse(VerifyPasswordUseCase(repo)("123456"))
    }

    @Test
    fun `logout encerra sessao sem apagar a conta`() = runTest {
        val repo = FakeAuthRepository()
        SignUpUseCase(repo)("Ana", "ana", "ana@email.com", "123456")

        LogoutUseCase(repo)()

        val session = ObserveAuthSessionUseCase(repo)().first()
        assertTrue(session.hasAccount)
        assertFalse(session.isLoggedIn)
    }

    @Test
    fun `completeBiometricLogin exige conta cadastrada`() = runTest {
        val repo = FakeAuthRepository()
        val completeLogin = CompleteBiometricLoginUseCase(repo)

        assertFailsWithMessage("Nenhuma conta cadastrada") { completeLogin() }

        SignUpUseCase(repo)("Ana", "ana", "ana@email.com", "123456")
        LogoutUseCase(repo)()
        completeLogin()

        assertTrue(ObserveAuthSessionUseCase(repo)().first().isLoggedIn)
    }
}

private inline fun assertFailsWithMessage(expected: String, block: () -> Unit) {
    try {
        block()
        fail("Esperava exceção com mensagem: $expected")
    } catch (e: IllegalArgumentException) {
        assertEquals(expected, e.message)
    } catch (e: IllegalStateException) {
        assertEquals(expected, e.message)
    }
}
