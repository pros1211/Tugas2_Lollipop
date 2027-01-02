import java.util.List;
import java.util.Random;

public class LollipopGA {
    public Random myRand;
    public String tipeKromosom;
    public int maxPopulationSize;
    public int totalGeneration;
    public double elitismPct;
    public double crossoverRate;
    public double mutationRate;
    private double bestCost;
    public String stoppingCond;
    public int stagnantCount;
    public int stagnantConstraint;
    public long waktuMulai;
    public long batasWaktu;
    public List<List<Lollipop>> lollipopCandidate;
    public int generasiAkhir;
    public LollipopGA(Random myRand, List<List<Lollipop>> lollipopCandidate, String tipeKromosom, int maxPopulationSize, int totalGeneration, double elitismPct, double crossoverRate, double mutationRate, long batasWaktu) {
        this.myRand = myRand;
        this.tipeKromosom = tipeKromosom;
        this.maxPopulationSize = maxPopulationSize;
        this.totalGeneration = totalGeneration;
        this.bestCost = Double.POSITIVE_INFINITY;
        this.elitismPct = elitismPct;
        this.crossoverRate = crossoverRate;
        this.mutationRate = mutationRate;
        this.batasWaktu = batasWaktu;
        this.stagnantCount = 0;
        this.stagnantConstraint = (this.totalGeneration * 3) / 10;
        this.lollipopCandidate = lollipopCandidate;
        this.generasiAkhir=0;
    }

    private void catatKemajuan(Individual bestIndividual) {
        if (bestIndividual.cost < bestCost - 1e-9) {
            this.bestCost = bestIndividual.cost;
            this.stagnantCount = 0;
        } else {
            this.stagnantCount++;
        }
    }

    public boolean terminate(int generation) {
        if (generation >= this.totalGeneration) { // batas jumlah generasi tercapai
            this.stoppingCond = "BUDGET"; // jika batas generasi tercapai maka alasan berhenti = budget
            return true;
        } else if (this.stagnantCount >= this.stagnantConstraint) {
            this.stoppingCond = "STAGNATION";
            return true;
        } else if (System.currentTimeMillis() - this.waktuMulai >= this.batasWaktu) {
            this.stoppingCond = "TIME";
            return true;
        }
        return false;
    }

    public Individual run(String parentSelect, String crossoverMethod, String mutationMethod, Board clueBoard) {
        int generation = 1;
        this.waktuMulai = System.currentTimeMillis();
        Population currentPopulation = new Population(this.myRand, this.maxPopulationSize, this.lollipopCandidate, this.tipeKromosom, clueBoard);
        currentPopulation.randomPopulation();
        currentPopulation.computeAllFitness();
        catatKemajuan(currentPopulation.getBestIdv());
        while(!terminate(generation)) {
            Population newPopulation=currentPopulation.getNewPopulationWElit(this.elitismPct);
            while(!newPopulation.isFilled()){
                Individual[] parents;
                if(parentSelect.equalsIgnoreCase("tournament")){
                    parents=currentPopulation.tournamentSelection(2, 3);
                }else{
                    parents=currentPopulation.rouletteWheel();
                }
                Individual child;
                if (this.myRand.nextDouble() < this.crossoverRate) {
                    if (crossoverMethod.equalsIgnoreCase("twopoint")) { // untuk test berbagai cara crossover, tergantung input run di main
                        child = parents[0].doTwoPointCrossover(parents[1]); // memakai twopoint
                    } else {
                        child = parents[0].doCrossover(parents[1]); // memakai crossover biasa
                    }
                } else {
                    child = parents[0].copy(); // Jika crossover tidak dilakukan, anak menjadi salinan parent pertama.
                }
                // MUTATION
                if (this.myRand.nextDouble() < this.mutationRate) {// memastikan probabilitas mutasi sesuai dengan nilai
                    // mutation rate
                    if (mutationMethod.equalsIgnoreCase("conflict")) {// untuk test berbagai cara mutation, tergantung input run di main
                        child.doMutationByConflict(); // mutasi berdasarkan informasi jarak yang
                        // tersedia pada matriks jarak
                    } else {
                        child.doMutation(); // mutasi metode biasa
                    }
                }
                newPopulation.addIndividual(child);
            }
            generation++;
            currentPopulation=newPopulation;
            currentPopulation.computeAllFitness();
            catatKemajuan(currentPopulation.getBestIdv());
        }
        this.generasiAkhir = generation;
        return currentPopulation.getBestIdv();
    }
}
