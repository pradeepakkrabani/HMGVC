Hybrid-MFF-GA-VMCA/
└── cloudsim
    └── src
        └── org
            └── cloudbus
                └── cloudsim
                    └── hybridvmca
                        └── ga
                            └── Mutation.java/*
*/
package org.cloudbus.cloudsim.hybridvmca.ga;

import java.util.Random;

/**
 * -------------------------------------------------------------------------
 * Mutation.java
 * -------------------------------------------------------------------------
 * Mutation operators for GA-VMCA and Hybrid MFF-GA-VMCA.
 *
 * Supported Operators
 * -------------------
 * 1. Random Mutation
 * 2. Swap Mutation
 * 3. Adaptive Mutation
 *
 * Gene Representation
 * -------------------
 * Gene Index = VM ID
 * Gene Value = Host ID
 *
 * -------------------------------------------------------------------------
 */
public class Mutation {

    /**
     * Mutation probability
     */
    private double mutationProbability = 0.05;

    /**
     * Random generator
     */
    private final Random random = new Random();

    /**
     * Default constructor
     */
    public Mutation() {
    }

    /**
     * Constructor
     */
    public Mutation(double probability) {
        this.mutationProbability = probability;
    }

    /**
     * --------------------------------------------------
     * Random Mutation
     * --------------------------------------------------
     *
     * Randomly assigns a VM to another host.
     */
    public void randomMutation(Chromosome chromosome,
                               int hostCount) {

        if (random.nextDouble() > mutationProbability)
            return;

        int gene = random.nextInt(chromosome.size());

        chromosome.setGene(
                gene,
                random.nextInt(hostCount));
    }

    /**
     * --------------------------------------------------
     * Swap Mutation
     * --------------------------------------------------
     *
     * Swaps host assignments of two VMs.
     */
    public void swapMutation(Chromosome chromosome) {

        if (random.nextDouble() > mutationProbability)
            return;

        int gene1 = random.nextInt(chromosome.size());

        int gene2 = random.nextInt(chromosome.size());

        while (gene1 == gene2) {
            gene2 = random.nextInt(chromosome.size());
        }

        int temp = chromosome.getGene(gene1);

        chromosome.setGene(gene1,
                chromosome.getGene(gene2));

        chromosome.setGene(gene2,
                temp);
    }

    /**
     * --------------------------------------------------
     * Adaptive Mutation
     * --------------------------------------------------
     *
     * Increases mutation probability for poor solutions.
     */
    public void adaptiveMutation(Chromosome chromosome,
                                 int hostCount,
                                 double averageFitness) {

        double probability = mutationProbability;

        if (chromosome.getFitness() > averageFitness) {

            probability *= 2.0;
        }

        if (random.nextDouble() > probability)
            return;

        int gene = random.nextInt(chromosome.size());

        chromosome.setGene(
                gene,
                random.nextInt(hostCount));
    }

    /**
     * --------------------------------------------------
     * Validate chromosome.
     * --------------------------------------------------
     */
    public boolean validate(Chromosome chromosome,
                            int hostCount) {

        for (int gene : chromosome.getGenes()) {

            if (gene < 0 || gene >= hostCount) {
                return false;
            }
        }

        return true;
    }

    /**
     * Getter
     */
    public double getMutationProbability() {
        return mutationProbability;
    }

    /**
     * Setter
     */
    public void setMutationProbability(double mutationProbability) {
        this.mutationProbability = mutationProbability;
    }
}