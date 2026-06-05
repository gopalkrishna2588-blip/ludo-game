package com.example.ludo.service;

import com.example.ludo.model.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GameService {

    private final Map<String, GameRoom> rooms = new HashMap<>();
    private final CoinService coinService;

    public GameService(CoinService coinService) {
        this.coinService = coinService;
    }

    public GameRoom createRoom(int betAmount, int minPlayers) {
        if (minPlayers != 2 && minPlayers != 4) {
            throw new RuntimeException("Only 2 or 4 players allowed!");
        }
        GameRoom room = new GameRoom();
        room.setRoomId(UUID.randomUUID().toString());
        room.setStatus(GameStatus.WAITING);
        room.setBetAmount(betAmount);
        room.setMinPlayers(minPlayers);
        rooms.put(room.getRoomId(), room);
        return room;
    }

    public GameRoom getRoom(String roomId) {
        return rooms.get(roomId);
    }

    public GameRoom joinRoom(String roomId, Player player) {
        GameRoom room = rooms.get(roomId);
        if (room == null) throw new RuntimeException("Room not found");
        if (room.getStatus() != GameStatus.WAITING) throw new RuntimeException("Game already started");

        coinService.deductBet(player, room.getBetAmount());

        boolean joined = room.addPlayer(player);
        if (!joined) throw new RuntimeException("Room is full");

        return room;
    }

    public int rollDice(String roomId, String playerId) {
        GameRoom room = getRoom(roomId);

        Player currentPlayer = room.getCurrentTurnPlayer();
        if (!currentPlayer.getPlayerId().equals(playerId)) {
            throw new RuntimeException("Not your turn!");
        }

        int diceValue = new Random().nextInt(6) + 1;
        room.setLastDiceValue(diceValue);

        // ✅ Auto skip turn if dice != 6 and all tokens at home
        if (diceValue != 6) {
            List<Token> tokens = room.getPlayerTokens().get(playerId);
            boolean allAtHome = tokens.stream().allMatch(Token::isAtHome);
            if (allAtHome) {
                room.nextTurn();
            }
        }

        return diceValue;
    }

    public GameRoom moveToken(String roomId, String playerId, String tokenId) {
        GameRoom room = getRoom(roomId);
        int dice = room.getLastDiceValue();

        Token token = findToken(room, playerId, tokenId);
        if (token == null) throw new RuntimeException("Token not found");

        if (token.isAtHome()) {
            if (dice == 6) {
                token.setAtHome(false);
                token.setPosition(getStartPosition(token.getColor()));
            } else {
                throw new RuntimeException("Need a 6 to move token out!");
            }
        } else {
            int newPosition = token.getPosition() + dice;

            if (newPosition >= 52) {
                token.setFinished(true);
                token.setPosition(52);
            } else {
                captureOpponentToken(room, playerId, newPosition);
                token.setPosition(newPosition);
            }
        }

        if (hasPlayerWon(room, playerId)) {
            room.setStatus(GameStatus.FINISHED);

            Player winner = room.getPlayers().stream()
                    .filter(p -> p.getPlayerId().equals(playerId))
                    .findFirst()
                    .orElse(null);

            if (winner != null) {
                int totalPot = room.getBetAmount() * room.getPlayers().size();
                coinService.awardWinner(winner, totalPot);
            }
        }

        if (dice != 6) {
            room.nextTurn();
        }

        return room;
    }

    public void abandonRoom(String roomId) {
        GameRoom room = rooms.get(roomId);
        if (room == null) return;

        if (room.getStatus() != GameStatus.FINISHED) {
            for (Player player : room.getPlayers()) {
                coinService.refundBet(player, room.getBetAmount());
            }
        }

        rooms.remove(roomId);
    }

    private boolean hasPlayerWon(GameRoom room, String playerId) {
        List<Token> tokens = room.getPlayerTokens().get(playerId);
        if (tokens == null) return false;
        return tokens.stream().allMatch(Token::isFinished);
    }

    private void captureOpponentToken(GameRoom room, String currentPlayerId, int position) {
        List<Integer> safeSquares = Arrays.asList(0, 8, 13, 21, 26, 34, 39, 47);
        if (safeSquares.contains(position)) return;

        for (Map.Entry<String, List<Token>> entry : room.getPlayerTokens().entrySet()) {
            if (entry.getKey().equals(currentPlayerId)) continue;

            for (Token token : entry.getValue()) {
                if (!token.isAtHome() && !token.isFinished()
                        && token.getPosition() == position) {
                    token.setAtHome(true);
                    token.setPosition(-1);
                }
            }
        }
    }

    private Token findToken(GameRoom room, String playerId, String tokenId) {
        List<Token> tokens = room.getPlayerTokens().get(playerId);
        if (tokens == null) return null;
        return tokens.stream()
                .filter(t -> t.getTokenId().equals(tokenId))
                .findFirst()
                .orElse(null);
    }

    private int getStartPosition(String color) {
        switch (color) {
            case "RED":    return 0;
            case "GREEN":  return 13;
            case "YELLOW": return 26;
            case "BLUE":   return 39;
            default:       return 0;
        }
    }
}