import java.util.ArrayList;
import java.util.List;
import java.util.Random;

//class untuk chromosome encoding BitString [0,1]
// List<List<Candidate>> candidateList berisi pasangan kandidat posisi dan component pada input yang merupakan lollipop belum lengkap
// contoh jika input -..0. maka component yang belum lengkap ada di 0,0 dan kandidatnya ada di 0,1 yaitu circle serta 0,3 dengan kandidat 0,2 dan 0,4 berupa line horizontal
// maka candidateList berisi
// [
//  [0,1]
//  [(0,2), (0,4)]
// ]
// maka chromosome ini akan memiliki panjang sebanyak jumlah kandidat dari tiap input lollipop yang belum lengkap
// contoh diatas ada 3 kandidat maka panjang chromosome 3 kandidat dengan 0 berarti tidak dipilih, 1 dipilih
// tiap lollipop yang belum lengkap hanya punya 1 bit string bernilai 1 untuk memilih kandidat
// jika chromosomenya [1,0,1] maka candidate yang dipilih cell 0,1 dan 0,4 jika [1,0] maka yang dipilih 0,1 dan 0,2
//karena ini berdasarkan candidate maka dibawah menggunakan offset
public class IndividualBit extends Individual {
    private List<List<Candidate>> candidateList;

    // Constructor 1 : untuk chromosome random untuk populasi awal
    public IndividualBit(Random myRand, List<List<Candidate>> candidateList) {
        this.candidateList = candidateList;
        this.myRand = myRand;
        int lenChromosome = 0;
        // hitung total panjang chromosome berdasarkan jumlah kandidat tiap lollipop
        // yang belum lengkap
        for (List<Candidate> candidates : candidateList) {
            lenChromosome += candidates.size();
        }
        this.chromosome = new int[lenChromosome];
        int offset = 0;
        for (List<Candidate> candidates : candidateList) {
            int selected = myRand.nextInt(candidates.size());

            chromosome[offset + selected] = 1;

            offset += candidates.size();
        }
    }

    // Constructor 2 : buat chromosome yang sudah ada, untuk copy dan crossover
    public IndividualBit(Random myRand, int[] chromosome, List<List<Candidate>> candidateList) {
        this.myRand = myRand;
        this.chromosome = chromosome.clone();
        this.candidateList = candidateList;
    }

    @Override
    // getChosen bertujuan untuk mengubah
    public List<Candidate> getChosen() {
        List<Candidate> chosen = new ArrayList<>();
        int index = 0;

        for (int i = 0; i < candidateList.size(); i++) {
            for (int j = 0; j < candidateList.get(i).size(); j++) {
                if (chromosome[index] == 1) {
                    chosen.add(candidateList.get(i).get(j));
                }
                index++;
            }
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

    @Override
    public Individual copy() {
        return null;
    }
}
