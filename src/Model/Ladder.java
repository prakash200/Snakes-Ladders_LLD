package Model;

public class Ladder extends BoardItem{

    public Ladder(int start, int end){
        super(start, end);
        validateLadder(start, end);
    }

    private void validateLadder(int start, int end){
        if (start >= end){
            throw new IllegalArgumentException("Ladder base must be less than ladder top. Base: " + start + ", Top: " + end);
        }
        if (start < 1){
            throw new IllegalArgumentException("Ladder base cannot be less than 1. Base: " + start);
        }
    }
}