package kr.ac.kumoh.s20230664.wtp_backend.domain.auth.service

import kr.ac.kumoh.s20230664.wtp_backend.domain.auth.dto.AuthRequest
import kr.ac.kumoh.s20230664.wtp_backend.domain.auth.dto.SupabaseTokenResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

@Service
class AuthService(
    @Value($$"${supabase.url}") supabaseUrl: String,
    @Value($$"${supabase.publishable-key}") publishableKey: String
) {
    private val restClient = RestClient.builder()
        .baseUrl(supabaseUrl)
        .defaultHeader("apikey", publishableKey)
        .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
        .build()

    fun login(request: AuthRequest): SupabaseTokenResponse =
        restClient.post()
            .uri("/auth/v1/token?grant_type=password")
            .body(
                mapOf(
                    "email" to request.email,
                    "password" to request.password
                )
            )
            .retrieve()
            .body(SupabaseTokenResponse::class.java)
            ?: throw IllegalStateException("Supabase 로그인 응답이 비어 있습니다.")

    fun signup(request: AuthRequest): Map<*, *> =
        restClient.post()
            .uri("/auth/v1/signup")
            .body(
                mapOf(
                    "email" to request.email,
                    "password" to request.password
                )
            )
            .retrieve()
            .body(Map::class.java)
            ?: throw IllegalStateException("Supabase 회원가입 응답이 비어 있습니다.")

    fun refresh(refreshToken: String): SupabaseTokenResponse =
        restClient.post()
            .uri("/auth/v1/token?grant_type=refresh_token")
            .body(mapOf("refresh_token" to refreshToken))
            .retrieve()
            .body(SupabaseTokenResponse::class.java)
            ?: throw IllegalStateException("Supabase 토큰 갱신 응답이 비어 있습니다.")

    fun logout(bearerToken: String) {
        restClient.post()
            .uri("/auth/v1/logout")
            .header("Authorization", bearerToken)
            .retrieve()
            .toBodilessEntity()
    }
}
