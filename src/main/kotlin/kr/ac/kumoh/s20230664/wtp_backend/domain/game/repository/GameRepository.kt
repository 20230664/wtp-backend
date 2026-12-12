package kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository

import kr.ac.kumoh.s20230664.wtp_backend.domain.game.entity.Game
import java.util.*

interface GameRepository {
    fun save(game: Game): Game
    fun findById(id: UUID): Game?
    fun findAll(): List<Game>
    fun deleteById(id: UUID): Boolean
}