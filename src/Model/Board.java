package Model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Board {

    private int boardId;
    private int boardSize;
    private Map<Integer, Integer> boardItems;

    public Board(int boardId, int boardSize, List<BoardItem> snakesLadders){
        this.boardSize = boardSize;
        this.boardId = boardId;
        this.boardItems = new HashMap<>();

        for (BoardItem boardItem : snakesLadders) {
            boardItems.put(boardItem.getStart(), boardItem.getEnd());
        }
    }

    public void move(Player player, Dice dice){
        int rolledNumber = dice.getRandomNumber();

        System.out.printf("%s rolled %d\n", player.getPlayerName(),rolledNumber);

        int tempPosition = player.getPosition()+rolledNumber;
        int finalPosition = generateFinalPosition(tempPosition);

        if (finalPosition>tempPosition){
            System.out.printf("%s has hit ladder and jumped from %d to %d\n", player.getPlayerName(), tempPosition, finalPosition);

        }else if (finalPosition< tempPosition){
            System.out.printf("%s has hit snake and slided from %d to %d\n", player.getPlayerName(), tempPosition, finalPosition);
        }
        player.setPosition(finalPosition);

        System.out.printf("Final Position : %d\n\n" , player.getPosition());

    }

    public int generateFinalPosition(int position){
        return boardItems.getOrDefault(position, position);
    }


}
