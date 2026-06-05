package com.example.ludo.controller;

import com.example.ludo.model.*;
import com.example.ludo.repository.PlayerRepository;
import com.example.ludo.service.GameService;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class GameController {

    private final GameService gameService;
    private final PlayerRepository playerRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public GameController(GameService gameService,
                          PlayerRepository playerRepository,
                          SimpMessagingTemplate messagingTemplate) {
        this.gameService = gameService;
        this.playerRepository = playerRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping("/game/create")
    @ResponseBody
    public GameRoom createRoom(
            @RequestParam int betAmount,
            @RequestParam int minPlayers) {
        return gameService.createRoom(betAmount, minPlayers);
    }

    @MessageMapping("/room/join")
    public void joinRoom(JoinRequest request) {
        Player player = playerRepository
                .findByPlayerId(request.getPlayerId())
                .orElseThrow(() -> new RuntimeException("Player not found"));

        GameRoom room = gameService.joinRoom(request.getRoomId(), player);

        GameState state = GameState.from(room);
        messagingTemplate.convertAndSend(
                "/topic/room/" + room.getRoomId(), state
        );
    }

    @MessageMapping("/game/roll")
    public void rollDice(RollRequest request) {
        int diceValue = gameService.rollDice(
                request.getRoomId(), request.getPlayerId()
        );

        // ✅ Send dice result
        DiceResult result = new DiceResult(request.getPlayerId(), diceValue);
        messagingTemplate.convertAndSend(
                "/topic/game/" + request.getRoomId(), result
        );

        // ✅ Send updated game state (turn change)
        GameRoom room = gameService.getRoom(request.getRoomId());
        GameState state = GameState.from(room);
        messagingTemplate.convertAndSend(
                "/topic/room/" + request.getRoomId(), state
        );
    }

    @MessageMapping("/game/move")
    public void moveToken(MoveRequest request) {
        GameRoom room = gameService.moveToken(
                request.getRoomId(),
                request.getPlayerId(),
                request.getTokenId()
        );

        GameState state = GameState.from(room);
        messagingTemplate.convertAndSend(
                "/topic/game/" + request.getRoomId(), state
        );
    }

    @GetMapping("/game/room/{roomId}")
    @ResponseBody
    public GameRoom getRoom(@PathVariable String roomId) {
        GameRoom room = gameService.getRoom(roomId);
        if (room == null) throw new RuntimeException("Room not found");
        return room;
    }

    @PostMapping("/game/abandon/{roomId}")
    @ResponseBody
    public String abandonRoom(@PathVariable String roomId) {
        gameService.abandonRoom(roomId);
        return "Room abandoned. Coins refunded to all players.";
    }
}