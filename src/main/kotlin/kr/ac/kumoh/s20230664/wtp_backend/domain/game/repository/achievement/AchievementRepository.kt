package kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.achievement
import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity.Achievement
import java.util.*

interface AchievementRepository {
    fun save(achievement: Achievement): Achievement
    fun findById(id: UUID): Achievement?
    fun findAll(): List<Achievement>
    fun findAllByGameId(gameId: UUID): List<Achievement>
    fun deleteById(id: UUID): Boolean
}