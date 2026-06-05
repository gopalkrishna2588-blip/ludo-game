package com.example.ludo.service;

import com.example.ludo.model.Player;
import com.example.ludo.repository.PlayerRepository;
import org.springframework.stereotype.Service;

@Service
public class CoinService {

    private final PlayerRepository playerRepository;

    public CoinService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    // ─── Deduct coins when player joins room ───────────────────
    public void deductBet(Player player, int betAmount) {
        if (player.getCoins() < betAmount) {
            throw new RuntimeException("Not enough coins! You have "
                    + player.getCoins() + " but need " + betAmount);
        }
        player.setCoins(player.getCoins() - betAmount);
        playerRepository.save(player);
    }

    // ─── Award coins to winner ─────────────────────────────────
    public void awardWinner(Player winner, int totalCoins) {
        winner.setCoins(winner.getCoins() + totalCoins);
        playerRepository.save(winner);
    }

    // ─── Refund coins to a player (if game abandoned) ──────────
    public void refundBet(Player player, int betAmount) {
        player.setCoins(player.getCoins() + betAmount);
        playerRepository.save(player);
    }
}