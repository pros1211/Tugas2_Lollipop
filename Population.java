import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Population {
    private int populationSize;
    private List<Individual> population;
    private Random myRand;
    private List<List<Candidate>> candidateList;
    public Population(Random myRand, int populationSize, List<List<Candidate>> candidateList){
        this.candidateList=candidateList;
        this.myRand=myRand;
        this.populationSize=populationSize;
        this.population=new ArrayList<>();
    }
    public void randomPopulation(){
        for(int i=0;i<this.populationSize;i++){
            Individual individual=new IndividualInt(myRand, candidateList);
            population.add(individual);
        }
    }
}
