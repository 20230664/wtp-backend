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