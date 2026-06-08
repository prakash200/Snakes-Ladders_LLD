package Model;

public class Player {
    private final int playerId;

    public String getPlayerName() {
        return playerName;
    }

    private final String playerName;
    private int currentRolledNumber;
    private int position;

    public int getPlayerId() {
        return playerId;
    }

    public Player(int playerId, String playerName){
        this.playerId = playerId;
        this.playerName = playerName;
        this.currentRolledNumber = 0;
        this.position = 0;
    }

    public void setCurrentRolledNumber(int currentRolledNumber) {
        this.currentRolledNumber = currentRolledNumber;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public int getCurrentRolledNumber() {
        return currentRolledNumber;
    }

    public int getPosition(){
        return position;

    }
}
