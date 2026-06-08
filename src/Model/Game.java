package Model;

import java.util.List;
import Enum.GameStatus;
import Strategy.ITurnStrategy;
import Strategy.IWinningStrategy;

public class Game {

    private int gameId;
    private final Board board;
    private final Dice dice;
    private Boolean hasWon;
    private GameStatus gameStatus;
    private final ITurnStrategy turnStrategy;
    private final IWinningStrategy winningStrategy;

    public Game(int gameId, Board board, Dice dice, ITurnStrategy turnStrategy, IWinningStrategy winningStrategy){
        this.gameId = gameId;
        this.board = board;
        this.dice = dice;
        this.gameStatus = GameStatus.NOT_STARTED;
        this.hasWon = false;
        this.turnStrategy = turnStrategy;
        this.winningStrategy = winningStrategy;
    }

    public void play(){
        gameStatus = GameStatus.STARTED;
        System.out.println("Game has Started\n");
        while (!hasWon){
            Player currentPlayer = turnStrategy.getNextPlayer();
            System.out.printf("%s current score : %d\n", currentPlayer.getPlayerName(), currentPlayer.getPosition());
            board.move(currentPlayer, dice);
            hasWon = winningStrategy.won(currentPlayer);
            if (hasWon){
                gameStatus = GameStatus.FINISHED;
                System.out.printf("%s has won with score %d\n", currentPlayer.getPlayerName(), currentPlayer.getPosition());

            }

        }
    }
}
