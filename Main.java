import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        sc.useLocale(Locale.US);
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
        List<List<Lollipop>> candidatesList = preprocessing.generateCandidates(board);

        // ambil semua posisi lollipop yang sudah lengkap dari input
        List<Lollipop> fixed = preprocessing.getFixedLollipops();
        System.out.println("=== FIXED LOLLIPOPS ===");

        for (Lollipop lollipop : fixed) {
            System.out.println(lollipop);
        }
        System.out.println("\n=== Initial Component ===");
//        semua lollipop yang belum lengkap dari input

        for (Component component : preprocessing.getFixComponent()) {
            System.out.println(component.getRow() + " " + component.getCol() + " " + component.getType());
        }
//      semua kandidat posisi untuk melengkapi
        System.out.println("\n=== Kandidat posisi ===");

        for (int i = 0; i < candidatesList.size(); i++) {
            System.out.println("Lollipop " + i+1);
            for (Lollipop candidate : candidatesList.get(i)) {
                System.out.println("Circle: " + candidate.getCircleRow() + " " + candidate.getCircleCol());
                System.out.println("Line: " + candidate.getLineRow() + " " + candidate.getLineCol());
            }
            System.out.println("Jumlah kandidat: " + candidatesList.get(i).size());
        }
//        array penanda cell kosong yang bisa digunakan '0' berarti boleh digunakan kandidat '-1' tidak
        System.out.println("\nArray Penanda:\n");
        int[][] penanda = preprocessing.getPenanda();

        for (int[] baris : penanda) {
            System.out.println(Arrays.toString(baris));
        }

        for (int i = 0; i < candidatesList.size(); i++) {
            System.out.printf("Lollipop %d: %d kandidat%n",
                    i+1, candidatesList.get(i).size());
        }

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
        // hyper parameter
        int totalGeneration, maxPopulationSize = 0;
        maxPopulationSize = sc.nextInt();
        double crossoverRate = sc.nextDouble();
        double mutationRate = sc.nextDouble();
        double elistismPct = sc.nextDouble();
//        evaluation budget untuk menentukan berapa total generasi yang dievaluasi
        int evaluationBudget = 0;
        if (row == 6) {
            evaluationBudget = 10000;
        } else if (row <= 15) {
            evaluationBudget = 50000;
        } else if (row <= 25) {
            evaluationBudget = 100000;
        }
        totalGeneration = evaluationBudget / maxPopulationSize;
//        batas waktu
        long batasWaktuMs = 5 * 60 * 1000;
//        daftar konfigurasi
        String[] daftarKromosom = {"bit", "int"};
        String[] pilihanParentSelect = {"roulette", "tournament"};
        String[] pilihanCrossover = {"onepoint", "twopoint"};
        String[] pilihanMutation = {"random", "conflict"};
        int modelNum = 0;
        long totalExecutionTime = 0;
//        loop tiap konfigurasi GA
        for (String tipeKromosom : daftarKromosom) {
            for (String parentSelect : pilihanParentSelect) {
                for (String crossover : pilihanCrossover) {
                    for (String mutation : pilihanMutation) {
                        modelNum++;
                        String modelId = String.format("M%02d", modelNum);
                        double totalCost = 0;
//                        best cost generasi sekarang
                        double bestCost = Double.POSITIVE_INFINITY;
//                        worst cost generasi sekarang
                        double worstCost = Double.NEGATIVE_INFINITY;
//                        board terbaik berdasarkan cost dan jumlah konflik
                        Board bestBoard = null;
                        double bestRepairedCost = Double.POSITIVE_INFINITY;
//                        loop kesepuluh seed random
                        for (int ct = 0; ct < seed.length; ct++) {
                            Random rnd = new Random(seed[ct]);
//                            run GA
                            LollipopGA GA = new LollipopGA(rnd, candidatesList, tipeKromosom, maxPopulationSize, totalGeneration, elistismPct, crossoverRate, mutationRate, batasWaktuMs);
                            long startTime = System.nanoTime();
                            Individual result = GA.run(parentSelect, crossover, mutation, board);
//                            decode tiap individu hasil GA ke board
                            Board resultBoard = result.toBoard(board);
                            System.out.println("Individual: " + ct);
                            System.out.println("Cost: " + result.cost);
                            System.out.println("Board hasil GA");
                            for (int[] rowValues : resultBoard.getBoard()) {
                                System.out.println(Arrays.toString(rowValues));
                            }
//                            check apakah masih ada conflict
                            Repair repair = new Repair(
                                    resultBoard,
                                    result,
                                    preprocessing.getFixedLollipops());

                            boolean hasConflict = repair.checkConflict();
                            System.out.println("Ada konflik: " + hasConflict);
                            System.out.println("Konflik baris/kolom: " + repair.getListKonflik().size());
                            boolean repairSuccess = false;
//                            jika ada konflik maka coba cari posisi pembuatan lollipop baru
                            if (hasConflict) {
                                repairSuccess = repair.repair();
                                System.out.println("Repair berhasil: " + repairSuccess);
                            } else {
//                                jika tidak ada konflik maka tandai tidak perlu
                                repairSuccess = true;
                                System.out.println("Papan sudah valid; repair tidak diperlukan.");
                            }
                            resultBoard = repair.getResultBoard();
//                            catat board terbaik dan costnya
                            if (repairSuccess && result.cost < bestRepairedCost) {
                                Board repairResult = repair.getResultBoard();
                                bestBoard=repairResult.copyBoard(repairResult);
                                bestRepairedCost=result.cost;
                            }


                            for (int[] rowValues : resultBoard.getBoard()) {
                                System.out.println(Arrays.toString(rowValues));
                            }

                            long executionTimeMs = (System.nanoTime() - startTime) / 1_000_000;
                            totalExecutionTime += executionTimeMs;
                            long evaluationsUsed = (long) GA.generasiAkhir * maxPopulationSize;
                            double runBestCost = result.cost;
                            totalCost += runBestCost;
                            bestCost = Math.min(bestCost, runBestCost);
                            worstCost = Math.max(worstCost, runBestCost);
//                            print hasil GA seluruh seed
                            System.out.printf(
                                    "%s,%d,%s,%s,%s,%.5f,%d,%d,%s%n",
                                    modelId,
                                    seed[ct],
                                    tipeKromosom,
                                    parentSelect,
                                    crossover,
                                    runBestCost,
                                    evaluationsUsed,
                                    executionTimeMs,
                                    GA.stoppingCond
                            );
                        }
//                      posisi lollipop terbaik
                        System.out.println("\n========== BEST RESULT ==========");

                        if (bestBoard != null) {

                            System.out.println("GA Cost: " + bestRepairedCost);

                            for (int[] rowValues : bestBoard.getBoard()) {
                                System.out.println(Arrays.toString(rowValues));
                            }
                        } else {
                            System.out.println(
                                    "Tidak ditemukan individu yang menghasilkan board valid."
                            );
                        }
                        System.out.println("Model: " + tipeKromosom + " " + parentSelect + " " + crossover
                                + " " + mutation);
                        System.out.printf("Average cost : %.5f%n", totalCost / seed.length);
                        System.out.printf("Best Cost    : %.5f%n", bestCost);
                        System.out.printf("Worst Cost   : %.5f%n", worstCost);
                        System.out.printf("Average execution time: %.2f ms%n", (double) totalExecutionTime / seed.length);
                    }
                }
            }
        }

    }
}