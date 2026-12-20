package kr.ac.kumoh.s20230664.wtp_backend.domain.game.service

import kr.ac.kumoh.s20230664.wtp_backend.domain.achievement.dto.*
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.GameRepository
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.achievement.AchievementRepository
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.userachievement.UserAchievementRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.OffsetDateTime
import java.util.*

@Service
@Transactional(readOnly = true)
class AchievementService(
    private val gameRepository: GameRepository,
    private val achievementRepository: AchievementRepository,
    private val userAchievementRepository: UserAchievementRepository
) {
    // ================= 공용 업적 (Achievement) =================

    @Transactional
    fun createAchievement(gameId: UUID, request: CreateAchievementRequest): AchievementResponse {
        val game = gameRepository.findById(gameId)
            ?: throw NoSuchElementException("해당 ID의 게임을 찾을 수 없습니다: $gameId")
        val saved = achievementRepository.save(request.toEntity(game))
        return AchievementResponse.from(saved)
    }

    fun getAchievementsByGame(gameId: UUID): List<AchievementResponse> {
        if (gameRepository.findById(gameId) == null) {
            throw NoSuchElementException("해당 ID의 게임을 찾을 수 없습니다: $gameId")
        }
        return achievementRepository.findAllByGameId(gameId).map(AchievementResponse::from)
    }

    @Transactional
    fun deleteAchievement(id: UUID) {
        if (!achievementRepository.deleteById(id)) {
            throw NoSuchElementException("삭제할 공용 업적을 찾을 수 없습니다: $id")
        }
    }

    // ================= 개인 업적 기록 (UserAchievement - SongService 역할) =================

    @Transactional
    fun createUserAchievement(userId: UUID, request: CreateUserAchievementRequest): UserAchievementResponse {
        val achievement = achievementRepository.findById(request.achievementId)
            ?: throw NoSuchElementException("해당 ID의 업적을 찾을 수 없습니다: ${request.achievementId}")

        if (userAchievementRepository.existsByUserIdAndAchievementId(userId, request.achievementId)) {
            throw IllegalArgumentException("이미 등록된 업적 기록입니다: ${request.achievementId}")
        }

        val saved = userAchievementRepository.save(request.toEntity(userId, achievement))
        return UserAchievementResponse.from(saved)
    }

    fun getUserAchievement(userId: UUID, id: UUID): UserAchievementResponse {
        val ua = userAchievementRepository.findById(id)
            ?.takeIf { it.userId == userId }
            ?: throw NoSuchElementException("해당 ID의 개인 업적 기록을 찾을 수 없습니다: $id")
        return UserAchievementResponse.from(ua)
    }

    fun getAllUserAchievements(userId: UUID, gameId: UUID? = null): List<UserAchievementResponse> {
        val list = if (gameId != null) {
            userAchievementRepository.findAllByUserIdAndGameId(userId, gameId)
        } else {
            userAchievementRepository.findAllByUserId(userId)
        }
        return list.map(UserAchievementResponse::from)
    }

    @Transactional
    fun updateUserAchievement(userId: UUID, id: UUID, request: UpdateUserAchievementRequest): UserAchievementResponse {
        val existing = userAchievementRepository.findById(id)
            ?.takeIf { it.userId == userId }
            ?: throw NoSuchElementException("해당 ID의 개인 업적 기록을 찾을 수 없습니다: $id")

        if (existing.status != "COMPLETED" && request.status == "COMPLETED") {
            existing.achievedAt = OffsetDateTime.now()
        } else if (request.status != "COMPLETED") {
            existing.achievedAt = null
        }

        existing.status = request.status
        existing.memo = request.memo

        return UserAchievementResponse.from(userAchievementRepository.save(existing))
    }

    @Transactional
    fun deleteUserAchievement(userId: UUID, id: UUID) {
        val existing = userAchievementRepository.findById(id)
            ?.takeIf { it.userId == userId }
            ?: throw NoSuchElementException("삭제할 개인 업적 기록을 찾을 수 없습니다: $id")

        userAchievementRepository.deleteById(existing.id)
    }
}