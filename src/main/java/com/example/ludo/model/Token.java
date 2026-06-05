package com.example.ludo.model;

public class Token {

    private String tokenId;
    private int position;    // -1 = still in home base
    private String color;    // RED, GREEN, YELLOW, BLUE
    private String ownerId;  // playerId who owns this token
    private boolean atHome;      // true = not yet entered the board
    private boolean finished;    // true = reached center (won)

    public Token() {
    }

    public Token(String tokenId, String color, String ownerId) {
        this.tokenId = tokenId;
        this.color = color;
        this.ownerId = ownerId;
        this.position = -1;   // starts off the board
        this.atHome = true;
        this.finished = false;
    }

    // Getters & Setters

    public String getTokenId() { return tokenId; }
    public void setTokenId(String tokenId) { this.tokenId = tokenId; }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public boolean isAtHome() { return atHome; }
    public void setAtHome(boolean atHome) { this.atHome = atHome; }

    public boolean isFinished() { return finished; }
    public void setFinished(boolean finished) { this.finished = finished; }
}