/*src/org/cloudbus/cloudsim/hybridvmca/simulation/ExperimentConfig.java*/

package org.cloudbus.cloudsim.hybridvmca.simulation;

/**
 * Configuration parameters for Hybrid MFF-GA-VMCA
 * CloudSim experiments.
 *
 * This class centralizes all experimental parameters so that
 * the same configuration can be used for MFF-VMCA, GA-VMCA,
 * and Hybrid MFF-GA-VMCA.
 */
public class ExperimentConfig {

    /* ---------------------------------------------------------
     * CloudSim experiment parameters
     * --------------------------------------------------------- */

    private int numberOfHosts = 20;

    private int numberOfVms = 50;

    private int numberOfRuns = 30;


    /* ---------------------------------------------------------
     * GA parameters
     * --------------------------------------------------------- */

    private int populationSize = 30;

    private int maxGenerations = 50;

    private double crossoverProbability = 0.80;

    private double mutationProbability = 0.05;

    private int tournamentSize = 3;

    private int eliteCount = 1;


    /* ---------------------------------------------------------
     * Workload parameters
     * --------------------------------------------------------- */

    private double vmMipsMin = 500.0;

    private double vmMipsMax = 2000.0;

    private int vmPes = 1;

    private int vmRam = 1024;

    private long vmBw = 1000;

    private long vmSize = 10000;


    /* ---------------------------------------------------------
     * Host parameters
     * --------------------------------------------------------- */

    private double hostMips = 10000.0;

    private int hostPes = 4;

    private int hostRam = 16384;

    private long hostBw = 10000;

    private long hostStorage = 1000000;


    /* ---------------------------------------------------------
     * Output parameters
     * --------------------------------------------------------- */

    private String outputDirectory =
            "results";

    private String csvFileName =
            "cloudsim_vm_placement_results.csv";


    /**
     * Default constructor.
     */
    public ExperimentConfig() {
    }


    /* =========================================================
     * CloudSim configuration
     * ========================================================= */

    public int getNumberOfHosts() {
        return numberOfHosts;
    }

    public void setNumberOfHosts(int numberOfHosts) {
        this.numberOfHosts = numberOfHosts;
    }

    public int getNumberOfVms() {
        return numberOfVms;
    }

    public void setNumberOfVms(int numberOfVms) {
        this.numberOfVms = numberOfVms;
    }

    public int getNumberOfRuns() {
        return numberOfRuns;
    }

    public void setNumberOfRuns(int numberOfRuns) {
        this.numberOfRuns = numberOfRuns;
    }


    /* =========================================================
     * GA configuration
     * ========================================================= */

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
    }

    public double getMutationProbability() {
        return mutationProbability;
    }

    public void setMutationProbability(
            double mutationProbability) {

        this.mutationProbability =
                mutationProbability;
    }

    public int getTournamentSize() {
        return tournamentSize;
    }

    public void setTournamentSize(int tournamentSize) {
        this.tournamentSize = tournamentSize;
    }

    public int getEliteCount() {
        return eliteCount;
    }

    public void setEliteCount(int eliteCount) {
        this.eliteCount = eliteCount;
    }


    /* =========================================================
     * VM configuration
     * ========================================================= */

    public double getVmMipsMin() {
        return vmMipsMin;
    }

    public void setVmMipsMin(double vmMipsMin) {
        this.vmMipsMin = vmMipsMin;
    }

    public double getVmMipsMax() {
        return vmMipsMax;
    }

    public void setVmMipsMax(double vmMipsMax) {
        this.vmMipsMax = vmMipsMax;
    }

    public int getVmPes() {
        return vmPes;
    }

    public void setVmPes(int vmPes) {
        this.vmPes = vmPes;
    }

    public int getVmRam() {
        return vmRam;
    }

    public void setVmRam(int vmRam) {
        this.vmRam = vmRam;
    }

    public long getVmBw() {
        return vmBw;
    }

    public void setVmBw(long vmBw) {
        this.vmBw = vmBw;
    }

    public long getVmSize() {
        return vmSize;
    }

    public void setVmSize(long vmSize) {
        this.vmSize = vmSize;
    }


    /* =========================================================
     * Host configuration
     * ========================================================= */

    public double getHostMips() {
        return hostMips;
    }

    public void setHostMips(double hostMips) {
        this.hostMips = hostMips;
    }

    public int getHostPes() {
        return hostPes;
    }

    public void setHostPes(int hostPes) {
        this.hostPes = hostPes;
    }

    public int getHostRam() {
        return hostRam;
    }

    public void setHostRam(int hostRam) {
        this.hostRam = hostRam;
    }

    public long getHostBw() {
        return hostBw;
    }

    public void setHostBw(long hostBw) {
        this.hostBw = hostBw;
    }

    public long getHostStorage() {
        return hostStorage;
    }

    public void setHostStorage(long hostStorage) {
        this.hostStorage = hostStorage;
    }


    /* =========================================================
     * Output configuration
     * ========================================================= */

    public String getOutputDirectory() {
        return outputDirectory;
    }

    public void setOutputDirectory(
            String outputDirectory) {

        this.outputDirectory =
                outputDirectory;
    }

    public String getCsvFileName() {
        return csvFileName;
    }

    public void setCsvFileName(
            String csvFileName) {

        this.csvFileName =
                csvFileName;
    }


    /**
     * Return complete CSV output path.
     */
    public String getCsvOutputPath() {

        if (outputDirectory == null
                || outputDirectory.trim().isEmpty()) {

            return csvFileName;
        }

        return outputDirectory
                + java.io.File.separator
                + csvFileName;
    }


    /**
     * Validate configuration before running an experiment.
     */
    public void validate() {

        if (numberOfHosts <= 0) {
            throw new IllegalArgumentException(
                    "Number of hosts must be greater than zero.");
        }

        if (numberOfVms <= 0) {
            throw new IllegalArgumentException(
                    "Number of VMs must be greater than zero.");
        }

        if (numberOfRuns <= 0) {
            throw new IllegalArgumentException(
                    "Number of runs must be greater than zero.");
        }

        if (populationSize < 2) {
            throw new IllegalArgumentException(
                    "GA population size must be at least 2.");
        }

        if (maxGenerations <= 0) {
            throw new IllegalArgumentException(
                    "Maximum generations must be greater than zero.");
        }

        if (crossoverProbability < 0.0
                || crossoverProbability > 1.0) {

            throw new IllegalArgumentException(
                    "Crossover probability must be between 0 and 1.");
        }

        if (mutationProbability < 0.0
                || mutationProbability > 1.0) {

            throw new IllegalArgumentException(
                    "Mutation probability must be between 0 and 1.");
        }

        if (tournamentSize <= 0) {
            throw new IllegalArgumentException(
                    "Tournament size must be greater than zero.");
        }

        if (eliteCount < 0
                || eliteCount >= populationSize) {

            throw new IllegalArgumentException(
                    "Elite count must be >= 0 and < population size.");
        }

        if (vmMipsMin <= 0
                || vmMipsMax < vmMipsMin) {

            throw new IllegalArgumentException(
                    "Invalid VM MIPS range.");
        }

        if (hostMips <= 0) {

            throw new IllegalArgumentException(
                    "Host MIPS must be greater than zero.");
        }
    }


    /**
     * Print configuration to console.
     */
    public void printConfiguration() {

        System.out.println(
                "============================================");

        System.out.println(
                "Hybrid MFF-GA-VMCA Experiment Configuration");

        System.out.println(
                "============================================");

        System.out.println(
                "Hosts              : "
                        + numberOfHosts);

        System.out.println(
                "VMs                : "
                        + numberOfVms);

        System.out.println(
                "Runs               : "
                        + numberOfRuns);

        System.out.println(
                "Population Size    : "
                        + populationSize);

        System.out.println(
                "Generations        : "
                        + maxGenerations);

        System.out.println(
                "Crossover Rate     : "
                        + crossoverProbability);

        System.out.println(
                "Mutation Rate      : "
                        + mutationProbability);

        System.out.println(
                "Tournament Size    : "
                        + tournamentSize);

        System.out.println(
                "Elite Count        : "
                        + eliteCount);

        System.out.println(
                "VM MIPS Range      : "
                        + vmMipsMin
                        + " - "
                        + vmMipsMax);

        System.out.println(
                "Host MIPS          : "
                        + hostMips);

        System.out.println(
                "Output CSV         : "
                        + getCsvOutputPath());

        System.out.println(
                "============================================");
    }
}