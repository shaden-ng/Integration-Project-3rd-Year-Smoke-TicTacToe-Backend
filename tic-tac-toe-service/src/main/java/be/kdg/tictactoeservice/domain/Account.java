package be.kdg.tictactoeservice.domain;

public class Account extends Player {
    private String id;

    public Account(String id, Symbol symbol) {
        super(id, symbol);  // Uses id as userName for now
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
