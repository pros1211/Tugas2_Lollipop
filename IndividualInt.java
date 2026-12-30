import java.util.ArrayList;
import java.util.List;
import java.util.Random;

//class untuk chromosome encoding integer
// List<List<Candidate>> candidateList berisi pasangan kandidat posisi dan component pada input yang merupakan lollipop belum lengkap
// contoh jika input -..0. maka component yang belum lengkap ada di 0,0 dan kandidatnya ada di 0,1 yaitu circle serta 0,3 dengan kandidat 0,2 dan 0,4 berupa line horizontal
// maka candidateList berisi
// [
//  [0,1]
//  [(0,2), (0,4)]
// ]
//chromosome ini akan memiliki panjang sebanyak input lollipop yang belum lengkap
//dan chromosome ini akan memilih posisi indeks candidate mana yang akan dipilih berdasarkan urutan indeksnya
// jika chromosomenya [1,1] maka candidate yang dipilih cell 0,1 dan 0,4 jika [1,0] maka yang dipilih 0,1 dan 0,2
public class IndividualInt extends Individual {
    private List<List<Candidate>> candidateList;

    public IndividualInt(Random myRand, List<List<Candidate>> candidateList) {
        this.myRand = myRand;
        this.candidateList = candidateList;
        this.chromosome = new int[candidateList.size()];
        this.fitness = 0;
        this.parentProbability = 0;
        for (int i = 0; i < chromosome.length; i++) {
            int candidateCount = candidateList.get(i).size();
            chromosome[i] = myRand.nextInt(candidateCount);
        }

    }

    // Constructor 2 : chromosomenya udah ada, untuk copy dan crossover
    public IndividualInt(
            Random myRand,
            int[] chromosome,
            List<List<Candidate>> candidatesList) {

        this.myRand = myRand;
        this.chromosome = chromosome.clone();
        this.candidateList = candidatesList;

        this.fitness = 0;
        this.parentProbability = 0;
    }

    @Override
    public Individual copy() {

        return new IndividualInt(
                this.myRand,
                this.chromosome,
                this.candidateList);
    }

    @Override
    public List<Candidate> getChosen() {
        List<Candidate> chosen = new ArrayList<>();
        for (int i = 0; i < chromosome.length; i++) {
            chosen.add(candidateList.get(i).get(chromosome[i]));
        }
        return chosen;
    }

    @Override
    public void doMutation() {
    }

    @Override
    public Individual doCrossover(Individual other) {
        return null;
    }
}
