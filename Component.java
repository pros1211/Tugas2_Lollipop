//class untuk satuan komponen (circle atau line)
public class Component {
    private int row;
    private int col;
    private int type;

    public Component(int row, int col, int type) {
        this.row = row;
        this.col = col;
        this.type = type;
    }

    public int getRow() {
        return this.row;
    }

    public int getCol() {
        return this.col;
    }

    public int getType() {
        return this.type;
    }
}