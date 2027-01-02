import java.util.List;
import java.util.ArrayList;

//kelas untuk mencari kandidat posisi lollipop yang belum lengkap dari input
// kandidat posisi sudah berbentuk koordinat circle dan line di kelas Candidate
public class Preprocessing {
    // array untuk menyimpan posisi lollipop lengkap dari input yang sudah ditemukan
    private boolean fixLollipop[][];
    // array untuk menyimpan lolipop belum lengkap dari input yang memiliki kandidat
    // untuk nanti
    private List<Component> fixComponent = new ArrayList<>();
    // array untuk menyimpan lolipop yang sudah lengkap
    private List<Lollipop> fixedLollipops = new ArrayList<>();
    private int[][] penanda;
    // method untuk periksa lollipop yang sudah lengkap dari input berdasarkan
    // circle
    private void checkFixLollipop(Board board) {
        // reset array lollipop yang sudah lengkap
        fixedLollipops.clear();
        fixLollipop = new boolean[board.getRowLength()][board.getColLength()];
        // setiap arah line pasangan circle
        int[][] lineLollipop = {
                {0, -1, 2}, // horizontal kiri contoh : -O
                {0, 1, 2}, // horizontal kanan contoh O-
                {-1, 0, 3}, // vertikal atas
                {1, 0, 3} // vertikal bawah
        };
        // loop setiap cell pada board
        for (int i = 0; i < board.getRowLength(); i++) {
            for (int j = 0; j < board.getColLength(); j++) {
                // jika cell berisi line atau sudah ditemukan maka skip
                if (board.getCell(i, j) != 1 || fixLollipop[i][j])
                    continue;
                // jika tidak maka circle lalu cari di mana pasangan linenya
                for (int[] line : lineLollipop) {
                    int rowLine = i + line[0];
                    int colLine = j + line[1];
                    // jika koordinat tidak di dalam papan maka tidak usah di periksa
                    if (!insideBoard(board, rowLine, colLine))
                        continue;
                    // tipe line (horizontal/vertikal)
                    int typeLine = line[2];
                    // jika cell pada input berjenis line yang sama dengan jenis pada koordinat yang
                    // diperiksa dan belum ditemukan
                    if (board.getCell(rowLine, colLine) == typeLine && !fixLollipop[rowLine][colLine]) {
                        // buat lollipop baru dan tambahkan ke array
                        Lollipop lollipop = new Lollipop(i, j, rowLine, colLine, typeLine);
                        fixedLollipops.add(lollipop);
                        // tandai lollipop tersebut sudah ditemukan
                        fixLollipop[i][j] = true;
                        fixLollipop[rowLine][colLine] = true;
                        break;
                    }
                }
            }
        }
    }

    // getter lollipop yang sudah lengkap
    public List<Lollipop> getFixedLollipops() {
        return fixedLollipops;
    }

    public List<Component> getFixComponent() {
        return fixComponent;
    }

    // method untuk periksa apakah row dan col sekarang masih didalam batas papan
    // atau tidak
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
    private boolean checkAdjacent(Board board, int circleRow, int circleCol, int lineRow, int lineCol) {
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
            if (insideBoard(board, rCircle, cCircle)) {
                if (!(rCircle == lineRow && cCircle == lineCol)) {
                    if (board.getCell(rCircle, cCircle) != 0) {
                        // jika konflik maka return true (konflik)
                        return true;
                    }
                }
            }
            // periksa apakah line konflik dengan lollipop lain (share an edge)
            if (insideBoard(board, rLine, cLine)) {
                if (!(rLine == circleRow && cLine == circleCol)) {
                    if (board.getCell(rLine, cLine) != 0) {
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
    private boolean checkVisibility(Board board, int rowCandidate, int colCandidate, int type, int fixRow, int fixCol) {
        int directions[][] = {
                {-1, 0}, // atas
                {1, 0}, // bawah
                {0, -1}, // kiri
                {0, 1} // kanan
        };
        // loop tiap arah
        for (int[] direction : directions) {
            // tambah row dan col dengan tiap arah
            int r = rowCandidate + direction[0];
            int c = colCandidate + direction[1];
            // selama koordinat masih didalam papan
            while (insideBoard(board, r, c)) {
                // jika koordinat sama dengan koordinat component pasangannya maka skip
                if (r == fixRow && c == fixCol) {
                    break;
                }
                int neighborType = board.getCell(r, c);
                // jika kotak kosong maka lanjut dan pindah ke arah yang sama
                if (neighborType == 0) {
                    r += direction[0];
                    c += direction[1];
                    continue;
                }
                if (neighborType == type) {
                    return true;
                }
                // jika berbeda jenis maka tidak konflik baris/kolom skip ke arah lain
                break;
            }
        }
        // tidak konflik baris dan kolom
        return false;
    }

    // method check konflik untuk adjacent dan visibility
    private boolean checkConflict(Board board, int circleRow, int circleCol, int lineRow, int lineCol) {
        // check adjacent lollipop
        if (checkAdjacent(board, circleRow, circleCol, lineRow, lineCol))
            return true;
        return false;
    }

    public void mapIdCandidate(Board board) {
        penanda = new int[board.getRowLength()][board.getColLength()];
        //        tandai sel yang tidak mungkin diisi component apapun
        for (int i = 0; i < board.getRowLength(); i++) {
            for (int j = 0; j < board.getColLength(); j++) {
                int type = board.getCell(i, j);
                if (board.getCell(i, j) == 1 || board.getCell(i, j) == 2 || board.getCell(i, j) == 3) {
                    penanda[i][j] = -1;
                    if (type == 2) {
                        if (insideBoard(board, i - 1, j)) penanda[i - 1][j] = -1;
                        if (insideBoard(board, i + 1, j)) penanda[i + 1][j] = -1;
                    } else if (type == 3) {
                        if (insideBoard(board, i, j - 1)) penanda[i][j - 1] = -1;
                        if (insideBoard(board, i, j + 1)) penanda[i][j + 1] = -1;
                    }
                }
            }
        }
    }

    //method generate candidate posisi lollipop yang belum lengkap
    public List<List<Lollipop>> generateCandidates(Board board) {
        if (fixLollipop == null) {
            checkFixLollipop(board);
        }
        fixComponent.clear();
        mapIdCandidate(board);
        List<List<Lollipop>> result = new ArrayList<>();
        for (int i = 0; i < board.getRowLength(); i++) {
            for (int j = 0; j < board.getColLength(); j++) {
                // cek jenis component (line/circle/kosong)
                int type = board.getCell(i, j);
                // jika jenis kosong atau sudah fix dari input maka skip
                if (type == 0 || fixLollipop[i][j]) continue;

                // simpan setiap component (line/circle) yang sudah ada dari input tetapi belum
                // lengkap ke array fix component
                // tujuannya untuk bisa memasangkan mana component yang dilengkapi dengan setiap
                // kandidatnya
                fixComponent.add(new Component(i, j, type));
                List<Lollipop> candidates = new ArrayList<>();
                //                mencari kandidat posisi line untuk circle
                if (type == 1) {
                    int[][] lineCandidate = {
                            {0, -1, 2}, // horizontal kiri
                            {0, 1, 2}, // horizontal kanan
                            {-1, 0, 3}, // vertical atas
                            {1, 0, 3} // vertical bawah
                    };
                    for (int[] line : lineCandidate) {
                        int lineRow = i + line[0];
                        int lineCol = j + line[1];
                        int lineType = line[2];
                        // jika koordinat baru tidak di dalam papan skip
                        if (!insideBoard(board, lineRow, lineCol))
                            continue;
                        // jika koordinat baru sudah ada diisi lollipop lain maka skip
                        if (board.getCell(lineRow, lineCol) != 0 || penanda[lineRow][lineCol] == -1)
                            continue;
                        // check konflik koordinat kandidat lollipop
                        if (!checkConflict(board, i, j, lineRow, lineCol)) {
                            //                            catat kandidat di arraylist kandidat
                            candidates.add(new Lollipop(i, j, lineRow, lineCol, lineType));
                        }
                    }
                }
                // mencari kandidat posisi circle untuk horizontal line
                else if (type == 2) {
                    // jika horizontal line maka hanya ada 2 kandidat kiri atau kanan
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

                        if (board.getCell(circleRow, circleCol) != 0 || penanda[circleRow][circleCol] == -1) {
                            continue;
                        }

                        if (!checkConflict(board, circleRow, circleCol, i, j)) {
                            candidates.add(new Lollipop(circleRow, circleCol, i, j, 2));
                        }
                    }

                }
                // mencari kandidat posisi circle untuk vertikal line
                else if (type == 3) {
                    // jika vertikal line maka hanya ada 2 kandidat atas atau bawah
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

                        if (board.getCell(circleRow, circleCol) != 0 || penanda[circleRow][circleCol] == -1) {
                            continue;
                        }

                        if (!checkConflict(board, circleRow, circleCol, i, j)) {
                            candidates.add(new Lollipop(circleRow, circleCol, i, j, 3));
                        }
                    }
                }
                // simpan semua candidates ke result
                result.add(candidates);
            }
        }
        return result;
    }

    public int[][] getPenanda() {
        return penanda;
    }
}