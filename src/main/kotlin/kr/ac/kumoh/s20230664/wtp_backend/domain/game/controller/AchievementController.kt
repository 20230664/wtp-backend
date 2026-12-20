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

    @Operation(summary = "공용 업적 삭제 (관리자 전용)")
    @DeleteMapping("/achievements/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteAchievement(
        @PathVariable id: UUID
    ) {
        achievementService.deleteAchievement(id)
    }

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