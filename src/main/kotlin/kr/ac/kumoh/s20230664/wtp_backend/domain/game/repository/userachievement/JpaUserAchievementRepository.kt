package kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.userachievement
import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.entity.UserAchievement
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.userachievement.UserAchievementRepository
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import java.util.*

interface SpringDataUserAchievementRepository : JpaRepository<UserAchievement, UUID> {
    fun findAllByUserIdOrderByCreatedAtDesc(userId: UUID): List<UserAchievement>
    fun findAllByUserIdAndAchievementGameId(userId: UUID, gameId: UUID): List<UserAchievement>
    fun existsByUserIdAndAchievementId(userId: UUID, achievementId: UUID): Boolean
}

@Repository
class JpaUserAchievementRepository(
    private val jpaRepository: SpringDataUserAchievementRepository
) : UserAchievementRepository {
    override fun save(userAchievement: UserAchievement): UserAchievement =
        jpaRepository.save(userAchievement)

    override fun findById(id: UUID): UserAchievement? =
        jpaRepository.findByIdOrNull(id)

    override fun findAll(): List<UserAchievement> =
        jpaRepository.findAll()

    override fun findAllByUserId(userId: UUID): List<UserAchievement> =
        jpaRepository.findAllByUserIdOrderByCreatedAtDesc(userId)

    override fun findAllByUserIdAndGameId(userId: UUID, gameId: UUID): List<UserAchievement> =
        jpaRepository.findAllByUserIdAndAchievementGameId(userId, gameId)

    override fun existsByUserIdAndAchievementId(userId: UUID, achievementId: UUID): Boolean =
        jpaRepository.existsByUserIdAndAchievementId(userId, achievementId)

    override fun deleteById(id: UUID): Boolean {
        if (!jpaRepository.existsById(id)) return false
        jpaRepository.deleteById(id)
        return true
    }
}