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