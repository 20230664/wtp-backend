package kr.ac.kumoh.s20230664.wtp_backend.domain.game.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto.CreateGameRequest
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto.GameResponse
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.dto.UpdateGameRequest
import kr.ac.kumoh.s20230664.wtp_backend.domain.game.service.GameService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.*

@Tag(name = "Games", description = "공용 게임 관리 API")
@RestController
@RequestMapping("/api/v1/games")
class GameController(
    private val gameService: GameService
) {
    @Operation(summary = "공용 게임 등록")
    @PostMapping
    fun createGame(
        @Valid @RequestBody request: CreateGameRequest
    ): ResponseEntity<GameResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(gameService.createGame(request))

    @Operation(summary = "공용 게임 단건 조회")
    @GetMapping("/{id}")
    fun getGame(
        @PathVariable id: UUID
    ): ResponseEntity<GameResponse> =
        ResponseEntity.ok(gameService.getGame(id))

    @Operation(summary = "공용 게임 전체 조회")
    @GetMapping
    fun getAllGames(): ResponseEntity<List<GameResponse>> =
        ResponseEntity.ok(gameService.getAllGames())

    @Operation(summary = "공용 게임 수정")
    @PutMapping("/{id}")
    fun updateGame(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateGameRequest
    ): ResponseEntity<GameResponse> =
        ResponseEntity.ok(gameService.updateGame(id, request))

    @Operation(summary = "공용 게임 삭제")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteGame(
        @PathVariable id: UUID
    ) {
        gameService.deleteGame(id)
    }
}