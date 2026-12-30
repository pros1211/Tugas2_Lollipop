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

        //Jika panjang chromosome dibawah 2 maka tidak bisa dipotong sehingga coppy saja chromosome parent ke 1
        if (ctLoli < 2) {
            return this.copy();
        }

        /*
        Jika panjang chromosome lebih dari 4 maka titik potong akan diambil secara acak dari rentang
        2 hingga index tengah chromosome, sedangkan jika panjang chromosoome adalah 2 - 4 maka akan diambil secara acak dari
        rentang 0 hingga panjang chromosome - 1
         */
        int pos = (ctLoli > 4) ? 2 + myRand.nextInt(ctLoli / 2) : myRand.nextInt(ctLoli - 1);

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
        // TODO Auto-generated method stub
        boolean bisaMutasi = false; // Untuk memastikan apakah mutasi dapat terjadi pada chromosome

        //Untuk mengecek setiap lollipop memiliki berapa banyak kandidat 
        for (List<Lollipop> candidates : candidateList) {
            if (candidates.size() > 1) {
                bisaMutasi = true;
                break;
            }
        }

        if(!bisaMutasi) return ; //Jika semua lollipop hanya memiliki 1 kandidat tidak bisa terjadi mutasi 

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
        boolean bisaMutasi = false; // Untuk memastikan apakah mutasi dapat terjadi pada chromosome

        //Untuk mengecek setiap lollipop memiliki berapa banyak kandidat 
        for (List<Lollipop> candidates : candidateList) {
            if (candidates.size() > 1) {
                bisaMutasi = true;
                break;
            }
        }

        if (!bisaMutasi) return; //Jika semua lollipop hanya memiliki 1 kandidat tidak bisa terjadi mutasi 

        List<Integer> candidateSelected = new ArrayList<>();
        for (int gene : chromosome) {
            candidateSelected.add(gene);
        }

        List<Integer> listConflict = new ArrayList<>();
        for (int i = 0; i < chromosome.length; i++) {
            if (candidateList.get(i).size() > 1 && conflict(i, candidateList.get(i), candidateSelected)) {
                listConflict.add(i);
            }
        }

        if (listConflict.isEmpty())
            return ;
        
        int target = listConflict.get(myRand.nextInt(listConflict.size())); // Pilih lolipop yang memiliki conflict secara acak
        int jumlahKandidat = candidateList.get(target).size(); // Jumlah kandidat milik lollipop yang dipilih 

        int newCandidate;
        do {
            newCandidate = myRand.nextInt(jumlahKandidat);
        } while (newCandidate == chromosome[target]); //Cari kandidat baru

        chromosome[target] = newCandidate; //ubah nilai alel menjadi kandidat baru yang telah dipilih secara acak
    }
    
    public boolean conflict(int idxCandidateSelected, List<Lollipop> listCandidatelollipop1,
            List<Integer> candidateSelected) {
        Lollipop lollipop1 = listCandidatelollipop1.get(candidateSelected.get(idxCandidateSelected));

        int circleX1 = lollipop1.getCircleCol();
        int circleY1 = lollipop1.getCircleRow();
        int lineX1 = lollipop1.getLineCol();
        int lineY1 = lollipop1.getLineRow();

        int idx = 0;

        for (List<Lollipop> candidates : candidateList) {
            if (listCandidatelollipop1 == candidates) {
                idx++;
                continue;
            }

            Lollipop lollipop2 = candidates.get(candidateSelected.get(idx));

            int circleX2 = lollipop2.getCircleCol();
            int circleY2 = lollipop2.getCircleRow();
            int lineX2 = lollipop2.getLineCol();
            int lineY2 = lollipop2.getLineRow();

            if (nempel(circleX1, circleY1, circleX2, circleY2)) {
                return true;
            }else if (nempel(circleX1, circleY1, lineX2, lineY2)) {
                return true;
            }else if (nempel(lineX1, lineY1, lineX2, lineY2)) {
                return true;
            }else if (nempel(lineX1, lineY1, circleX2, circleY2)) {
                return true;
            }

            idx++;
        }

        return false;
    }
    
    //Method untuk mengecek apakah 2 komponen bersebahalan langsung(kiri, kanan, atas, bawah)
    public boolean nempel(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2) <= 1;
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
