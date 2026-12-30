import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        // baca input ukuran puzzle
        int row = sc.nextInt();
        int col = sc.nextInt();
        // inisialisasi ukuran puzzle
        Board board = new Board(row, col);
        // loop tiap input char puzzle
        sc.nextLine();
        for (int i = 0; i < row; i++) {
            String line = sc.nextLine();
            for (int j = 0; j < col; j++) {
                // baca simbol input
                char symbol = line.charAt(j);
                // kosong/titik (0), circle (1), horizontal line (2), vertical line (3)
                if (symbol == 'o') {
                    board.setCell(i, j, 1);
                } else if (symbol == '-') {
                    board.setCell(i, j, 2);
                } else if (symbol == '|') {
                    board.setCell(i, j, 3);
                } else {
                    board.setCell(i, j, 0);
                }
            }
        }
        // inisialisasi preprocessing untuk heuristik mencari posisi kandidat lollipop
        // yang belum lengkap
        Preprocessing preprocessing = new Preprocessing();
        // ambil semua kandidat posisi yang perlu dilengkapi dan valid
        List<List<Candidate>> candidatesList = preprocessing.generateCandidates(board);

        // ambil semua posisi lollipop yang sudah lengkap dari input
        List<Lollipop> fixed = preprocessing.getFixedLollipops();
        System.out.println("=== FIXED LOLLIPOPS ===");

        for (Lollipop lollipop : fixed) {
            System.out.println(lollipop);
        }

        System.out.println("\n=== Initial Component ===");

        for (Component component : preprocessing.getFixComponent()) {
            System.out.println(component.getRow() + " " + component.getCol() + " " + component.getType());
        }

        System.out.println("\n=== Candidates ===");

        for (int i = 0; i < candidatesList.size(); i++) {

            System.out.println("Clue " + i);

            for (Candidate candidate : candidatesList.get(i)) {
                System.out.println("Circle: " + candidate.getCircle().getRow() + " " + candidate.getCircle().getCol());
                System.out.println("Line: " + candidate.getLine().getRow() + " " + candidate.getLine().getCol());
            }

            System.out.println(
                    "Jumlah kandidat: " + candidatesList.get(i).size());
        }
        // GA disini
        int npm_ketua = 24019;
        // inisialisasi random number generator dengan seed 24019
        Random rand = new Random(npm_ketua);
        // array untuk menyimpan 10 angka seed untuk 10 kali run GA
        int[] seed = new int[10];
        // batas rentang angka random
        int batas = 1 << 16;
        for (int i = 0; i < seed.length; i++) {
            seed[i] = rand.nextInt(batas + 1);
        }
        int totalGeneration, maxPopulationSize = 0;
        // hyper parameter
        double crossoverRate = sc.nextDouble();
        double mutationRate = sc.nextDouble();
        double elistismPct = sc.nextDouble();

    }
}