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