package kr.ac.kumoh.s20230664.wtp_backend.domain.auth.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import kr.ac.kumoh.s20230664.wtp_backend.domain.auth.dto.AuthRequest
import kr.ac.kumoh.s20230664.wtp_backend.domain.auth.dto.RefreshTokenRequest
import kr.ac.kumoh.s20230664.wtp_backend.domain.auth.dto.SupabaseTokenResponse
import kr.ac.kumoh.s20230664.wtp_backend.domain.auth.service.AuthService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Auth", description = "Supabase 인증 API")
@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authService: AuthService
) {
    @Operation(summary = "로그인 (JWT 발급)")
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: AuthRequest): ResponseEntity<SupabaseTokenResponse> =
        ResponseEntity.ok(authService.login(request))

    @Operation(summary = "회원가입")
    @PostMapping("/signup")
    fun signup(@Valid @RequestBody request: AuthRequest): ResponseEntity<Map<*, *>> =
        ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request))

    @Operation(summary = "Access Token 재발급")
    @PostMapping("/refresh")
    fun refresh(@Valid @RequestBody request: RefreshTokenRequest): ResponseEntity<SupabaseTokenResponse> =
        ResponseEntity.ok(authService.refresh(request.refreshToken))

    @Operation(summary = "로그아웃")
    @PostMapping("/logout")
    fun logout(@RequestHeader("Authorization") bearerToken: String): ResponseEntity<Void> {
        authService.logout(bearerToken)
        return ResponseEntity.noContent().build()
    }
}
