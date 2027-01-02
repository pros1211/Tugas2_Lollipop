public class Board{
    private int board[][];
    public Board(int row, int col){
        this.board=new int[row][col];
    }
    public int[][] getBoard(){
        return this.board;
    }
    public int getRowLength(){
        return this.board.length;
    }
    public int getColLength(){
        return this.board[0].length;
    }
    public int getCell(int row, int col){
        return this.board[row][col];
    }
    public void setCell(int row, int col, int type){
        this.board[row][col]=type;
    }
    public Board copyBoard(Board original) {

        Board copy = new Board(
                original.getRowLength(),
                original.getColLength()
        );

        for (int i = 0; i < original.getRowLength(); i++) {
            for (int j = 0; j < original.getColLength(); j++) {
                copy.setCell(i, j, original.getCell(i, j));
            }
        }

        return copy;
    }
}
