package kr.ac.kumoh.s20230664.wtp_backend.domain.auth.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

@Schema(description = "로그인 및 회원가입 요청")
data class AuthRequest(
    @field:Email(message = "올바른 이메일 형식이 아닙니다.")
    @field:NotBlank(message = "이메일은 필수입니다.")
    @field:Schema(description = "사용자 이메일", example = "gsjang@test.com")
    val email: String,

    @field:NotBlank(message = "비밀번호는 필수입니다.")
    @field:Schema(description = "비밀번호 (최소 6자 이상)", example = "pass123")
    val password: String
)

@Schema(description = "토큰 재발급 요청")
data class RefreshTokenRequest(
    @field:NotBlank(message = "리프레시 토큰은 필수입니다.")
    @field:Schema(description = "Supabase Refresh Token")
    val refreshToken: String
)

@Schema(description = "Supabase 토큰 응답")
data class SupabaseTokenResponse(
    @JsonProperty("access_token")
    val accessToken: String,

    @JsonProperty("refresh_token")
    val refreshToken: String,

    @JsonProperty("expires_in")
    val expiresIn: Long,

    @JsonProperty("token_type")
    val tokenType: String
)
