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
    private List<List<Lollipop>> candidateList;

    public IndividualInt(Random myRand, List<List<Lollipop>> candidateList) {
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
            List<List<Lollipop>> candidatesList) {

        this.myRand = myRand;
        this.chromosome = chromosome.clone();
        this.candidateList = candidatesList;

        this.fitness = 0;
        this.parentProbability = 0;
    }

    //Single Crossover method
    @Override
    public Individual doCrossover(Individual other) {
        // TODO Auto-generated method stub
        int[] newChromosome = new int[chromosome.length];
        IndividualInt child = new IndividualInt(myRand, newChromosome, candidateList);

        int ctLoli = chromosome.length; // Jumlah Lolipop yang belum lengkap

        /*
        Jika panjang chromosome lebih dari 3 maka titik potong akan diambil secara acak dari rentang
        2 hingga index tengah chromosome, sedangkan jika tidak lebih besar dari 3 maka akan diambil secara acak dari
        rentang 0 hingga panjang chromosome - 1
         */
        int pos = (ctLoli > 3) ? 2 + myRand.nextInt(ctLoli / 2) : myRand.nextInt(ctLoli - 1);

        for (int i = 0; i <= pos; i++) { //Menyalin alel parent pertama dari indeks 0 sampai indeks pos
            child.chromosome[i] = this.chromosome[i];
        }

        for (int i = pos + 1; i < chromosome.length; i++) { // Menyalin alel parent kedua mulai dari indeks pos + 1 hingga indeks terakhir
            child.chromosome[i] = other.chromosome[i];
        }

        return child;
    }
    //Two Point Crossover
    @Override
    public Individual doTwoPointCrossover(Individual other) {
        // TODO Auto-generated method stub
        int[] newChromosome = chromosome.clone(); //Salin chromosome milik parent pertama
        IndividualInt child = new IndividualInt(myRand, newChromosome, candidateList);

        //Jika panjang chromosome hanya 1 maka pilih chromosome dari parent pertama untuk diturunkan ke childnya
        if (chromosome.length == 1) {
            return child;
        }

        //Jika panjang chromosome hanya 2 maka ambil masing masing 1 alel dari kedua parent
        if (chromosome.length == 2) {
            child.chromosome[0] = this.chromosome[0];
            child.chromosome[1] = other.chromosome[1];
            return child;
        }

        /*
        Pemilihan titik potong memastikan kedua parent pasti menurunkan minimal 1 alel ke anaknya
        */

        int pos1 = myRand.nextInt(chromosome.length - 1) + 1; //Cari titik potong pertama dengan random dari rentang 1 hingga panjang chromosome - 1
        int pos2;

        do {
            pos2 = myRand.nextInt(chromosome.length - 1) + 1; //cari titik potong kedua dengan random dari rentang 1 hingga panjang chromosome - 1
        } while (pos1 == pos2); //lakukan loop hingga menemukan titik potong yang berbeda

        int start = Math.min(pos1, pos2); //Menentukan titik paling kecil sebagai titik awal untuk titik potong
        int end = Math.max(pos1, pos2); //Menentukan titik paling besar sebagai titik akhir untuk titik potong

        for (int i = start; i < end; i++) { //Salin alel dari parent ke 2 dari titik awal hingga titik akhir
            child.chromosome[i] = other.chromosome[i];
        }

        return child;
    }
    
    /*
    Method Mutasi dimana mutasi akan dilakukan dengan cara 
    memilih satu gen pada chromosome secara acak kemudian mengganti
    nilai alel(mengganti kandidat) dengan kandidat lain yang tersedia
    */
    @Override
    public void doMutation() {

        int idx;
        int candidateCount;

        do {
            idx = myRand.nextInt(chromosome.length); //Pilih gen yang akan terjadi mutasi secara acak
            candidateCount = candidateList.get(idx).size(); //Jumlah kandidat yang tersedia untuk lollipop 
        } while (candidateCount == 1); //Loop akan dilakukan hingga menemukan lollipop yang memiliki lebih dari 1 kandidat yang dapat dipilih

        
        int candidateSelected;

        do {
            candidateSelected = myRand.nextInt(candidateCount); //Pilih kandidat lain secara acak
        } while (candidateSelected == chromosome[idx]); //Loop sampai menemukan kandidat baru yang akan dipilih 

        chromosome[idx] = candidateSelected; //Pilih kandidat lain secara acak   
    }
    @Override
    public void doMutationByConflict() {
        // TODO Auto-generated method stub
        int offset = 0;


    }
    @Override
    public Individual copy() {

        return new IndividualInt(
                this.myRand,
                this.chromosome,
                this.candidateList);
    }

    @Override
    public List<Lollipop> getChosen() {
        List<Lollipop> chosen = new ArrayList<>();
        for (int i = 0; i < chromosome.length; i++) {
            chosen.add(candidateList.get(i).get(chromosome[i]));
        }
        return chosen;
    }
}
