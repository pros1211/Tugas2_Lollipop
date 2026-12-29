import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Population {
    private int populationSize=0;
    private int maxPopulationSize;
//   untuk menyimpan semua chromosome (individual) dalam suatu populasi
    private List<Individual> population;
    private Random myRand;
//    array list candidate hasil preprocessing
    private List<List<Candidate>> candidateList;
    private String tipeKromosom;
    public Population(Random myRand, int maxPopulationSize, List<List<Candidate>> candidateList, String tipeKromosom){
        this.candidateList=candidateList;
        this.myRand=myRand;
        this.maxPopulationSize=maxPopulationSize;
        this.population=new ArrayList<>();
        this.tipeKromosom=tipeKromosom;
    }
    public boolean addIndividual(Individual individual){
        if(populationSize>maxPopulationSize){
            return false;
        }
        this.population.add(individual);
        populationSize++;
        return true;
    }
//    initialization untuk random population
    public void randomPopulation(){
        for(int i=0;i<this.populationSize;i++){
            if(this.tipeKromosom.equals("int")){
                Individual individual = new IndividualInt(myRand, candidateList);
                this.addIndividual(individual);
            }else{
                Individual individual=new IndividualBit(myRand, candidateList);
                this.addIndividual(individual);
            }
        }
    }
    public boolean isFilled() { // memeriksa apakah populasi sudah penuh
        return this.maxPopulationSize == this.populationSize;
    }
}
