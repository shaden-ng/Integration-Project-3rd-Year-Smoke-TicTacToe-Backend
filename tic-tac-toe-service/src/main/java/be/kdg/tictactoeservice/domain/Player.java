package be.kdg.tictactoeservice.domain;

public class Player {
    private String userName;
    private Symbol symbol;
    private String profilePicture;

    public Player(String userName, Symbol symbol) {
        this.userName = userName;
        this.symbol = symbol;
    }
}