package com.example.ludo.model;

import java.util.List;
import java.util.Map;

public class GameState {

    private String roomId;
    private GameStatus status;
    private List<Player> players;

    // Whose turn it is
    private String currentTurnPlayerId;
    private String currentTurnPlayerName;

    // Last dice rolled
    private int lastDiceValue;

    // All tokens for all players
    // Key = playerId, Value = list of 4 tokens
    private Map<String, List<Token>> playerTokens;

    // Winner info (null until game is finished)
    private String winnerId;
    private String winnerName;

    // Message to show on screen
    private String message;

    // ─── Constructor ───────────────────────────────────────────

    public GameState() {}

    // ─── Build GameState from GameRoom ─────────────────────────
    // Call this after every action to create a snapshot

    public static GameState from(GameRoom room) {
        GameState state = new GameState();

        state.setRoomId(room.getRoomId());
        state.setStatus(room.getStatus());
        state.setPlayers(room.getPlayers());
        state.setLastDiceValue(room.getLastDiceValue());
        state.setPlayerTokens(room.getPlayerTokens());

        // Set whose turn it is
        Player currentPlayer = room.getCurrentTurnPlayer();
        if (currentPlayer != null) {
            state.setCurrentTurnPlayerId(currentPlayer.getPlayerId());
            state.setCurrentTurnPlayerName(currentPlayer.getName());
        }

        // Set winner if game is finished
        if (room.getStatus() == GameStatus.FINISHED) {
            state.setWinnerId(currentPlayer.getPlayerId());
            state.setWinnerName(currentPlayer.getName());
            state.setMessage("🎉 " + currentPlayer.getName() + " has won the game!");
        } else {
            state.setMessage(currentPlayer != null
                    ? currentPlayer.getName() + "'s turn — Roll the dice!"
                    : "Waiting for players...");
        }

        return state;
    }

    // ─── Getters & Setters ─────────────────────────────────────

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public GameStatus getStatus() { return status; }
    public void setStatus(GameStatus status) { this.status = status; }

    public List<Player> getPlayers() { return players; }
    public void setPlayers(List<Player> players) { this.players = players; }

    public String getCurrentTurnPlayerId() { return currentTurnPlayerId; }
    public void setCurrentTurnPlayerId(String currentTurnPlayerId) { this.currentTurnPlayerId = currentTurnPlayerId; }

    public String getCurrentTurnPlayerName() { return currentTurnPlayerName; }
    public void setCurrentTurnPlayerName(String currentTurnPlayerName) { this.currentTurnPlayerName = currentTurnPlayerName; }

    public int getLastDiceValue() { return lastDiceValue; }
    public void setLastDiceValue(int lastDiceValue) { this.lastDiceValue = lastDiceValue; }

    public Map<String, List<Token>> getPlayerTokens() { return playerTokens; }
    public void setPlayerTokens(Map<String, List<Token>> playerTokens) { this.playerTokens = playerTokens; }

    public String getWinnerId() { return winnerId; }
    public void setWinnerId(String winnerId) { this.winnerId = winnerId; }

    public String getWinnerName() { return winnerName; }
    public void setWinnerName(String winnerName) { this.winnerName = winnerName; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}