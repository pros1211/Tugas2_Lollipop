import java.util.ArrayList;
import java.util.List;
import java.util.Random;

//class untuk chromosome encoding BitString [0,1]
// List<List<Lollipop>> candidateList berisi pasangan kandidat posisi dan component pada input yang merupakan lollipop belum lengkap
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
    private List<List<Lollipop>> candidateList;

    // Constructor 1 : untuk chromosome random untuk populasi awal
    public IndividualBit(Random myRand, List<List<Lollipop>> candidateList) {
        this.candidateList = candidateList;
        this.myRand = myRand;
        int lenChromosome = 0;
        // hitung total panjang chromosome berdasarkan jumlah kandidat tiap lollipop
        // yang belum lengkap
        for (List<Lollipop> candidates : candidateList) {
            lenChromosome += candidates.size();
        }
        this.chromosome = new int[lenChromosome];
        int offset = 0;
        for (List<Lollipop> candidates : candidateList) {
            int selected = myRand.nextInt(candidates.size());

            chromosome[offset + selected] = 1;

            offset += candidates.size();
        }
    }

    public IndividualBit(Random myRand,
                         int[] chromosome,
            List<List<Lollipop>> candidatesList) { //Membuat individu menggunakan kromosom yang sudah tersedia(Hasil crossover)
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
    //Single Crossover method
    @Override
    public Individual doCrossover(Individual other) {
        // TODO Auto-generated method stub
        int[] newChromosome = new int[chromosome.length];
        IndividualBit child = new IndividualBit(myRand, newChromosome, candidateList);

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

        child.fix(); //Panggil method fix untuk memastikan chromosome milik child valid

        return child;
    }

    //Two Point Crossover
    @Override
    public Individual doTwoPointCrossover(Individual other) {
        // TODO Auto-generated method stub
        int[] newChromosome = chromosome.clone(); //Salin chromosome milik parent pertama
        IndividualBit child = new IndividualBit(myRand, newChromosome, candidateList);

        //Jika panjang chromosome hanya 1 maka pilih chromosome dari parent pertama untuk diturunkan ke childnya
        if (chromosome.length == 1) {
            return child;
        }

        //Jika panjang chromosome hanya 2 maka ambil masing masing 1 alel dari kedua parent
        if (chromosome.length == 2) {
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

        child.fix(); //Panggil method fix untuk memastikan chromosome milik child valid

        return child;
    }
    

    /*
    Method mutasi dimana mutasi akan dilakukan dengan cara,
    untuk setiap lollipop yang memiliki kandidat lebih dari 1, kandidat yang terpilih sekarang akan diganti dengan kandidat lain yang memungkinkan 
    untuk menjadi pasangan lollipop secara acak.
    (Apabila terjadi mutasi, mutasi akan terjadi pada chromosome yang valid dan setelah mutasi terjadi pun chromosome akan tetap valid)
    */
    @Override
    public void doMutation() {
        // TODO Auto-generated method stub
        
        int totalLollipop = candidateList.size();
        int lollipopSelected;
        int candidateCount;

        boolean bisaMutasi = false; // Untuk memastikan apakah mutasi dapat terjadi pada chromosome

        //Untuk mengecek setiap lollipop memiliki berapa banyak kandidat 
        for (List<Lollipop> candidates : candidateList) {
            if (candidates.size() > 1) {
                bisaMutasi = true;
                break;
            }
        }

        if(!bisaMutasi) return ; //Jika semua lollipop hanya memiliki 1 kandidat tidak bisa terjadi mutasi 

        do {
            lollipopSelected = myRand.nextInt(totalLollipop);
            candidateCount = candidateList.get(lollipopSelected).size();
        } while (candidateCount <= 1); //Loop sampai menemukan lollipop yang memiliki kandidat lebih dari 1

        
        int offSet = 0; 

        for (int i = 0; i < lollipopSelected; i++) {
            offSet += candidateList.get(i).size();
        }

        int idxOne = offSet; //variable untuk menyimpan gen dengan alel 1
        int idxZero; //variable untuk menyimpan gen dengan alel 0

        for (int i = offSet; i < offSet + candidateCount; i++) { //Loop dimulai dari idx 
            if (this.chromosome[i] == 1) {//Ambil idx milik kandidat yang terpilih untuk lolipop yang belum memiliki pasangan
                idxOne = i;
                break;
            }
        }

        do {
            idxZero = myRand.nextInt(candidateCount) + offSet; // Ambil salah satu idx pada chromosome secara acak
        } while (chromosome[idxZero] == 1); //Loop akan dilakukan hingga menemukan chromosome dengan idxZero bernilai 0

        this.chromosome[idxOne] = 0; //Ganti gen dengan alel 1 menjadi 0
        this.chromosome[idxZero] = 1; //Ganti gen dengan alel 0 menjadi 1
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

        if (!bisaMutasi)
            return; //Jika semua lollipop hanya memiliki 1 kandidat tidak bisa terjadi mutasi 

        List<Integer> candidateSelected = new ArrayList<>(); //Untuk menyimpan idx kandidat yang dipilih
        List<Integer> idxChromosomeSelected = new ArrayList<>(); //Untuk menyimpan idx idx pada chromosome yang bernilai 1(dipilih)

        int idx = 0; //Untuk mengambil idx idx kandidat yang dipilih pada chromosome

        for (List<Lollipop> candidates : candidateList) {
            int idxCancdidateSelected = 0; //Untuk menyimpan kandidat yang dipilih untuk 1 lollipop
            for (int i = 0; i < candidates.size(); i++) {
                if (chromosome[idx] == 1) {
                    candidateSelected.add(idxCancdidateSelected);
                    idxChromosomeSelected.add(idx);
                }
                idxCancdidateSelected++;
                idx++;
            }
        }

        List<Integer> listConflict = new ArrayList<>();

        for (int i = 0; i < candidateList.size(); i++) {
            List<Lollipop> listCandidatelollipop = candidateList.get(i);

            if (listCandidatelollipop.size() > 1 && conflict(i, listCandidatelollipop, candidateSelected)) {
                listConflict.add(i);
            }
        }

        if (listConflict.isEmpty()) {
            return;
        }

        int target = listConflict.get(myRand.nextInt(listConflict.size())); // Pilih lolipop yang memiliki conflict secara acak
        int jumlahKandidat = candidateList.get(target).size(); //Jumlah kandidat milik lollipop yang dipilih

        int oldCandidate = candidateSelected.get(target); // Ambil candidate keberapa yang dipilih sebelumnya untuk lollipop yang dipilih
        int oldIdx = idxChromosomeSelected.get(target); // Ambil idx pada chromosome untuk kandidat yang dipilih sebelumnya

        int newCandidate;

        do {
            newCandidate = myRand.nextInt(jumlahKandidat);
        } while (newCandidate == oldCandidate); //Mencari candidate baru

        //Ambil nilai idx pada chromosome untuk kandidat baru yang akan dipilih
        int newIdx = oldIdx - oldCandidate + newCandidate;

        chromosome[oldIdx] = 0;
        chromosome[newIdx] = 1;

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
    public List<Lollipop> getChosen() {
        List<Lollipop> chosen = new ArrayList<>();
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
    /*
    untuk memastikan semua lolipop pasti hanya memiliki 1 kandidat yang dipilih
    (chromosome bisa saja membuat ada 1 lolipop yang memiliki lebih dari 1 kandidat dipilih atau
    bahkan tidak memiliki sama sekali kandidat)
    */
    public void fix() {
        int offset = 0;

        for (List<Lollipop> candidates : candidateList) {
            List<Integer> candidateSelected = new ArrayList<>();

            for (int i = offset; i < offset + candidates.size(); i++) {
                if (this.chromosome[i] == 1)
                    candidateSelected.add(i);
            }
            
            int keep; //variable untuk menyimpan candidate yang akan dipilih 

            if (candidateSelected.isEmpty()) { //Jika untuk salah satu lolipop belum memiliki kandidat pasangan
                keep = offset + myRand.nextInt(candidates.size()); // Ambil candidate secara acak milik lolipop yang belum memiliki pasangan 
            }else if (candidateSelected.size() > 1) { //Jika ada 1 lolipop yang memiliki lebih dari 1 kandidat yang dipilih 
                keep = candidateSelected.get(myRand.nextInt(candidateSelected.size())); //Pilih 1 kandidat secara acak yang akan tetap dipilih 
            } else { //Jika lolipop hanya memiliki 1 kandidat
                keep = candidateSelected.get(0); //Tetap simpan kandidat yang telah dipilih    
            }

            for (int i = offset; i < offset + candidates.size(); i++) {
                if (i == keep) { //Pilih kandidat index ini untuk tetap dipilih 
                    this.chromosome[i] = 1;
                } else { //Kandidat yang tidak terpilih untuk disimpan
                    this.chromosome[i] = 0; //ubat bit pada idx menjadi 0 (tidak terpilih)
                }
            }
            
            offset += candidates.size(); 
        }
    }
}
