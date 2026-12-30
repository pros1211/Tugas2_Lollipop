import java.util.List;
import java.util.Random;

public abstract class Individual implements Comparable<Individual> {
    public Random myRand;
    public int[] chromosome;
    public double fitness;
    public double parentProbability;
    public List<List<Candidate>> candidateList;
    
    public abstract double setFitness();
    public int cost;

    public abstract void doMutation();

    public abstract void doMutationByConflict();

    public abstract Individual doCrossover(Individual other);

    public abstract Individual doTwoPointCrossover(Individual other);

    public abstract Individual copy();

    @Override
    public int compareTo(Individual other) {
        return Double.compare(other.fitness, this.fitness);
    }

    public abstract List<Lollipop> getChosen();

    public Board toBoard(Board clueBoard) {
        int row = clueBoard.getRowLength();
        int column = clueBoard.getColLength();

        Board result = new Board(row, column);

        // copy board awal
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < column; j++) {
                result.setCell(i, j, clueBoard.getCell(i, j));
            }
        }

        List<Lollipop> chosen = getChosen();

        for (Lollipop lollipop : chosen) {
            result.setCell(lollipop.getCircleRow(), lollipop.getCircleCol(), 1);
            result.setCell(lollipop.getLineRow(), lollipop.getLineCol(), lollipop.getType());
        }
        return result;
    }

    public double setFitness(Board clueBoard) {
        Board board = toBoard(clueBoard);

        int totalCost = 0;
        int row = board.getRowLength();
        int col = board.getColLength();

        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {

                int type = board.getCell(i, j);

                if (type == 0)
                    continue;

                int left = 0;
                int right = 0;
                int up = 0;
                int down = 0;

                int penalty = 0;

                // ambil komponen sekitar
                if (j > 0) {
                    left = board.getCell(i, j - 1);
                }

                if (j < col - 1) {
                    right = board.getCell(i, j + 1);
                }

                if (i > 0) {
                    up = board.getCell(i - 1, j);
                }

                if (i < row - 1) {
                    down = board.getCell(i + 1, j);
                }

                // check kalo dia berpasangan atau tidak,
                // dan kalo lebih dari 1 pasangan
                int pair = 0;

                if (type == 1) {
                    if (left == 2)
                        pair++;
                    if (right == 2)
                        pair++;
                    if (up == 3)
                        pair++;
                    if (down == 3)
                        pair++;
                } else if (type == 2) {
                    if (left == 1)
                        pair++;
                    if (right == 1)
                        pair++;
                } else if (type == 3) {
                    if (up == 1)
                        pair++;
                    if (down == 1)
                        pair++;
                }

                // kalo dia belom ada pair atau memiliki lebih dari 1 pair
                if (pair != 1) {
                    penalty += 15;
                }

                // check conflict touching horizontal
                if (right != 0) {
                    if (!((type == 1 && right == 2) ||
                            (type == 2 && right == 1))) {
                        penalty += 10;
                    }
                }

                // check conflict touching vertikal
                if (down != 0) {
                    if (!((type == 1 && down == 3) ||
                            (type == 3 && down == 1))) {
                        penalty += 10;
                    }
                }

                // check konflik tipe yang sama secara horizontal
                for (int k = j + 1; k < col; k++) {
                    int next = board.getCell(i, k);

                    if (next == 0)
                        continue;

                    if (next == type) {
                        penalty += 10;
                    }

                    break;
                }

                // check konflik tipe yang sama secara vertikal
                for (int k = i + 1; k < row; k++) {
                    int next = board.getCell(k, j);

                    if (next == 0)
                        continue;

                    if (next == type) {
                        penalty += 10;
                    }

                    break;
                }

                totalCost += penalty;
            }
        }

        this.cost = totalCost;
        this.fitness = 1.0 / (1 + totalCost);

        return this.fitness;
    }
}
