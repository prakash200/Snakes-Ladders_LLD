package Model;

public class Snake extends BoardItem{
    public Snake(int start, int end){
        super(start, end);
        validateSnake(start, end);
    }

    private void validateSnake(int start, int end){
        if (start <= end){
            throw new IllegalArgumentException("Snake head must be greater than snake tail. Head: " + start + ", Tail: " + end);
        }
    }
}
