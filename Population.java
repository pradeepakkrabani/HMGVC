/*
Hybrid-MFF-GA-VMCA/
└── cloudsim
    └── src
        └── org
            └── cloudbus
                └── cloudsim
                    └── hybridvmca
                        └── ga
                            └── Population.java
*/

package org.cloudbus.cloudsim.hybridvmca.ga;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * -------------------------------------------------------------------------
 * Population.java
 * -------------------------------------------------------------------------
 * Represents the population of chromosomes used by
 * GA-VMCA and Hybrid MFF-GA-VMCA.
 *
 * Responsibilities
 * ----------------
 * 1. Initialize population
 * 2. Maintain chromosomes
 * 3. Sort by fitness
 * 4. Elitism support
 * 5. Best/Worst chromosome
 * 6. Population statistics
 *
 * Author : Your Name
 * -------------------------------------------------------------------------
 */
public class Population {

    /**
     * Chromosome list
     */
    private List<Chromosome> chromosomes;

    /**
     * Random generator
     */
    private final Random random;

    /**
     * Constructor
     */
    public Population() {

        chromosomes = new ArrayList<>();
        random = new Random();
    }

    /**
     * Create random population.
     *
     * @param populationSize Number of chromosomes
     * @param vmCount Number of VMs
     * @param hostCount Number of Hosts
     */
    public void initialize(int populationSize,
                           int vmCount,
                           int hostCount) {

        chromosomes.clear();

        for (int i = 0; i < populationSize; i++) {

            Chromosome chromosome = new Chromosome(vmCount);

            chromosome.initializeRandom(hostCount);

            chromosomes.add(chromosome);
        }
    }

    /**
     * Add chromosome.
     */
    public void addChromosome(Chromosome chromosome) {

        chromosomes.add(chromosome);
    }

    /**
     * Remove chromosome.
     */
    public void removeChromosome(Chromosome chromosome) {

        chromosomes.remove(chromosome);
    }

    /**
     * Return chromosome.
     */
    public Chromosome getChromosome(int index) {

        return chromosomes.get(index);
    }

    /**
     * Replace chromosome.
     */
    public void setChromosome(int index,
                              Chromosome chromosome) {

        chromosomes.set(index, chromosome);
    }

    /**
     * Population size.
     */
    public int size() {

        return chromosomes.size();
    }

    /**
     * Return chromosome list.
     */
    public List<Chromosome> getChromosomes() {

        return chromosomes;
    }

    /**
     * Sort by fitness.
     */
    public void sort() {

        Collections.sort(chromosomes);
    }

    /**
     * Best chromosome.
     */
    public Chromosome getBest() {

        sort();

        return chromosomes.get(0);
    }

    /**
     * Worst chromosome.
     */
    public Chromosome getWorst() {

        sort();

        return chromosomes.get(chromosomes.size() - 1);
    }

    /**
     * Random chromosome.
     */
    public Chromosome getRandomChromosome() {

        return chromosomes.get(random.nextInt(chromosomes.size()));
    }

    /**
     * Average fitness.
     */
    public double averageFitness() {

        double sum = 0;

        for (Chromosome c : chromosomes) {

            sum += c.getFitness();
        }

        return sum / chromosomes.size();
    }

    /**
     * Best fitness.
     */
    public double bestFitness() {

        return getBest().getFitness();
    }

    /**
     * Worst fitness.
     */
    public double worstFitness() {

        return getWorst().getFitness();
    }

    /**
     * Population diversity.
     *
     * Counts unique chromosomes.
     */
    public double diversity() {

        int unique = 0;

        for (int i = 0; i < chromosomes.size(); i++) {

            boolean duplicate = false;

            for (int j = 0; j < i; j++) {

                if (chromosomes.get(i).equals(chromosomes.get(j))) {

                    duplicate = true;

                    break;
                }
            }

            if (!duplicate)
                unique++;
        }

        return (double) unique / chromosomes.size();
    }

    /**
     * Elitism.
     *
     * Returns top chromosomes.
     */
    public List<Chromosome> getElite(int eliteCount) {

        sort();

        List<Chromosome> elite = new ArrayList<>();

        for (int i = 0; i < eliteCount; i++) {

            elite.add(chromosomes.get(i).clone());
        }

        return elite;
    }

    /**
     * Replace entire population.
     */
    public void replace(List<Chromosome> newPopulation) {

        chromosomes.clear();

        chromosomes.addAll(newPopulation);
    }

    /**
     * Clear population.
     */
    public void clear() {

        chromosomes.clear();
    }

    /**
     * Print population.
     */
    public void printPopulation() {

        System.out.println("\n========== POPULATION ==========");

        for (int i = 0; i < chromosomes.size(); i++) {

            System.out.println(
                    "Chromosome " + i + " -> " + chromosomes.get(i));
        }

        System.out.println("--------------------------------");

        System.out.println("Population Size : " + size());

        System.out.println("Best Fitness    : " + bestFitness());

        System.out.println("Worst Fitness   : " + worstFitness());

        System.out.println("Average Fitness : " + averageFitness());

        System.out.println("Diversity       : " + diversity());

        System.out.println("================================");
    }

}