package org.greenhouse.controller

// Trocamos os imports da pasta DTO para a pasta usecase, onde as data classes estão agora
import org.greenhouse.service.AuthService
import org.greenhouse.service.LoginRequest
import org.greenhouse.service.PrimeiroAcessoRequest
import org.greenhouse.service.RefreshTokenRequest
import org.greenhouse.service.TokenResponse
import org.greenhouse.service.ValidarPrimeiroAcessoRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class AuthController(
    private val authUseCase: AuthService,
) {
    @PostMapping("/login")
    fun login(
        @RequestBody request: LoginRequest,
    ): ResponseEntity<TokenResponse> {
        val token = authUseCase.login(request)
        return ResponseEntity.ok(token)
    }

    @PostMapping("/auth/refresh")
    fun refresh(
        @RequestBody request: RefreshTokenRequest,
    ): ResponseEntity<TokenResponse> {
        val token = authUseCase.refresh(request)
        return ResponseEntity.ok(token)
    }

    @PostMapping("/auth/first-access/check")
    fun validarPrimeiroAcesso(
        @RequestBody request: ValidarPrimeiroAcessoRequest,
    ): ResponseEntity<Unit> {
        authUseCase.validarPrimeiroAcesso(request)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/register")
    fun register(
        @RequestBody request: PrimeiroAcessoRequest,
    ): ResponseEntity<TokenResponse> =
        ResponseEntity
            .status(HttpStatus.OK)
            .body(authUseCase.primeiroAcesso(request))
}