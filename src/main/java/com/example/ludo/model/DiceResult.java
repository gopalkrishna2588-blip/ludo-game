package com.example.ludo.model;

public class DiceResult {
    private String playerId;
    private int diceValue;

    public DiceResult(String playerId, int diceValue) {
        this.playerId = playerId;
        this.diceValue = diceValue;
    }

    public String getPlayerId() { return playerId; }
    public void setPlayerId(String playerId) { this.playerId = playerId; }

    public int getDiceValue() { return diceValue; }
    public void setDiceValue(int diceValue) { this.diceValue = diceValue; }
}