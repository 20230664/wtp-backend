package kr.ac.kumoh.s20230664.wtp_backend.domain.game.service

import kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto.CreateGameRequest
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto.GameResponse
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto.UpdateGameRequest
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.repository.GameRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional(readOnly = true)
class GameService(
    private val gameRepository: GameRepository
) {
    @Transactional
    fun createGame(request: CreateGameRequest): GameResponse {
        val saved = gameRepository.save(request.toEntity())
        return GameResponse.from(saved)
    }

    fun getGame(id: UUID): GameResponse {
        val game = gameRepository.findById(id)
            ?: throw NoSuchElementException("해당 ID의 게임을 찾을 수 없습니다: $id")
        return GameResponse.from(game)
    }

    fun getAllGames(): List<GameResponse> =
        gameRepository.findAll().map(GameResponse::from)

    @Transactional
    fun updateGame(id: UUID, request: UpdateGameRequest): GameResponse {
        val existing = gameRepository.findById(id)
            ?: throw NoSuchElementException("해당 ID의 게임을 찾을 수 없습니다: $id")

        existing.title = request.title
        existing.platform = request.platform
        existing.genre = request.genre
        existing.description = request.description
        existing.imageUrl = request.imageUrl

        return GameResponse.from(gameRepository.save(existing))
    }

    @Transactional
    fun deleteGame(id: UUID) {
        if (!gameRepository.deleteById(id)) {
            throw NoSuchElementException("삭제할 게임을 찾을 수 없습니다: $id")
        }
    }
}