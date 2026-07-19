/*
Hybrid-MFF-GA-VMCA/
└── cloudsim
    └── src
        └── org
            └── cloudbus
                └── cloudsim
                    └── hybridvmca
                        └── ga
                            └── Chromosome.java
*/

package org.cloudbus.cloudsim.hybridvmca.ga;

import java.util.Arrays;
import java.util.Random;

/**
 * -------------------------------------------------------------------------
 * Chromosome.java
 * -------------------------------------------------------------------------
 * Represents one VM placement solution.
 *
 * Gene Representation
 * -------------------
 * Gene Index   : VM ID
 * Gene Value   : Host ID
 *
 * Example
 * --------
 * VM0 -> Host2
 * VM1 -> Host0
 * VM2 -> Host4
 * VM3 -> Host1
 *
 * Chromosome
 * ----------
 * [2,0,4,1]
 *
 * Used by
 * --------
 * GA-VMCA
 * Hybrid MFF-GA-VMCA
 *
 * -------------------------------------------------------------------------
 */
public class Chromosome implements Comparable<Chromosome>, Cloneable {

    /**
     * VM → Host mapping
     */
    private int[] genes;

    /**
     * Fitness value
     */
    private double fitness;

    /**
     * Random generator
     */
    private static final Random random = new Random();

    /**
     * Constructor
     */
    public Chromosome(int numberOfVMs) {

        genes = new int[numberOfVMs];
        fitness = Double.MAX_VALUE;
    }

    /**
     * Random chromosome initialization
     */
    public void initializeRandom(int numberOfHosts) {

        for (int i = 0; i < genes.length; i++) {

            genes[i] = random.nextInt(numberOfHosts);
        }
    }

    /**
     * Gene getter
     */
    public int getGene(int index) {

        return genes[index];
    }

    /**
     * Gene setter
     */
    public void setGene(int index, int value) {

        genes[index] = value;
    }

    /**
     * Entire chromosome
     */
    public int[] getGenes() {

        return genes;
    }

    /**
     * Replace chromosome
     */
    public void setGenes(int[] genes) {

        this.genes = Arrays.copyOf(genes, genes.length);
    }

    /**
     * Number of genes
     */
    public int size() {

        return genes.length;
    }

    /**
     * Swap two genes
     */
    public void swap(int i, int j) {

        int temp = genes[i];

        genes[i] = genes[j];

        genes[j] = temp;
    }

    /**
     * Deep copy
     */
    @Override
    public Chromosome clone() {

        Chromosome copy = new Chromosome(genes.length);

        copy.setGenes(this.genes);

        copy.setFitness(this.fitness);

        return copy;
    }

    /**
     * Fitness getter
     */
    public double getFitness() {

        return fitness;
    }

    /**
     * Fitness setter
     */
    public void setFitness(double fitness) {

        this.fitness = fitness;
    }

    /**
     * Compare chromosomes
     */
    @Override
    public int compareTo(Chromosome other) {

        return Double.compare(this.fitness, other.fitness);
    }

    /**
     * Equality
     */
    @Override
    public boolean equals(Object obj) {

        if (!(obj instanceof Chromosome))
            return false;

        Chromosome other = (Chromosome) obj;

        return Arrays.equals(this.genes, other.genes);
    }

    /**
     * Hash code
     */
    @Override
    public int hashCode() {

        return Arrays.hashCode(genes);
    }

    /**
     * Chromosome string
     */
    @Override
    public String toString() {

        return Arrays.toString(genes) +
                " Fitness = " + fitness;
    }

}