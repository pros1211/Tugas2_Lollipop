import java.util.List;
import java.util.ArrayList;

public class Preprocessing {
    private boolean fixLollipop[][];

    private List<Lollipop> fixedLollipops = new ArrayList<>();

    private void checkFixLollipop(Board board) {
        fixedLollipops.clear();
        fixLollipop = new boolean[board.getRowLength()][board.getColLength()];
        int[][] lineLollipop = {
                {0, -1, 2},
                {0, 1, 2},
                {-1, 0, 3},
                {1, 0, 3}
        };
        for (int i = 0; i < board.getRowLength(); i++) {
            for (int j = 0; j < board.getColLength(); j++) {
                if (board.getCell(i, j) != 1 || fixLollipop[i][j]) continue;
                for (int[] line : lineLollipop) {
                    int rowLine = i + line[0];
                    int colLine = j + line[1];
                    if (!insideBoard(board, rowLine, colLine)) continue;
                    int typeLine = line[2];
                    if (board.getCell(rowLine, colLine) == typeLine && !fixLollipop[rowLine][colLine]) {
                        Lollipop lollipop = new Lollipop(i, j, rowLine, colLine, typeLine);
                        fixedLollipops.add(lollipop);
                        fixLollipop[i][j] = true;
                        fixLollipop[rowLine][colLine] = true;
                        break;
                    }
                }
            }
        }
    }

    public List<Lollipop> getFixedLollipops() {
        return fixedLollipops;
    }

    private boolean insideBoard(Board board, int row, int col) {
        if (row >= 0 && col >= 0 && row < board.getRowLength() && col < board.getColLength()) {
            return true;
        }
        return false;
    }

    private boolean checkAdjacent(Board board, int circleRow, int circleCol, int lineRow, int lineCol) {
        int directions[][] = {
                {-1, 0},
                {1, 0},
                {0, -1},
                {0, 1}
        };
        for (int[] direction : directions) {
            int rCircle = circleRow + direction[0];
            int cCircle = circleCol + direction[1];
            int rLine = lineRow + direction[0];
            int cLine = lineCol + direction[1];
            if (insideBoard(board, rCircle, cCircle)) {
                if (!(rCircle == lineRow && cCircle == lineCol)) {
                    if (board.getCell(rCircle, cCircle) != 0) {
                        return true;
                    }
                }
            }
            if (insideBoard(board, rLine, cLine)) {
                if (!(rLine == circleRow && cLine == circleCol)) {
                    if (board.getCell(rLine, cLine) != 0) {
                        return true;
                    }
                }
            }
        }
//        tidak ada komponen lollipop lain yang berbagi sisi
        return false;
    }

    private boolean checkVisibility(Board board, int rowCandidate, int colCandidate, int type, int fixRow, int fixCol) {
        int directions[][] = {
                {-1, 0},
                {1, 0},
                {0, -1},
                {0, 1}
        };
        for (int[] direction : directions) {
            int r = rowCandidate + direction[0];
            int c = colCandidate + direction[1];
            while (insideBoard(board, r, c)) {
                if (r == fixRow && c == fixCol) {
                    break;
                }
                int neighborType = board.getCell(r, c);
//                jika kotak kosong maka lanjut dan pindah ke arah yang sama
                if (neighborType == 0) {
                    r += direction[0];
                    c += direction[1];
                    continue;
                }
                if (neighborType == type) {
                    return true;
                }
//                jika berbeda jenis maka tidak konflik baris/kolom skip ke arah lain
                break;
            }
        }
//        tidak konflik baris dan kolom
        return false;
    }

    private boolean checkConflict(Board board, int circleRow, int circleCol, int lineRow, int lineCol, int lineType) {
        if (checkAdjacent(board, circleRow, circleCol, lineRow, lineCol)) return true;
        if (checkVisibility(board, circleRow, circleCol, 1, lineRow, lineCol)) {
            return true;
        }

        if (checkVisibility(board, lineRow, lineCol, lineType, circleRow, circleCol)) {
            return true;
        }
        return false;
    }

    public List<Candidate> generateCandidates(Board board) {
        if (fixLollipop == null) {
            checkFixLollipop(board);
        }
        List<Candidate> result = new ArrayList<>();

        for (int i = 0; i < board.getRowLength(); i++) {
            for (int j = 0; j < board.getColLength(); j++) {
//                cek jenis component (line/circle/kosong)
                int type = board.getCell(i, j);
//                jika jenis kosong atau sudah fix dari input maka skip
                if (type == 0 || fixLollipop[i][j]) continue;
//                mencari kandidat posisi line untuk circle
                if (type == 1) {
                    int[][] lineCandidate = {
                            {0, -1, 2},
                            {0, 1, 2},
                            {-1, 0, 3},
                            {1, 0, 3}
                    };
                    for (int[] line : lineCandidate) {
                        int lineRow = i + line[0];
                        int lineCol = j + line[1];
                        int lineType = line[2];
                        if (!insideBoard(board, lineRow, lineCol)) continue;
                        if (board.getCell(lineRow, lineCol) != 0) continue;
                        if (!checkConflict(board, i, j, lineRow, lineCol, lineType)) {
                            Component circle = new Component(i, j, 1);
                            Component lines = new Component(lineRow, lineCol, lineType);
                            result.add(new Candidate(circle, lines));
                        }
                    }
                } else if (type == 2) {
//                    jika horizontal line maka hanya ada 2 kandidat kiri atau kanan
                    int[][] circleCandidate = {
                            {0, -1},
                            {0, 1}
                    };
                    for (int[] candidate : circleCandidate) {

                        int circleRow = i + candidate[0];
                        int circleCol = j + candidate[1];

                        if (!insideBoard(board, circleRow, circleCol)) {
                            continue;
                        }

                        if (board.getCell(circleRow, circleCol) != 0) {
                            continue;
                        }

                        if (!checkConflict(board, circleRow, circleCol, i, j, 2)) {
                            Component circle = new Component(circleRow, circleCol, 1);
                            Component line = new Component(i, j, 2);
                            result.add(new Candidate(circle, line));
                        }
                    }

                } else if (type == 3) {
//                    jika vertikal line maka hanya ada 2 kandidat atas atau bawah
                    int[][] circleCandidate = {
                            {-1, 0},
                            {1, 0}
                    };
                    for (int[] candidate : circleCandidate) {

                        int circleRow = i + candidate[0];
                        int circleCol = j + candidate[1];

                        if (!insideBoard(board, circleRow, circleCol)) {
                            continue;
                        }

                        if (board.getCell(circleRow, circleCol) != 0) {
                            continue;
                        }

                        if (!checkConflict(board, circleRow, circleCol, i, j, 3)) {
                            Component circle = new Component(circleRow, circleCol, 1);
                            Component line = new Component(i, j, 3);
                            result.add(new Candidate(circle, line));
                        }
                    }
                }
            }
        }
        return result;
    }
}