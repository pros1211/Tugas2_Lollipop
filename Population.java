import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Population {
    private int maxPopulationSize;
    // untuk menyimpan semua chromosome (individual) dalam suatu populasi
    private List<Individual> population;
    private Random myRand;
    // array list candidate hasil preprocessing
    private List<List<Lollipop>> candidateList;
    private String tipeKromosom;
    private Board clueBoard;

    public Population(Random myRand, int maxPopulationSize, List<List<Lollipop>> candidateList, String tipeKromosom,
                      Board clueBoard) {
        this.candidateList = candidateList;
        this.myRand = myRand;
        this.maxPopulationSize = maxPopulationSize;
        this.population = new ArrayList<>();
        this.tipeKromosom = tipeKromosom;
        this.clueBoard = clueBoard;
    }

    public boolean addIndividual(Individual individual) {
        if (population.size() >= maxPopulationSize) {
            return false;
        }
        this.population.add(individual);
        return true;
    }

    // initialization untuk random population
    public void randomPopulation() {
        for (int i = 0; i < this.maxPopulationSize; i++) {
            if (this.tipeKromosom.equals("int")) {
                Individual individual = new IndividualInt(myRand, candidateList);
                this.addIndividual(individual);
            } else if (this.tipeKromosom.equals("bit")) {
                Individual individual = new IndividualBit(myRand, candidateList);
                this.addIndividual(individual);
            } else {
                throw new IllegalArgumentException("Tipe chromosome tidak dikenal: " + tipeKromosom);
            }
        }
    }

    public boolean isFilled() { // memeriksa apakah populasi sudah penuh
        return population.size() == this.maxPopulationSize;
    }

    public void computeAllFitness() {
        for (Individual individual : population) {
            individual.setFitness(clueBoard);
        }

        population.sort((a, b) -> Double.compare(b.fitness, a.fitness));
    }

    // Parent Selection
    public Individual[] rouletteWheel() {
        Individual[] parents = new Individual[2];

        // 1. menghitung pemabagi probabilitias
        double sumfitness = 0; // pembagi untuk probabilitiasnya
        for (int i = 0; i < this.population.size(); i++) {
            sumfitness = sumfitness + this.population.get(i).fitness;
        }

        // 2. menghitung setiap probabilitas setiap individu
        for (int i = 0; i < this.population.size(); i++) {// menghitung setiap probabilitas setiap individual
            ((Individual) this.population.get(i)).parentProbability = (1.0 * this.population.get(i).fitness)
                    / sumfitness;
        }

        // 3. menentukan 2 individu menjadi parent untuk melakukan offpsring
        for (int n = 0; n < 2; n++) { // pemilihan secara random dan probabilitias 2 parent yang akan melakukan
            // crossover
            int i = -1; // mulai dari -1 karena increment array dimulai dari 0
            double prob = this.myRand.nextDouble(); // menghasilkan angka random dari 0 - 1, untuk menentukan angka
            // probabilitasnya
            double sum = 0.0;
            do {
                i++;
                sum = sum + this.population.get(i).parentProbability; // rouleteWheel dengan cara cumulative sum
            } while (sum < prob); // ketika sum >= prob individu pada indeks i terpilih
            parents[n] = this.population.get(i); // menyimpan individu terpilih sebagai parent ke -n
        }

        return parents;
    }

    // Tournament Selection
    // jumlahParentDipilih : jumlah parent untuk melakukan crossover
    // jumlahIndividu : jumlahIndividu setiap kelompok
    public Individual[] tournamentSelection(int jumlahParentDipilih, int jumlahIndividu) {
        if (jumlahParentDipilih < 1 || jumlahIndividu < 1) { // Pastikan kedua jumlah minimal satu.
            throw new IllegalArgumentException("Jumlah induk dan kandidat harus positif."); // Hentikan jika input //
            // salah.
        }

        Individual[] parents = new Individual[jumlahParentDipilih]; // parent yang akan melakukan crossover

        for (int i = 0; i < parents.length; i++) { // loop yang bertujaun untuk memilih kandidat parent
            int indexAwal = this.myRand.nextInt(this.population.size()); // temporary index
            Individual terbaik = this.population.get(indexAwal); // temporary kandidat

            for (int j = 1; j < jumlahIndividu; j++) { // loop group
                int index = this.myRand.nextInt(this.population.size()); // memilih index kandidat secara random
                Individual kandidat = this.population.get(index); // memilih kandidat dengan index

                if (kandidat.fitness > terbaik.fitness) { // switch kandidat menjadi terbaik karena memiliki fitness
                    // lebih bagus
                    terbaik = kandidat;
                }
            }

            parents[i] = terbaik;
        }

        return parents;
    }

    public Individual getBestIdv() { // mengambil individu terbatik dari populasi
        return this.population.get(0);
    }

    public Population getNewPopulationWElit(double elitismPct) {
        Population newPopulation = new Population(this.myRand, this.maxPopulationSize, this.candidateList, this.tipeKromosom, this.clueBoard);
        int n = (int) (elitismPct * maxPopulationSize);
        for (int i = 0; i < n; i++) {
            newPopulation.addIndividual(population.get(i).copy());
        }
        return newPopulation;
    }

    public List<Individual> getTopIndividuals() {
        int limit = Math.min(5, population.size());

        return new ArrayList<>(population.subList(0, limit));
    }
}
