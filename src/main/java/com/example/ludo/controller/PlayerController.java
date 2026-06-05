package com.example.ludo.controller;

import com.example.ludo.model.Player;
import com.example.ludo.repository.PlayerRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/player")
public class PlayerController {

    private final PlayerRepository playerRepository;

    public PlayerController(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @PostMapping("/register")
    public Player register(@RequestBody Player player) {
        player.setCoins(1000);
        return playerRepository.save(player);
    }

    @GetMapping("/{playerId}")
    public Player getPlayer(@PathVariable String playerId) {
        return playerRepository.findByPlayerId(playerId)
                .orElseThrow(() -> new RuntimeException("Player not found"));
    }
}