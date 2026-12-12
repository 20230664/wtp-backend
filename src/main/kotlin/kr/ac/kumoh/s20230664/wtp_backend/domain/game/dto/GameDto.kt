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