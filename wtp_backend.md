# kr.ac.kumoh.s20230664.wtp_backend

## WtpBackendApplication.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class WtpBackendApplication

fun main(args: Array<String>) {
	runApplication<WtpBackendApplication>(*args)
}
```

## domain/auth/controller/AuthController.kt

```kotlin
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
```

## domain/auth/dto/AuthDto.kt

```kotlin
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
```

## domain/auth/service/AuthService.kt

```kotlin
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
```

## domain/game/controller/AchievementController.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.game.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.dto.*
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.service.AchievementService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import java.util.*

@Tag(name = "Achievements", description = "공용 업적 및 개인 업적 기록 관리 API")
@RestController
@RequestMapping("/api/v1")
class AchievementController(
    private val achievementService: AchievementService
) {
    // ================= 공용 업적 (게임별 목표) =================

    @Operation(summary = "게임별 공용 업적 등록")
    @PostMapping("/games/{gameId}/achievements")
    fun createAchievement(
        @PathVariable gameId: UUID,
        @Valid @RequestBody request: CreateAchievementRequest
    ): ResponseEntity<AchievementResponse> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(achievementService.createAchievement(gameId, request))

    @Operation(summary = "게임별 공용 업적 목록 조회")
    @GetMapping("/games/{gameId}/achievements")
    fun getAchievementsByGame(
        @PathVariable gameId: UUID
    ): ResponseEntity<List<AchievementResponse>> =
        ResponseEntity.ok(achievementService.getAchievementsByGame(gameId))

    // ================= 개인 업적 기록 (SongController 역할) =================

    @Operation(summary = "내 업적 기록 등록 (달성 상태 및 공략 메모)")
    @PostMapping("/my-achievements")
    fun createUserAchievement(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: CreateUserAchievementRequest
    ): ResponseEntity<UserAchievementResponse> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(achievementService.createUserAchievement(userId, request))
    }

    @Operation(summary = "내 업적 기록 단건 조회")
    @GetMapping("/my-achievements/{id}")
    fun getUserAchievement(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ): ResponseEntity<UserAchievementResponse> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(achievementService.getUserAchievement(userId, id))
    }

    @Operation(summary = "내 업적 기록 전체 조회 (gameId 필터 선택 가능)")
    @GetMapping("/my-achievements")
    fun getAllUserAchievements(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(required = false) gameId: UUID?
    ): ResponseEntity<List<UserAchievementResponse>> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(achievementService.getAllUserAchievements(userId, gameId))
    }

    @Operation(summary = "내 업적 기록 수정 (달성 상태 및 공략 메모)")
    @PutMapping("/my-achievements/{id}")
    fun updateUserAchievement(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateUserAchievementRequest
    ): ResponseEntity<UserAchievementResponse> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(achievementService.updateUserAchievement(userId, id, request))
    }

    @Operation(summary = "내 업적 기록 삭제")
    @DeleteMapping("/my-achievements/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteUserAchievement(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ) {
        val userId = UUID.fromString(jwt.subject)
        achievementService.deleteUserAchievement(userId, id)
    }
}
```

## domain/game/controller/GameController.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.game.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto.CreateGameRequest
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto.GameResponse
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto.UpdateGameRequest
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.service.GameService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.*

@Tag(name = "Games", description = "공용 게임 관리 API")
@RestController
@RequestMapping("/api/v1/games")
class GameController(
    private val gameService: GameService
) {
    @Operation(summary = "공용 게임 등록")
    @PostMapping
    fun createGame(
        @Valid @RequestBody request: CreateGameRequest
    ): ResponseEntity<GameResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(gameService.createGame(request))

    @Operation(summary = "공용 게임 단건 조회")
    @GetMapping("/{id}")
    fun getGame(
        @PathVariable id: UUID
    ): ResponseEntity<GameResponse> =
        ResponseEntity.ok(gameService.getGame(id))

    @Operation(summary = "공용 게임 전체 조회")
    @GetMapping
    fun getAllGames(): ResponseEntity<List<GameResponse>> =
        ResponseEntity.ok(gameService.getAllGames())

    @Operation(summary = "공용 게임 수정")
    @PutMapping("/{id}")
    fun updateGame(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateGameRequest
    ): ResponseEntity<GameResponse> =
        ResponseEntity.ok(gameService.updateGame(id, request))

    @Operation(summary = "공용 게임 삭제")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteGame(
        @PathVariable id: UUID
    ) {
        gameService.deleteGame(id)
    }
}
```

## domain/game/dto/AchievementDto.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity.Achievement
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.entity.Game
import java.time.OffsetDateTime
import java.util.*

@Schema(description = "공용 업적 생성 요청")
data class CreateAchievementRequest(
    @field:NotBlank(message = "업적명은 필수입니다.")
    @field:Schema(description = "업적 제목", example = "엘데의 왕")
    val title: String,

    @field:NotBlank(message = "달성 조건은 필수입니다.")
    @field:Schema(description = "공식 달성 조건 설명", example = "「엘데의 왕」 엔딩에 도달했다")
    val conditionDesc: String,

    @field:Schema(description = "업적 등급 (Bronze, Silver, Gold, Platinum)", example = "Gold")
    val tier: String = "Bronze"
) {
    fun toEntity(game: Game) = Achievement(
        game = game,
        title = title,
        conditionDesc = conditionDesc,
        tier = tier
    )
}

@Schema(description = "공용 업적 응답")
data class AchievementResponse(
    val id: UUID,
    val createdAt: OffsetDateTime,
    val gameId: UUID,
    val gameTitle: String,
    val title: String,
    val conditionDesc: String,
    val tier: String
) {
    companion object {
        fun from(achievement: Achievement) = AchievementResponse(
            id = achievement.id,
            createdAt = achievement.createdAt,
            gameId = achievement.game.id,
            gameTitle = achievement.game.title,
            title = achievement.title,
            conditionDesc = achievement.conditionDesc,
            tier = achievement.tier
        )
    }
}
```

## domain/game/dto/GameDto.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.entity.Game
import java.time.OffsetDateTime
import java.util.*

@Schema(description = "공용 게임 생성 요청")
data class CreateGameRequest(
    @field:NotBlank(message = "게임 제목은 필수입니다.")
    @field:Schema(description = "게임 제목", example = "Elden Ring")
    val title: String,

    @field:NotBlank(message = "플랫폼은 필수입니다.")
    @field:Schema(description = "플랫폼", example = "PC (Steam)")
    val platform: String,

    @field:NotBlank(message = "장르는 필수입니다.")
    @field:Schema(description = "장르", example = "Action RPG")
    val genre: String,

    @field:Schema(description = "게임 설명", example = "프롬 소프트웨어의 오픈월드 다크 판타지 액션 RPG")
    val description: String = "",

    @field:Schema(description = "게임 대표 이미지 URL", example = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1245620/header.jpg")
    val imageUrl: String = ""
) {
    fun toEntity() = Game(
        title = title,
        platform = platform,
        genre = genre,
        description = description,
        imageUrl = imageUrl
    )
}

@Schema(description = "공용 게임 수정 요청")
data class UpdateGameRequest(
    @field:NotBlank(message = "게임 제목은 필수입니다.")
    @field:Schema(example = "Elden Ring: Shadow of the Erdtree")
    val title: String,

    @field:NotBlank(message = "플랫폼은 필수입니다.")
    @field:Schema(example = "PC / PS5")
    val platform: String,

    @field:NotBlank(message = "장르는 필수입니다.")
    @field:Schema(example = "Action RPG")
    val genre: String,

    @field:Schema(example = "본편 및 황금 나무의 그림자 확장팩 포함")
    val description: String = "",

    @field:Schema(description = "게임 대표 이미지 URL", example = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1245620/header.jpg")
    val imageUrl: String = ""
)

@Schema(description = "공용 게임 응답")
data class GameResponse(
    val id: UUID,
    val createdAt: OffsetDateTime,
    val title: String,
    val platform: String,
    val genre: String,
    val description: String,
    val imageUrl: String
) {
    companion object {
        fun from(game: Game) = GameResponse(
            id = game.id,
            createdAt = game.createdAt,
            title = game.title,
            platform = game.platform,
            genre = game.genre,
            description = game.description,
            imageUrl = game.imageUrl
        )
    }
}
```

## domain/game/dto/UserAchievementDto.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity.Achievement
import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity.UserAchievement
import java.time.OffsetDateTime
import java.util.*

@Schema(description = "개인 업적 기록 생성 요청")
data class CreateUserAchievementRequest(
    @field:NotNull(message = "업적 ID는 필수입니다.")
    @field:Schema(description = "공용 업적 UUID")
    val achievementId: UUID,

    @field:NotBlank(message = "달성 상태는 필수입니다.")
    @field:Pattern(
        regexp = "NOT_STARTED|IN_PROGRESS|COMPLETED",
        message = "상태는 NOT_STARTED, IN_PROGRESS, COMPLETED 중 하나여야 합니다."
    )
    @field:Schema(description = "달성 상태", example = "COMPLETED")
    val status: String,

    @field:NotBlank(message = "개인 공략 및 소감 메모는 필수입니다.")
    @field:Schema(
        description = "나만의 공략법, 진행 메모, 달성 소감 글",
        example = "1회차 85시간 만에 첫 엔딩 달성! 신성 경감 탈리스만 끼고 타격 무기로 클리어."
    )
    val memo: String
) {
    fun toEntity(userId: UUID, achievement: Achievement) = UserAchievement(
        userId = userId,
        achievement = achievement,
        status = status,
        memo = memo,
        achievedAt = if (status == "COMPLETED") OffsetDateTime.now() else null
    )
}

@Schema(description = "개인 업적 기록 수정 요청")
data class UpdateUserAchievementRequest(
    @field:NotBlank(message = "달성 상태는 필수입니다.")
    @field:Pattern(
        regexp = "NOT_STARTED|IN_PROGRESS|COMPLETED",
        message = "상태는 NOT_STARTED, IN_PROGRESS, COMPLETED 중 하나여야 합니다."
    )
    @field:Schema(example = "COMPLETED")
    val status: String,

    @field:NotBlank(message = "개인 공략 및 소감 메모는 필수입니다.")
    @field:Schema(example = "2페이즈 패턴 파악 후 노데미지 클리어 성공!")
    val memo: String
)

@Schema(description = "개인 업적 기록 응답")
data class UserAchievementResponse(
    val id: UUID,
    val createdAt: OffsetDateTime,
    val userId: UUID,
    val gameId: UUID,
    val gameTitle: String,
    val achievementId: UUID,
    val achievementTitle: String,
    val conditionDesc: String,
    val tier: String,
    val status: String,
    val memo: String,
    val achievedAt: OffsetDateTime?
) {
    companion object {
        fun from(ua: UserAchievement) = UserAchievementResponse(
            id = ua.id,
            createdAt = ua.createdAt,
            userId = ua.userId,
            gameId = ua.achievement.game.id,
            gameTitle = ua.achievement.game.title,
            achievementId = ua.achievement.id,
            achievementTitle = ua.achievement.title,
            conditionDesc = ua.achievement.conditionDesc,
            tier = ua.achievement.tier,
            status = ua.status,
            memo = ua.memo,
            achievedAt = ua.achievedAt
        )
    }
}
```

## domain/game/entity/Achievement.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity

import jakarta.persistence.*
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.entity.Game
import java.time.OffsetDateTime
import java.util.*

@Entity
@Table(name = "achievements")
class Achievement(
    @Id
    val id: UUID = UUID.randomUUID(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    val game: Game,

    var title: String,

    @Column(columnDefinition = "TEXT")
    var conditionDesc: String,

    var tier: String = "Bronze" // Bronze, Silver, Gold, Platinum
)
```

## domain/game/entity/Game.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.game.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.OffsetDateTime
import java.util.*

@Entity
@Table(name = "games")
class Game(
    @Column(nullable = false)
    var title: String,

    @Column(nullable = false)
    var platform: String,

    @Column(nullable = false)
    var genre: String,

    @Column(nullable = false, columnDefinition = "TEXT")
    var description: String = "",

    @Column(name = "image_url", nullable = false, columnDefinition = "TEXT")
    var imageUrl: String = "",

    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
```

## domain/game/entity/UserAchievement.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity

import jakarta.persistence.*
import java.time.OffsetDateTime
import java.util.*

@Entity
@Table(
    name = "user_achievements",
    uniqueConstraints = [UniqueConstraint(columnNames = ["user_id", "achievement_id"])]
)
class UserAchievement(
    @Id
    val id: UUID = UUID.randomUUID(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    val userId: UUID,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "achievement_id", nullable = false)
    val achievement: Achievement,

    var status: String = "IN_PROGRESS", // NOT_STARTED, IN_PROGRESS, COMPLETED

    @Column(columnDefinition = "TEXT")
    var memo: String = "",

    var achievedAt: OffsetDateTime? = null
)
```

## domain/game/repository/achievement/AchievementRepository.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.achievement
import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity.Achievement
import java.util.*

interface AchievementRepository {
    fun save(achievement: Achievement): Achievement
    fun findById(id: UUID): Achievement?
    fun findAll(): List<Achievement>
    fun findAllByGameId(gameId: UUID): List<Achievement>
    fun deleteById(id: UUID): Boolean
}
```

## domain/game/repository/achievement/JpaAchievementRepository.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.achievement

import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity.Achievement
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.achievement.AchievementRepository
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import java.util.*

interface SpringDataAchievementRepository : JpaRepository<Achievement, UUID> {
    fun findAllByGameIdOrderByCreatedAtAsc(gameId: UUID): List<Achievement>
}

@Repository
class JpaAchievementRepository(
    private val jpaRepository: SpringDataAchievementRepository
) : AchievementRepository {
    override fun save(achievement: Achievement): Achievement = jpaRepository.save(achievement)

    override fun findById(id: UUID): Achievement? = jpaRepository.findByIdOrNull(id)

    override fun findAll(): List<Achievement> = jpaRepository.findAll()

    override fun findAllByGameId(gameId: UUID): List<Achievement> =
        jpaRepository.findAllByGameIdOrderByCreatedAtAsc(gameId)

    override fun deleteById(id: UUID): Boolean {
        if (!jpaRepository.existsById(id)) return false
        jpaRepository.deleteById(id)
        return true
    }
}
```

## domain/game/repository/GameRepository.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository

import kr.ac.kumoh.s20230664.wtp_backend.domain.game.entity.Game
import java.util.*

interface GameRepository {
    fun save(game: Game): Game
    fun findById(id: UUID): Game?
    fun findAll(): List<Game>
    fun deleteById(id: UUID): Boolean
}
```

## domain/game/repository/JpaGameRepository.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository

import kr.ac.kumoh.s20230664.wtp_backend.domain.game.entity.Game
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import java.util.*

interface SpringDataGameRepository : JpaRepository<Game, UUID> {
    fun findAllByOrderByCreatedAtDesc(): List<Game>
}

@Repository
class JpaGameRepository(
    private val jpaRepository: SpringDataGameRepository
) : GameRepository {
    override fun save(game: Game): Game = jpaRepository.save(game)

    override fun findById(id: UUID): Game? = jpaRepository.findByIdOrNull(id)

    override fun findAll(): List<Game> = jpaRepository.findAllByOrderByCreatedAtDesc()

    override fun deleteById(id: UUID): Boolean {
        if (!jpaRepository.existsById(id)) return false
        jpaRepository.deleteById(id)
        return true
    }
}
```

## domain/game/repository/userachievement/JpaUserAchievementRepository.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.userachievement
import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity.UserAchievement
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.userachievement.UserAchievementRepository
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import java.util.*

interface SpringDataUserAchievementRepository : JpaRepository<UserAchievement, UUID> {
    fun findAllByUserIdOrderByCreatedAtDesc(userId: UUID): List<UserAchievement>
    fun findAllByUserIdAndAchievementGameId(userId: UUID, gameId: UUID): List<UserAchievement>
    fun existsByUserIdAndAchievementId(userId: UUID, achievementId: UUID): Boolean
}

@Repository
class JpaUserAchievementRepository(
    private val jpaRepository: SpringDataUserAchievementRepository
) : UserAchievementRepository {
    override fun save(userAchievement: UserAchievement): UserAchievement =
        jpaRepository.save(userAchievement)

    override fun findById(id: UUID): UserAchievement? =
        jpaRepository.findByIdOrNull(id)

    override fun findAll(): List<UserAchievement> =
        jpaRepository.findAll()

    override fun findAllByUserId(userId: UUID): List<UserAchievement> =
        jpaRepository.findAllByUserIdOrderByCreatedAtDesc(userId)

    override fun findAllByUserIdAndGameId(userId: UUID, gameId: UUID): List<UserAchievement> =
        jpaRepository.findAllByUserIdAndAchievementGameId(userId, gameId)

    override fun existsByUserIdAndAchievementId(userId: UUID, achievementId: UUID): Boolean =
        jpaRepository.existsByUserIdAndAchievementId(userId, achievementId)

    override fun deleteById(id: UUID): Boolean {
        if (!jpaRepository.existsById(id)) return false
        jpaRepository.deleteById(id)
        return true
    }
}
```

## domain/game/repository/userachievement/UserAchievementRepository.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.userachievement
import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity.UserAchievement
import java.util.*

interface UserAchievementRepository {
    fun save(userAchievement: UserAchievement): UserAchievement
    fun findById(id: UUID): UserAchievement?
    fun findAll(): List<UserAchievement>
    fun findAllByUserId(userId: UUID): List<UserAchievement>
    fun findAllByUserIdAndGameId(userId: UUID, gameId: UUID): List<UserAchievement>
    fun existsByUserIdAndAchievementId(userId: UUID, achievementId: UUID): Boolean
    fun deleteById(id: UUID): Boolean
}
```

## domain/game/service/AchievementService.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.game.service

import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.dto.*
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.GameRepository
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.achievement.AchievementRepository
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.userachievement.UserAchievementRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.OffsetDateTime
import java.util.*

@Service
@Transactional(readOnly = true)
class AchievementService(
    private val gameRepository: GameRepository,
    private val achievementRepository: AchievementRepository,
    private val userAchievementRepository: UserAchievementRepository
) {
    // ================= 공용 업적 (Achievement) =================

    @Transactional
    fun createAchievement(gameId: UUID, request: CreateAchievementRequest): AchievementResponse {
        val game = gameRepository.findById(gameId)
            ?: throw NoSuchElementException("해당 ID의 게임을 찾을 수 없습니다: $gameId")
        val saved = achievementRepository.save(request.toEntity(game))
        return AchievementResponse.from(saved)
    }

    fun getAchievementsByGame(gameId: UUID): List<AchievementResponse> {
        if (gameRepository.findById(gameId) == null) {
            throw NoSuchElementException("해당 ID의 게임을 찾을 수 없습니다: $gameId")
        }
        return achievementRepository.findAllByGameId(gameId).map(AchievementResponse::from)
    }

    // ================= 개인 업적 기록 (UserAchievement - SongService 역할) =================

    @Transactional
    fun createUserAchievement(userId: UUID, request: CreateUserAchievementRequest): UserAchievementResponse {
        val achievement = achievementRepository.findById(request.achievementId)
            ?: throw NoSuchElementException("해당 ID의 업적을 찾을 수 없습니다: ${request.achievementId}")

        if (userAchievementRepository.existsByUserIdAndAchievementId(userId, request.achievementId)) {
            throw IllegalArgumentException("이미 등록된 업적 기록입니다: ${request.achievementId}")
        }

        val saved = userAchievementRepository.save(request.toEntity(userId, achievement))
        return UserAchievementResponse.from(saved)
    }

    fun getUserAchievement(userId: UUID, id: UUID): UserAchievementResponse {
        val ua = userAchievementRepository.findById(id)
            ?.takeIf { it.userId == userId }
            ?: throw NoSuchElementException("해당 ID의 개인 업적 기록을 찾을 수 없습니다: $id")
        return UserAchievementResponse.from(ua)
    }

    fun getAllUserAchievements(userId: UUID, gameId: UUID? = null): List<UserAchievementResponse> {
        val list = if (gameId != null) {
            userAchievementRepository.findAllByUserIdAndGameId(userId, gameId)
        } else {
            userAchievementRepository.findAllByUserId(userId)
        }
        return list.map(UserAchievementResponse::from)
    }

    @Transactional
    fun updateUserAchievement(userId: UUID, id: UUID, request: UpdateUserAchievementRequest): UserAchievementResponse {
        val existing = userAchievementRepository.findById(id)
            ?.takeIf { it.userId == userId }
            ?: throw NoSuchElementException("해당 ID의 개인 업적 기록을 찾을 수 없습니다: $id")

        if (existing.status != "COMPLETED" && request.status == "COMPLETED") {
            existing.achievedAt = OffsetDateTime.now()
        } else if (request.status != "COMPLETED") {
            existing.achievedAt = null
        }

        existing.status = request.status
        existing.memo = request.memo

        return UserAchievementResponse.from(userAchievementRepository.save(existing))
    }

    @Transactional
    fun deleteUserAchievement(userId: UUID, id: UUID) {
        val existing = userAchievementRepository.findById(id)
            ?.takeIf { it.userId == userId }
            ?: throw NoSuchElementException("삭제할 개인 업적 기록을 찾을 수 없습니다: $id")

        userAchievementRepository.deleteById(existing.id)
    }
}
```

## domain/game/service/GameService.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.domain.game.service

import kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto.CreateGameRequest
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto.GameResponse
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto.UpdateGameRequest
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.GameRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional(readOnly = true)
class GameService(
    private val gameRepository: GameRepository
) {
    @Transactional
    fun createGame(request: CreateGameRequest): GameResponse {
        val saved = gameRepository.save(request.toEntity())
        return GameResponse.from(saved)
    }

    fun getGame(id: UUID): GameResponse {
        val game = gameRepository.findById(id)
            ?: throw NoSuchElementException("해당 ID의 게임을 찾을 수 없습니다: $id")
        return GameResponse.from(game)
    }

    fun getAllGames(): List<GameResponse> =
        gameRepository.findAll().map(GameResponse::from)

    @Transactional
    fun updateGame(id: UUID, request: UpdateGameRequest): GameResponse {
        val existing = gameRepository.findById(id)
            ?: throw NoSuchElementException("해당 ID의 게임을 찾을 수 없습니다: $id")

        existing.title = request.title
        existing.platform = request.platform
        existing.genre = request.genre
        existing.description = request.description
        existing.imageUrl = request.imageUrl

        return GameResponse.from(gameRepository.save(existing))
    }

    @Transactional
    fun deleteGame(id: UUID) {
        if (!gameRepository.deleteById(id)) {
            throw NoSuchElementException("삭제할 게임을 찾을 수 없습니다: $id")
        }
    }
}
```

## global/config/SecurityConfig.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.global.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableWebSecurity
class SecurityConfig(
    @Value($$"${cors.origin}") private val corsOrigin: String
) {
    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            cors {
                configurationSource = corsConfigurationSource()
            }
            csrf { disable() }
            sessionManagement {
                sessionCreationPolicy = SessionCreationPolicy.STATELESS
            }
            httpBasic { disable() }
            formLogin { disable() }
            logout { disable() }

            authorizeHttpRequests {
                authorize(HttpMethod.OPTIONS, "/**", permitAll)
                authorize("/api/v1/auth/**", permitAll)
                authorize("/scalar/**", permitAll)
                authorize("/v3/api-docs/**", permitAll)

                // 공용 게임 및 공용 업적 삭제는 ADMIN 권한만 허용
                authorize(HttpMethod.DELETE, "/api/v1/games/**", hasRole("ADMIN"))
                authorize(HttpMethod.DELETE, "/api/v1/achievements/**", hasRole("ADMIN"))

                authorize(anyRequest, authenticated)
            }
            oauth2ResourceServer {
                jwt {
                    jwtAuthenticationConverter = jwtAuthenticationConverter()
                }
            }
        }
        return http.build()
    }

    @Bean
    fun jwtAuthenticationConverter(): JwtAuthenticationConverter {
        return JwtAuthenticationConverter().apply {
            setJwtGrantedAuthoritiesConverter { jwt ->
                val appMetadata = jwt.getClaimAsMap("app_metadata")
                val role = appMetadata?.get("role")?.toString()?.uppercase()

                if (role == "ADMIN") {
                    listOf(
                        SimpleGrantedAuthority("ROLE_ADMIN"),
                        SimpleGrantedAuthority("ROLE_USER")
                    )
                } else {
                    listOf(SimpleGrantedAuthority("ROLE_USER"))
                }
            }
        }
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration().apply {
            allowedOrigins = corsOrigin.split(",").map { it.trim() }
            allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS")
            allowedHeaders = listOf("*")
            allowCredentials = true
        }
        return UrlBasedCorsConfigurationSource().apply {
            registerCorsConfiguration("/**", configuration)
        }
    }
}
```

## global/exception/ErrorResponse.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.global.exception

import java.time.OffsetDateTime

data class ErrorResponse(
    val timestamp: OffsetDateTime = OffsetDateTime.now(),
    val status: Int,
    val error: String,
    val message: String
)
```

## global/exception/GlobalExceptionHandler.kt

```kotlin
package kr.ac.kumoh.s20230664.wtp_backend.global.exception

import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.client.RestClientResponseException
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(NoSuchElementException::class)
    fun handleNotFound(e: NoSuchElementException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            ErrorResponse(
                status = HttpStatus.NOT_FOUND.value(),
                error = "Not Found",
                message = e.message ?: "요청한 리소스를 찾을 수 없습니다."
            )
        )

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(e: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val errorMessage = e.bindingResult.fieldErrors
            .joinToString(", ") { "${it.field}: ${it.defaultMessage}" }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ErrorResponse(
                status = HttpStatus.BAD_REQUEST.value(),
                error = "Bad Request",
                message = errorMessage
            )
        )
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(e: MethodArgumentTypeMismatchException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ErrorResponse(
                status = HttpStatus.BAD_REQUEST.value(),
                error = "Bad Request",
                message = "잘못된 형식의 파라미터입니다: ${e.name}"
            )
        )

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadable(e: HttpMessageNotReadableException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ErrorResponse(
                status = HttpStatus.BAD_REQUEST.value(),
                error = "Bad Request",
                message = "요청 본문의 형식이 올바르지 않습니다."
            )
        )

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrityViolation(e: DataIntegrityViolationException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ErrorResponse(
                status = HttpStatus.BAD_REQUEST.value(),
                error = "Bad Request",
                message = "데이터 무결성 제약 조건을 위반했습니다. (존재하지 않는 사용자 ID 등 입력값을 확인하세요)"
            )
        )

    // Supabase Auth 실패: 비밀번호 오류, 중복 가입, 만료된 리프레시 토큰 등
    @ExceptionHandler(RestClientResponseException::class)
    fun handleSupabaseAuthException(e: RestClientResponseException): ResponseEntity<ErrorResponse> {
        val status = HttpStatus.valueOf(e.statusCode.value())
        val message = when (status) {
            HttpStatus.BAD_REQUEST, HttpStatus.UNAUTHORIZED -> "인증에 실패했습니다. 이메일, 비밀번호 또는 토큰을 확인하세요."
            HttpStatus.UNPROCESSABLE_CONTENT -> "이미 등록된 이메일이거나 처리할 수 없는 요청입니다."
            else -> "인증 서버 처리 중 오류가 발생했습니다."
        }
        return ResponseEntity.status(status).body(
            ErrorResponse(
                status = status.value(),
                error = status.reasonPhrase,
                message = message
            )
        )
    }

    // 타인의 데이터 수정/삭제 시도 등 권한 위반 (403)
    @ExceptionHandler(AccessDeniedException::class, SecurityException::class)
    fun handleAccessDeniedException(e: Exception): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.FORBIDDEN).body(
            ErrorResponse(
                status = HttpStatus.FORBIDDEN.value(),
                error = "Forbidden",
                message = e.message ?: "해당 리소스에 대한 권한이 없습니다."
            )
        )

    // 내부 서버 오류 (500)
    @ExceptionHandler(Exception::class)
    fun handleGeneralException(e: Exception): ResponseEntity<ErrorResponse> {
        log.error("처리되지 않은 서버 예외 발생", e)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ErrorResponse(
                status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
                error = "Internal Server Error",
                message = "서버 내부 오류가 발생했습니다."
            )
        )
    }
}
```

