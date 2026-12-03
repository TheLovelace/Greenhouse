package org.greenhouse.unit.service

import org.greenhouse.adapter.AuthenticationException
import org.greenhouse.adapter.NotFoundException
import org.greenhouse.mapper.UsuarioMapper
import org.greenhouse.model.Usuario
import org.greenhouse.repository.RefreshTokenRepository
import org.greenhouse.repository.UsuarioRepository
import org.greenhouse.security.JwtService
import org.greenhouse.service.AuthService
import org.greenhouse.service.PrimeiroAcessoRequest
import org.greenhouse.service.ValidarPrimeiroAcessoRequest
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.any
import org.mockito.Mockito.anyString
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.Spy
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.Authentication
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.transaction.annotation.Transactional

@ExtendWith(MockitoExtension::class)
class AuthFirstAccessTest {
    @Mock lateinit var usuarioRepository: UsuarioRepository

    @Mock lateinit var refreshTokenRepository: RefreshTokenRepository

    @Mock lateinit var jwtService: JwtService

    @Spy var usuarioMapper = UsuarioMapper()

    @Mock lateinit var authenticationManager: AuthenticationManager

    @Mock lateinit var passwordEncoder: PasswordEncoder

    @InjectMocks lateinit var service: AuthService

    private val login = "ana.lima"
    private val cpf = "98765432100"
    private val email = "ana@greenhouse.com"

    @Test
    fun `valida login normalizado de usuario ativo com acesso pendente`() {
        `when`(usuarioRepository.buscarPorLogin(login)).thenReturn(usuario())

        assertDoesNotThrow {
            service.validarPrimeiroAcesso(ValidarPrimeiroAcessoRequest(" ANA.LIMA@greenhouse.com "))
        }
    }

    @Test
    fun `conclui primeiro acesso autentica e retorna JWT`() {
        `when`(usuarioRepository.buscarPorCpfEEmail(cpf, email)).thenReturn(usuario())
        `when`(usuarioRepository.concluirPrimeiroAcesso(7L, "hash-novo")).thenReturn(true)
        `when`(passwordEncoder.encode("senha-nova")).thenReturn("hash-novo")
        `when`(usuarioRepository.buscarPorLogin(login)).thenReturn(usuario(primeiroAcessoFeito = true))
        `when`(jwtService.gerarToken(login, "FUNCIONARIO")).thenReturn("token-jwt")
        `when`(jwtService.accessTokenLifetimeSeconds).thenReturn(3600)

        val result =
            service.primeiroAcesso(
                org.greenhouse.service.PrimeiroAcessoRequest(
                    cpf = cpf,
                    email = email,
                    novaSenha = "senha-nova",
                    login = login,
                ),
            )

        assertEquals("token-jwt", result.token)
        assertEquals("FUNCIONARIO", result.perfil)
        assertEquals(login, result.login)
        assertEquals(3600, result.expiresInSeconds)
        assertEquals(null, result.refreshToken)
    }

    @Test
    fun `falha na autenticacao apos definir senha nao gera token`() {
        `when`(usuarioRepository.buscarPorCpfEEmail(cpf, email)).thenReturn(usuario())
        `when`(usuarioRepository.concluirPrimeiroAcesso(7L, "hash-novo")).thenReturn(true)
        `when`(passwordEncoder.encode("senha-nova")).thenReturn("hash-novo")
        `when`(usuarioRepository.buscarPorLogin(login)).thenReturn(usuario(primeiroAcessoFeito = true))
        `when`(authenticationManager.authenticate(any(Authentication::class.java)))
            .thenThrow(BadCredentialsException("falhou"))

        assertThrows(AuthenticationException::class.java) {
            service.primeiroAcesso(PrimeiroAcessoRequest(cpf = cpf, email = email, novaSenha = "senha-nova", login = login))
        }
        verify(jwtService, never()).gerarToken(anyString() ?: "", anyString() ?: "")
    }

    @Test
    fun `primeiro acesso desfaz a senha gravada se qualquer excecao ocorrer`() {
        val transacional =
            AuthService::class.java
                .getMethod("primeiroAcesso", PrimeiroAcessoRequest::class.java)
                .getAnnotation(Transactional::class.java)

        assertNotNull(transacional, "primeiroAcesso precisa ser @Transactional")
        assertTrue(
            transacional.rollbackFor.contains(Exception::class),
            "AppException é checada; sem rollbackFor = Exception a senha não seria desfeita",
        )
    }

    @Test
    fun `rejeita login inexistente`() {
        `when`(usuarioRepository.buscarPorLogin(login)).thenReturn(null)

        assertThrows(NotFoundException::class.java) {
            service.validarPrimeiroAcesso(ValidarPrimeiroAcessoRequest(login))
        }
    }

    @Test
    fun `rejeita usuario inativo`() {
        `when`(usuarioRepository.buscarPorLogin(login)).thenReturn(usuario(ativo = false))

        assertThrows(NotFoundException::class.java) {
            service.validarPrimeiroAcesso(ValidarPrimeiroAcessoRequest(login))
        }
    }

    @Test
    fun `rejeita usuario que ja concluiu o primeiro acesso`() {
        `when`(usuarioRepository.buscarPorLogin(login)).thenReturn(usuario(primeiroAcessoFeito = true))

        assertThrows(NotFoundException::class.java) {
            service.validarPrimeiroAcesso(ValidarPrimeiroAcessoRequest(login))
        }
    }

    @Test
    fun `nao define senha se o login nao corresponder ao cpf e email`() {
        `when`(usuarioRepository.buscarPorCpfEEmail(cpf, email)).thenReturn(usuario())

        assertThrows(NotFoundException::class.java) {
            service.primeiroAcesso(
                PrimeiroAcessoRequest(
                    cpf = cpf,
                    email = email,
                    novaSenha = "senha-nova",
                    login = "outro.login",
                ),
            )
        }
        verify(passwordEncoder, never()).encode(anyString() ?: "")
    }

    private fun usuario(
        ativo: Boolean = true,
        primeiroAcessoFeito: Boolean = false,
    ) = Usuario(
        id = 7L,
        funcionarioId = 4L,
        login = login,
        senhaHash = "!FIRST_ACCESS_REQUIRED!",
        perfil = "FUNCIONARIO",
        ativo = ativo,
        primeiroAcessoFeito = primeiroAcessoFeito,
    )
}
