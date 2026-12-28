import java.util.List;
import java.util.Scanner;
public class Main{
    public static void main(String[] args) {
        Scanner sc=new Scanner(System.in);
        int row=sc.nextInt();
        int col=sc.nextInt();
        Board board=new Board(row, col);
        for(int i=0;i<row;i++){
            for(int j=0;j<col;j++){
                char symbol=sc.next().charAt(0);
//                kosong/titik (0), circle (1), horizontal line (2), vertical line (3)
                if(symbol=='o'){
                    board.setCell(i, j, 1);
                }
                else if(symbol=='-'){
                    board.setCell(i, j, 2);
                }else if(symbol=='|'){
                    board.setCell(i, j, 3);
                }else{
                    board.setCell(i, j, 0);
                }
            }
        }
        Preprocessing preprocessing=new Preprocessing();
//        ambil semua posisi lollipop yang sudah lengkap dari input
        List<Lollipop> fixed = preprocessing.getFixedLollipops();
        // ambil semua kandidat posisi yang perlu dilengkapi dan valid
        List<Candidate> candidatesList = preprocessing.generateCandidates(board);
//        GA disini

    }
}