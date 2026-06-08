package Strategy;

import Model.Player;

public class DefaultWinningStrategy implements IWinningStrategy{

    private final int boardSize;

    public DefaultWinningStrategy(int boardSize){
        this.boardSize = boardSize;
    }
    @Override
    public Boolean won(Player player) {
        return player.getPosition() >= boardSize;
    }
}
