package com.example.ludo.model;

import java.util.*;

public class GameRoom {

    private String roomId;
    private GameStatus status;
    private List<Player> players = new ArrayList<>();

    private int currentTurnIndex = 0;
    private int lastDiceValue = 0;
    private int maxPlayers = 4;
    private int minPlayers = 2;  // ✅ default 2
    private int betAmount = 0;

    private Map<String, List<Token>> playerTokens = new HashMap<>();

    public boolean addPlayer(Player player) {
        if (players.size() >= maxPlayers) {
            return false;
        }
        players.add(player);

        String color = getColorForIndex(players.size() - 1);
        List<Token> tokens = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            tokens.add(new Token(color + "-T" + i, color, player.getPlayerId()));
        }
        playerTokens.put(player.getPlayerId(), tokens);

        // ✅ FIXED — starts when minPlayers reached, not maxPlayers
        if (players.size() >= minPlayers) {
            this.status = GameStatus.STARTED;
        }

        return true;
    }

    public Player getCurrentTurnPlayer() {
        if (players.isEmpty()) return null;
        return players.get(currentTurnIndex);
    }

    public void nextTurn() {
        currentTurnIndex = (currentTurnIndex + 1) % players.size();
    }

    private String getColorForIndex(int index) {
        String[] colors = {"RED", "GREEN", "YELLOW", "BLUE"};
        return colors[index];
    }

    // ─── Getters & Setters ─────────────────────────────────────

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public GameStatus getStatus() { return status; }
    public void setStatus(GameStatus status) { this.status = status; }

    public List<Player> getPlayers() { return players; }

    public int getCurrentTurnIndex() { return currentTurnIndex; }
    public void setCurrentTurnIndex(int i) { this.currentTurnIndex = i; }

    public int getLastDiceValue() { return lastDiceValue; }
    public void setLastDiceValue(int lastDiceValue) { this.lastDiceValue = lastDiceValue; }

    public int getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; }

    public int getMinPlayers() { return minPlayers; }
    public void setMinPlayers(int minPlayers) { this.minPlayers = minPlayers; } // ✅ ADDED

    public int getBetAmount() { return betAmount; }
    public void setBetAmount(int betAmount) { this.betAmount = betAmount; }

    public Map<String, List<Token>> getPlayerTokens() { return playerTokens; }
}