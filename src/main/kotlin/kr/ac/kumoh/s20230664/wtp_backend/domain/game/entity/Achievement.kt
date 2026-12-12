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