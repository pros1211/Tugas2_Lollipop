public class Lollipop {
    private int circleRow;
    private int circleCol;
    private int lineRow;
    private int lineCol;
    private int type;

    public Lollipop(int circleRow, int circleCol, int lineRow, int lineCol, int type) {
        this.circleCol = circleCol;
        this.circleRow = circleRow;
        this.lineCol = lineCol;
        this.lineRow = lineRow;
        this.type = type;
    }

    public int getCircleRow() {
        return circleRow;
    }

    public int getCircleCol() {
        return circleCol;
    }

    public int getLineRow() {
        return lineRow;
    }

    public int getLineCol() {
        return lineCol;
    }

    public int getType() {
        return type;
    }
}