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
    @Id
    val id: UUID = UUID.randomUUID(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    var title: String,
    var platform: String,
    var genre: String,

    @Column(columnDefinition = "TEXT")
    var description: String = ""
)