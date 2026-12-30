import java.util.List;
import java.util.Random;

public abstract class Individual implements Comparable<Individual>{
    public Random myRand;
    public int[] chromosome;
    public double fitness;
    public double parentProbability;
    public List<List<Candidate>> candidateList;
    
    public abstract double setFitness();

    public abstract void doMutation();

    public abstract Individual doCrossover(Individual other);

    public abstract Individual doTwoPointCrossover(Individual other);

    public abstract Individual copy();

    @Override
    public int compareTo(Individual other) {
        return Double.compare(other.fitness, this.fitness);
    }
}
