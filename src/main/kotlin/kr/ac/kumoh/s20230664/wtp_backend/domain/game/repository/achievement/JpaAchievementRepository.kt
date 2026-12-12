package kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.achievement

import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity.Achievement
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.achievement.AchievementRepository
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import java.util.*

interface SpringDataAchievementRepository : JpaRepository<Achievement, UUID> {
    fun findAllByGameIdOrderByCreatedAtAsc(gameId: UUID): List<Achievement>
}

@Repository
class JpaAchievementRepository(
    private val jpaRepository: SpringDataAchievementRepository
) : AchievementRepository {
    override fun save(achievement: Achievement): Achievement = jpaRepository.save(achievement)

    override fun findById(id: UUID): Achievement? = jpaRepository.findByIdOrNull(id)

    override fun findAll(): List<Achievement> = jpaRepository.findAll()

    override fun findAllByGameId(gameId: UUID): List<Achievement> =
        jpaRepository.findAllByGameIdOrderByCreatedAtAsc(gameId)

    override fun deleteById(id: UUID): Boolean {
        if (!jpaRepository.existsById(id)) return false
        jpaRepository.deleteById(id)
        return true
    }
}