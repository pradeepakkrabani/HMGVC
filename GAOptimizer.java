cloudsim/src/org/cloudbus/cloudsim/hybridvmca/ga/GAOptimizer.java/*
*/

package org.cloudbus.cloudsim.hybridvmca.ga;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;

import java.util.ArrayList;
import java.util.List;

/**
 * -------------------------------------------------------------------------
 * GAOptimizer.java
 * -------------------------------------------------------------------------
 * Genetic Algorithm optimizer for GA-VMCA and Hybrid MFF-GA-VMCA.
 *
 * The optimizer supports:
 * 1. Random population initialization
 * 2. MFF-VMCA seed chromosome
 * 3. Fitness evaluation
 * 4. Tournament selection
 * 5. Crossover
 * 6. Mutation
 * 7. Constraint validation
 * 8. Elitism
 * 9. Best chromosome extraction
 *
 * Lower fitness value indicates a better VM placement.
 *
 * -------------------------------------------------------------------------
 */
public class GAOptimizer {

    private int populationSize = 30;
    private int maxGenerations = 50;

    private double crossoverProbability = 0.80;
    private double mutationProbability = 0.05;

    private int tournamentSize = 3;
    private int eliteCount = 1;

    private final Selection selection;
    private final Crossover crossover;
    private final Mutation mutation;
    private final FitnessFunction fitnessFunction;

    /**
     * Default constructor.
     */
    public GAOptimizer() {

        selection = new Selection(tournamentSize);
        crossover = new Crossover(crossoverProbability);
        mutation = new Mutation(mutationProbability);
        fitnessFunction = new FitnessFunction();
    }

    /**
     * Constructor with GA parameters.
     */
    public GAOptimizer(
            int populationSize,
            int maxGenerations,
            double crossoverProbability,
            double mutationProbability,
            int tournamentSize,
            int eliteCount) {

        this.populationSize = populationSize;
        this.maxGenerations = maxGenerations;
        this.crossoverProbability = crossoverProbability;
        this.mutationProbability = mutationProbability;
        this.tournamentSize = tournamentSize;
        this.eliteCount = eliteCount;

        selection = new Selection(tournamentSize);
        crossover = new Crossover(crossoverProbability);
        mutation = new Mutation(mutationProbability);
        fitnessFunction = new FitnessFunction();
    }

    /**
     * ---------------------------------------------------------
     * GA optimization without an MFF seed.
     * ---------------------------------------------------------
     */
    public Chromosome optimize(
            List<Vm> vmList,
            List<Host> hostList,
            double communicationCost) {

        Population population = new Population();

        population.initialize(
                populationSize,
                vmList.size(),
                hostList.size());

        evaluatePopulation(
                population,
                vmList,
                hostList,
                communicationCost);

        return evolve(
                population,
                vmList,
                hostList,
                communicationCost);
    }

    /**
     * ---------------------------------------------------------
     * Hybrid optimization.
     *
     * The MFF-VMCA solution is injected into the initial
     * GA population as the first chromosome.
     * ---------------------------------------------------------
     */
    public Chromosome optimizeWithMFFSeed(
            Chromosome mffSolution,
            List<Vm> vmList,
            List<Host> hostList,
            double communicationCost) {

        Population population = new Population();

        /*
         * Generate the remaining population randomly.
         *
         * We generate populationSize - 1 chromosomes because
         * the MFF solution occupies the first position.
         */
        population.initialize(
                Math.max(0, populationSize - 1),
                vmList.size(),
                hostList.size());

        /*
         * MFF-VMCA solution becomes the first chromosome.
         */
        population.addChromosome(mffSolution.clone());

        /*
         * Evaluate all chromosomes.
         */
        evaluatePopulation(
                population,
                vmList,
                hostList,
                communicationCost);

        /*
         * Run GA refinement.
         */
        return evolve(
                population,
                vmList,
                hostList,
                communicationCost);
    }

    /**
     * ---------------------------------------------------------
     * Evolution process.
     * ---------------------------------------------------------
     */
    private Chromosome evolve(
            Population population,
            List<Vm> vmList,
            List<Host> hostList,
            double communicationCost) {

        for (int generation = 0;
             generation < maxGenerations;
             generation++) {

            /*
             * Sort population so that the best chromosome
             * appears first.
             */
            population.sort();

            /*
             * Preserve elite chromosomes.
             */
            List<Chromosome> nextGeneration =
                    new ArrayList<>();

            int numberOfElites =
                    Math.min(eliteCount, population.size());

            for (int i = 0; i < numberOfElites; i++) {

                nextGeneration.add(
                        population.getChromosome(i).clone());
            }

            /*
             * Generate remaining offspring.
             */
            while (nextGeneration.size() < populationSize) {

                Chromosome[] parents =
                        selection.selectParents(population);

                Chromosome parent1 = parents[0];
                Chromosome parent2 = parents[1];

                /*
                 * Single-point crossover.
                 */
                Chromosome[] offspring =
                        crossover.singlePoint(
                                parent1,
                                parent2);

                Chromosome child1 = offspring[0];
                Chromosome child2 = offspring[1];

                /*
                 * Mutation.
                 */
                mutation.randomMutation(
                        child1,
                        hostList.size());

                mutation.randomMutation(
                        child2,
                        hostList.size());

                /*
                 * Validate child 1.
                 */
                if (mutation.validate(
                        child1,
                        hostList.size())) {

                    nextGeneration.add(child1);
                }

                /*
                 * Validate child 2.
                 */
                if (nextGeneration.size() < populationSize
                        && mutation.validate(
                        child2,
                        hostList.size())) {

                    nextGeneration.add(child2);
                }
            }

            /*
             * Replace current population.
             */
            population.getChromosomes().clear();

            for (Chromosome chromosome :
                    nextGeneration) {

                population.addChromosome(chromosome);
            }

            /*
             * Evaluate new population.
             */
            evaluatePopulation(
                    population,
                    vmList,
                    hostList,
                    communicationCost);
        }

        /*
         * Final sorting.
         *
         * Lowest fitness = best solution.
         */
        population.sort();

        return population.getBest().clone();
    }

    /**
     * ---------------------------------------------------------
     * Evaluate complete population.
     * ---------------------------------------------------------
     */
    private void evaluatePopulation(
            Population population,
            List<Vm> vmList,
            List<Host> hostList,
            double communicationCost) {

        for (Chromosome chromosome :
                population.getChromosomes()) {

            fitnessFunction.evaluate(
                    chromosome,
                    vmList,
                    hostList,
                    communicationCost);
        }

        population.sort();
    }

    /**
     * Get best chromosome from a population.
     */
    public Chromosome getBest(
            Population population) {

        population.sort();

        return population.getBest().clone();
    }

    /**
     * ---------------------------------------------------------
     * Getters and setters
     * ---------------------------------------------------------
     */

    public int getPopulationSize() {
        return populationSize;
    }

    public void setPopulationSize(int populationSize) {
        this.populationSize = populationSize;
    }

    public int getMaxGenerations() {
        return maxGenerations;
    }

    public void setMaxGenerations(int maxGenerations) {
        this.maxGenerations = maxGenerations;
    }

    public double getCrossoverProbability() {
        return crossoverProbability;
    }

    public void setCrossoverProbability(
            double crossoverProbability) {

        this.crossoverProbability =
                crossoverProbability;

        crossover.setCrossoverProbability(
                crossoverProbability);
    }

    public double getMutationProbability() {
        return mutationProbability;
    }

    public void setMutationProbability(
            double mutationProbability) {

        this.mutationProbability =
                mutationProbability;

        mutation.setMutationProbability(
                mutationProbability);
    }

    public int getTournamentSize() {
        return tournamentSize;
    }

    public void setTournamentSize(int tournamentSize) {

        this.tournamentSize = tournamentSize;

        selection.setTournamentSize(
                tournamentSize);
    }

    public int getEliteCount() {
        return eliteCount;
    }

    public void setEliteCount(int eliteCount) {
        this.eliteCount = eliteCount;
    }

    public FitnessFunction getFitnessFunction() {
        return fitnessFunction;
    }
}