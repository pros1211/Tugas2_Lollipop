import java.util.ArrayList;
import java.util.List;

public class Repair {
    //    board hasil GA
    private Board resultBoard;
    //    individu terbaik dari 1 generasi (fitness terbesar)
    Individual resultIndividual;
    //    lollipop yang sudah lengkap dari input
    private List<Lollipop> allLollipops;
    List<Conflict> listKonflik = new ArrayList<>();

    public static class Conflict {
        private final int row1;
        private final int col1;
        private final int row2;
        private final int col2;

        public Conflict(int row1, int col1, int row2, int col2) {
            this.row1 = row1;
            this.col1 = col1;
            this.row2 = row2;
            this.col2 = col2;
        }

        public int getRow1() {
            return row1;
        }

        public int getCol1() {
            return col1;
        }

        public int getRow2() {
            return row2;
        }

        public int getCol2() {
            return col2;
        }
    }

    public List<Conflict> getListKonflik() {
        return new ArrayList<>(listKonflik);
    }

    public Repair(Board resultBoard, Individual resultIndividual, List<Lollipop> fixedLollipops) {
        this.resultBoard = resultBoard;
        this.resultIndividual = resultIndividual;
        this.allLollipops = new ArrayList<>(fixedLollipops);
        this.allLollipops.addAll(resultIndividual.getChosen());
    }

    private boolean insideBoard(Board board, int row, int col) {
        if (row >= 0 && col >= 0 && row < board.getRowLength() && col < board.getColLength()) {
            return true;
        }
        return false;
    }

    // periksa apakah kanan kiri atas bawah dari kandidat lollipop konflik
    // berdekatan dengan lollipop lain
    // untuk rules ini : Lollipops cannot touch each other: no two parts of
    // different lollipops may share an edge.
    private boolean checkAdjacent(int circleRow, int circleCol, int lineRow, int lineCol) {
        int directions[][] = {
                {-1, 0}, // atas
                {1, 0}, // bawah
                {0, -1}, // kiri
                {0, 1} // kanan
        };
        for (int[] direction : directions) {
            int rCircle = circleRow + direction[0];
            int cCircle = circleCol + direction[1];
            int rLine = lineRow + direction[0];
            int cLine = lineCol + direction[1];
            // periksa apakah circle konflik dengan lollipop lain (share an edge)
            if (insideBoard(this.resultBoard, rCircle, cCircle)) {
                if (!(rCircle == lineRow && cCircle == lineCol)) {
                    if (this.resultBoard.getCell(rCircle, cCircle) != 0) {
                        // jika konflik maka return true (konflik)
                        return true;
                    }
                }
            }
            // periksa apakah line konflik dengan lollipop lain (share an edge)
            if (insideBoard(this.resultBoard, rLine, cLine)) {
                if (!(rLine == circleRow && cLine == circleCol)) {
                    if (this.resultBoard.getCell(rLine, cLine) != 0) {
                        // jika konflik maka return true (konflik)
                        return true;
                    }
                }
            }
        }
        // tidak ada komponen lollipop lain yang berbagi sisi
        return false;
    }

    // periksa kolom dan baris yang konflik karena ada component yang sama
    // menangani rules: Parts of the same type (circle, horizontal line, vertical
    // line) must be separated by a different part along a row or column.
    private boolean checkVisibility(int rowCandidate, int colCandidate, int type, int fixRow, int fixCol) {
        int directions[][] = {
//                {-1, 0}, // atas
                {1, 0}, // bawah
//                {0, -1}, // kiri
                {0, 1} // kanan
        };
        // loop tiap arah
        boolean conflictFound = false;
        for (int[] direction : directions) {
            // tambah row dan col dengan tiap arah
            int r = rowCandidate + direction[0];
            int c = colCandidate + direction[1];
            // selama koordinat masih didalam papan
            while (insideBoard(this.resultBoard, r, c)) {
                // jika koordinat sama dengan koordinat component pasangannya maka skip
                if (r == fixRow && c == fixCol) {
                    break;
                }
                int neighborType = this.resultBoard.getCell(r, c);
                // jika kotak kosong maka lanjut dan pindah ke arah yang sama
                if (neighborType == 0) {
                    r += direction[0];
                    c += direction[1];
                    continue;
                }
                if (neighborType == type) {
                    listKonflik.add(new Conflict(rowCandidate, colCandidate, r, c));
                    conflictFound = true;
                }
                // jika berbeda jenis maka tidak konflik baris/kolom skip ke arah lain
                break;
            }
        }
        // tidak konflik baris dan kolom
        return conflictFound;
    }

    // method check konflik untuk adjacent dan visibility
    public boolean checkConflict() {
        listKonflik.clear();
        for (Lollipop lollipop : allLollipops) {
            // Visibility untuk circle
            if (checkVisibility(
                    lollipop.getCircleRow(),
                    lollipop.getCircleCol(),
                    1,
                    lollipop.getLineRow(),
                    lollipop.getLineCol())) {
            }

            // Visibility untuk line
            if (checkVisibility(
                    lollipop.getLineRow(),
                    lollipop.getLineCol(),
                    lollipop.getType(),
                    lollipop.getCircleRow(),
                    lollipop.getCircleCol())) {
            }
        }
        return !listKonflik.isEmpty();
    }

    //    method repair jika masih ada konflik pada papan hasil GA
    public boolean repair() {
        while (true) {
            checkConflict();
//            jika tidak ada konflik
            if (listKonflik.isEmpty()) {
                return true;
            }

            boolean repaired = false;

            // mulai dari konflik pertama
            List<Conflict> conflicts = new ArrayList<>(listKonflik);
            // cari sel kosong di antara 2 lollipop yang konflik
            for (Conflict conflict : conflicts) {

                int rowStart = conflict.getRow1();
                int colStart = conflict.getCol1();
                int rowEnd = conflict.getRow2();
                int colEnd = conflict.getCol2();

                int rowStep = Integer.compare(rowEnd, rowStart);
                int colStep = Integer.compare(colEnd, colStart);

                if (rowStart != rowEnd && colStart != colEnd) {
                    continue;
                }

                int row = rowStart + rowStep;
                int col = colStart + colStep;

                while (row != rowEnd || col != colEnd) {
                    if (resultBoard.getCell(row, col) == 0) {
//                    coba taruh lollipop di cell kosong
                        List<Lollipop> candidates = makeCandidatesAt(row, col);

                        for (Lollipop candidate : candidates) {
                            if (resultBoard.getCell(candidate.getCircleRow(), candidate.getCircleCol()) != 0 || resultBoard.getCell(candidate.getLineRow(), candidate.getLineCol()) != 0) {
                                continue;
                            }
                            place(candidate);
//                        periksa konflik kandidat lollipop baru
                            boolean adjacentConflict = checkAdjacent(candidate.getCircleRow(), candidate.getCircleCol(), candidate.getLineRow(), candidate.getLineCol());

                            remove(candidate);
                            if (adjacentConflict) {
                                continue;
                            }

                            int before = listKonflik.size();
                            place(candidate);

                            allLollipops.add(candidate);
                            checkConflict();
                            int after = listKonflik.size();
//                        jika jumlah konflik berkurang maka berhenti
                            if (after < before) {
                                repaired = true;
                                break;
                            }

                            allLollipops.remove(allLollipops.size() - 1);
                            remove(candidate);
                            checkConflict();
                        }
                    }

                    row += rowStep;
                    col += colStep;
                }
            }

            if (!repaired) {
                return false;
            }

        }
    }

    private List<Lollipop> makeCandidatesAt(int row, int col) {
        List<Lollipop> candidates = new ArrayList<>();

        // Sel konflik dipakai sebagai circle; cari line tetangga kosong.
        int[][] lineDirections = {
                {0, -1, 2}, {0, 1, 2},
                {-1, 0, 3}, {1, 0, 3}
        };

        for (int[] d : lineDirections) {
            int lineRow = row + d[0];
            int lineCol = col + d[1];

            if (insideBoard(resultBoard, lineRow, lineCol) && resultBoard.getCell(lineRow, lineCol) == 0) {
                candidates.add(new Lollipop(row, col, lineRow, lineCol, d[2]));
            }
        }

        // Sel konflik dipakai sebagai line; cari circle tetangga kosong.
        int[][] circleDirections = {
                {0, -1, 2}, {0, 1, 2},
                {-1, 0, 3}, {1, 0, 3}
        };

        for (int[] d : circleDirections) {
            int circleRow = row + d[0];
            int circleCol = col + d[1];

            if (insideBoard(resultBoard, circleRow, circleCol) && resultBoard.getCell(circleRow, circleCol) == 0) {
                candidates.add(new Lollipop(
                        circleRow, circleCol, row, col, d[2]));
            }
        }

        return candidates;
    }

    private void place(Lollipop lollipop) {
        resultBoard.setCell(lollipop.getCircleRow(), lollipop.getCircleCol(), 1);
        resultBoard.setCell(
                lollipop.getLineRow(), lollipop.getLineCol(), lollipop.getType());
    }

    private void remove(Lollipop lollipop) {
        resultBoard.setCell(lollipop.getCircleRow(), lollipop.getCircleCol(), 0);
        resultBoard.setCell(lollipop.getLineRow(), lollipop.getLineCol(), 0);
    }

    public Board getResultBoard() {
        return resultBoard;
    }
}
