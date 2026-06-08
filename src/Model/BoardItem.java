package Model;

public abstract class BoardItem {

    private final int start;
    private final int end;

    public BoardItem(int start, int end) {
        this.start = start;
        this.end = end;
    }


    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }
}
