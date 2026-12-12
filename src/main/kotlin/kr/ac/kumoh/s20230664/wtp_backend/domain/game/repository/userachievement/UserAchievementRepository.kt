package kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.userachievement
import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity.UserAchievement
import java.util.*

interface UserAchievementRepository {
    fun save(userAchievement: UserAchievement): UserAchievement
    fun findById(id: UUID): UserAchievement?
    fun findAll(): List<UserAchievement>
    fun findAllByUserId(userId: UUID): List<UserAchievement>
    fun findAllByUserIdAndGameId(userId: UUID, gameId: UUID): List<UserAchievement>
    fun existsByUserIdAndAchievementId(userId: UUID, achievementId: UUID): Boolean
    fun deleteById(id: UUID): Boolean
}

