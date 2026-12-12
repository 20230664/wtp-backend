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