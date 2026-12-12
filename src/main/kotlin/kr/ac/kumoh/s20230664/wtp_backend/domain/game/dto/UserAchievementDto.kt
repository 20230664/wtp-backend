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