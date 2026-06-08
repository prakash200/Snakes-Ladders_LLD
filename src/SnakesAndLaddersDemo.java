import Model.*;
import Strategy.DefaultWinningStrategy;
import Strategy.ITurnStrategy;
import Strategy.IWinningStrategy;
import Strategy.RoundRobinStrategy;

import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class SnakesAndLaddersDemo {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        System.out.println("\nSnakes and Ladders!");


        List<BoardItem> snakesLadders = List.of(
                new Snake(20,2), new Snake(26,4),
                new Ladder(3, 16), new Ladder(9, 23)
        );
        Board board = new Board(1,40, snakesLadders);

        List<Player> players = List.of(
                new Player(1, "Alice"),
                new Player(2, "Bob"),
                new Player(3, "Prakash")
        );

        Dice dice = new Dice(6);
        ITurnStrategy turnStrategy = new RoundRobinStrategy(players);
        IWinningStrategy winningStrategy = new DefaultWinningStrategy(40);

        Game game = new Game(1,board, dice, turnStrategy, winningStrategy);
        game.play();
    }

}