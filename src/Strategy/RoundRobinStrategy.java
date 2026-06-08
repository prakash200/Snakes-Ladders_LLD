package Strategy;

import Model.Player;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class RoundRobinStrategy implements ITurnStrategy{

    private final Queue<Player> players;

    public RoundRobinStrategy(List<Player> players){
        this.players = new LinkedList<>(players);
    }


    @Override
    public Player getNextPlayer() {
        Player currentPlayer = players.poll();
        players.add(currentPlayer);
        return currentPlayer;
    }
}
