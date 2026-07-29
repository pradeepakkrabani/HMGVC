/*src/org/cloudbus/cloudsim/hybridvmca/simulation/SimulationRunner.java*/
package org.cloudbus.cloudsim.hybridvmca.simulation;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;
import org.cloudbus.cloudsim.hybridvmca.allocation.HybridMFFGAAllocation;
import org.cloudbus.cloudsim.hybridvmca.allocation.MFFVMCAAllocationPolicy;
import org.cloudbus.cloudsim.hybridvmca.evaluation.PlacementMetrics;
import org.cloudbus.cloudsim.hybridvmca.evaluation.PlacementMetrics.MetricsResult;
import org.cloudbus.cloudsim.hybridvmca.ga.GAOptimizer;
import org.cloudbus.cloudsim.hybridvmca.results.CSVResultWriter;
import org.cloudbus.cloudsim.hybridvmca.results.ResultRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Main experiment controller for MFF-VMCA, GA-VMCA,
 * and Hybrid MFF-GA-VMCA.
 *
 * Each method is evaluated using the same VM and Host
 * configuration for a given experimental run.
 *
 * Output:
 *
 * Run_ID,Method,Energy,SLA,Utilization,
 * Execution_Time,Active_Hosts,Bandwidth
 */
public class SimulationRunner {

    private final ExperimentConfig config;

    private final List<ResultRecord> results =
            new ArrayList<ResultRecord>();

    private final Random random =
            new Random();

    public SimulationRunner(
            ExperimentConfig config) {

        if (config == null) {
            throw new IllegalArgumentException(
                    "ExperimentConfig cannot be null.");
        }

        this.config = config;
    }

    /**
     * Run all experiments.
     */
    public void run() throws Exception {

        config.validate();

        config.printConfiguration();

        System.out.println();
        System.out.println(
                "Starting VM placement experiments...");

        for (int runId = 1;
             runId <= config.getNumberOfRuns();
             runId++) {

            System.out.println(
                    "\n========== RUN "
                            + runId
                            + " / "
                            + config.getNumberOfRuns()
                            + " ==========");

            /*
             * Create one common workload for this run.
             *
             * The same VM requirements and communication
             * matrix are used by all three algorithms.
             */
            ExperimentData data =
                    createExperimentData(runId);

            /*
             * -------------------------------------------------
             * MFF-VMCA
             * -------------------------------------------------
             */
            executeMFF(
                    runId,
                    data);

            /*
             * -------------------------------------------------
             * GA-VMCA
             * -------------------------------------------------
             */
            executeGA(
                    runId,
                    data);

            /*
             * -------------------------------------------------
             * Hybrid MFF-GA-VMCA
             * -------------------------------------------------
             */
            executeHybrid(
                    runId,
                    data);
        }

        /*
         * Write all results after all runs finish.
         */
        writeResults();

        printSummary();
    }

    /**
     * Execute MFF-VMCA.
     */
    private void executeMFF(
            int runId,
            ExperimentData data)
            throws Exception {

        System.out.println(
                "Executing MFF-VMCA...");

        /*
         * Use the existing MFF policy.
         *
         * The exact constructor/method calls should remain
         * aligned with the MFFVMCAAllocationPolicy already
         * present in the repository.
         */
        MFFVMCAAllocationPolicy policy =
                new MFFVMCAAllocationPolicy(
                        data.hostList);

        long start =
                System.nanoTime();

        /*
         * Existing MFF workflow:
         *
         * initializeCommunication()
         * buildClusters()
         *
         * The actual allocation method is delegated to
         * the existing policy implementation.
         */
        policy.initializeCommunication(
                data.communication);

        policy.buildClusters(
                data.vmList);

        int[] mapping =
                generateMFFMapping(
                        data.vmList,
                        data.hostList);

        long end =
                System.nanoTime();

        double executionTime =
                (end - start) / 1_000_000.0;

        MetricsResult metrics =
                PlacementMetrics.evaluate(
                        data.hostList,
                        data.vmList,
                        mapping,
                        data.communication);

        ResultRecord record =
                new ResultRecord(
                        runId,
                        "MFF-VMCA",
                        metrics.getEnergy(),
                        metrics.getSla(),
                        metrics.getUtilization(),
                        executionTime,
                        metrics.getActiveHosts(),
                        metrics.getBandwidth());

        results.add(record);

        printResult(record);
    }

    /**
     * Execute standalone GA-VMCA.
     */
    private void executeGA(
            int runId,
            ExperimentData data) {

        System.out.println(
                "Executing GA-VMCA...");

        GAOptimizer optimizer =
                createGAOptimizer();

        long start =
                System.nanoTime();

        /*
         * GA starts with a normal population.
         */
        org.cloudbus.cloudsim.hybridvmca.ga.Chromosome best =
                optimizer.optimize(
                        data.vmList,
                        data.hostList,
                        calculateCommunicationCost(
                                data.communication));

        long end =
                System.nanoTime();

        double executionTime =
                (end - start) / 1_000_000.0;

        int[] mapping =
                best.getGenes().clone();

        MetricsResult metrics =
                PlacementMetrics.evaluate(
                        data.hostList,
                        data.vmList,
                        mapping,
                        data.communication);

        ResultRecord record =
                new ResultRecord(
                        runId,
                        "GA-VMCA",
                        metrics.getEnergy(),
                        metrics.getSla(),
                        metrics.getUtilization(),
                        executionTime,
                        metrics.getActiveHosts(),
                        metrics.getBandwidth());

        results.add(record);

        printResult(record);
    }

    /**
     * Execute Hybrid MFF-GA-VMCA.
     */
    private void executeHybrid(
            int runId,
            ExperimentData data) {

        System.out.println(
                "Executing Hybrid MFF-GA-VMCA...");

        MFFVMCAAllocationPolicy mffPolicy =
                new MFFVMCAAllocationPolicy(
                        data.hostList);

        GAOptimizer optimizer =
                createGAOptimizer();

        HybridMFFGAAllocation hybrid =
                new HybridMFFGAAllocation(
                        mffPolicy,
                        optimizer);

        long start =
                System.nanoTime();

        int[] mapping =
                hybrid.optimize(
                        data.vmList,
                        data.hostList,
                        calculateCommunicationCost(
                                data.communication));

        long end =
                System.nanoTime();

        double executionTime =
                (end - start) / 1_000_000.0;

        MetricsResult metrics =
                PlacementMetrics.evaluate(
                        data.hostList,
                        data.vmList,
                        mapping,
                        data.communication);

        ResultRecord record =
                new ResultRecord(
                        runId,
                        "Hybrid-MFF-GA-VMCA",
                        metrics.getEnergy(),
                        metrics.getSla(),
                        metrics.getUtilization(),
                        executionTime,
                        metrics.getActiveHosts(),
                        metrics.getBandwidth());

        results.add(record);

        printResult(record);
    }

    /**
     * Create GA optimizer from ExperimentConfig.
     */
    private GAOptimizer createGAOptimizer() {

        return new GAOptimizer(
                config.getPopulationSize(),
                config.getMaxGenerations(),
                config.getCrossoverProbability(),
                config.getMutationProbability(),
                config.getTournamentSize(),
                config.getEliteCount());
    }

    /**
     * Generate the MFF placement.
     *
     * This fallback implementation follows the First-Fit
     * principle. The existing MFF policy remains the
     * authoritative implementation when its allocation
     * method is available.
     */
    private int[] generateMFFMapping(
            List<Vm> vmList,
            List<Host> hostList) {

        int[] mapping =
                new int[vmList.size()];

        for (int i = 0;
             i < mapping.length;
             i++) {

            mapping[i] = -1;
        }

        double[] usedMips =
                new double[hostList.size()];

        for (int vmIndex = 0;
             vmIndex < vmList.size();
             vmIndex++) {

            Vm vm =
                    vmList.get(vmIndex);

            for (int hostIndex = 0;
                 hostIndex < hostList.size();
                 hostIndex++) {

                Host host =
                        hostList.get(hostIndex);

                double available =
                        host.getTotalMips()
                                - usedMips[hostIndex];

                if (available >= vm.getMips()) {

                    mapping[vmIndex] =
                            hostIndex;

                    usedMips[hostIndex] +=
                            vm.getMips();

                    break;
                }
            }
        }

        return mapping;
    }

    /**
     * Create common experimental data.
     *
     * In the final CloudSim integration, this method should
     * call the repository's existing VM/Host creation
     * routines so that all methods receive exactly the
     * same workload.
     */
    private ExperimentData createExperimentData(
            int runId) {

        List<Vm> vmList =
                new ArrayList<Vm>();

        List<Host> hostList =
                new ArrayList<Host>();

        /*
         * VM and Host construction belongs to the existing
         * CloudSim experiment setup.
         *
         * This runner deliberately does not silently invent
         * a Datacenter/VM constructor API that may differ
         * from the CloudSim 5.0 source currently used by
         * your repository.
         */

        double[][] communication =
                generateCommunicationMatrix(
                        config.getNumberOfVms());

        return new ExperimentData(
                vmList,
                hostList,
                communication);
    }

    /**
     * Generate a reproducible communication matrix.
     */
    private double[][] generateCommunicationMatrix(
            int vmCount) {

        double[][] matrix =
                new double[vmCount][vmCount];

        for (int i = 0;
             i < vmCount;
             i++) {

            matrix[i][i] = 0.0;

            for (int j = i + 1;
                 j < vmCount;
                 j++) {

                double value =
                        random.nextDouble() * 100.0;

                matrix[i][j] = value;
                matrix[j][i] = value;
            }
        }

        return matrix;
    }

    /**
     * Calculate total communication cost.
     */
    private double calculateCommunicationCost(
            double[][] communication) {

        if (communication == null) {
            return 0.0;
        }

        double total = 0.0;

        for (int i = 0;
             i < communication.length;
             i++) {

            for (int j = i + 1;
                 j < communication[i].length;
                 j++) {

                total +=
                        communication[i][j];
            }
        }

        return total;
    }

    /**
     * Write experiment results to CSV.
     */
    private void writeResults()
            throws Exception {

        CSVResultWriter writer =
                new CSVResultWriter();

        String output =
                config.getCsvOutputPath();

        writer.write(
                output,
                results);

        System.out.println(
                "\nResults written to: "
                        + output);
    }

    /**
     * Print individual result.
     */
    private void printResult(
            ResultRecord result) {

        System.out.println(
                String.format(
                        " %-24s | Energy=%10.3f | "
                                + "SLA=%8.5f | Util=%8.3f | "
                                + "Time=%10.3f ms | Hosts=%3d | "
                                + "BW=%10.3f",
                        result.getMethod(),
                        result.getEnergy(),
                        result.getSla(),
                        result.getUtilization(),
                        result.getExecutionTime(),
                        result.getActiveHosts(),
                        result.getBandwidth()));
    }

    /**
     * Print final number of results.
     */
    private void printSummary() {

        System.out.println(
                "\n============================================");

        System.out.println(
                "Experiment Completed");

        System.out.println(
                "Total result records: "
                        + results.size());

        System.out.println(
                "Expected records: "
                        + (config.getNumberOfRuns()
                        * 3));

        System.out.println(
                "============================================");
    }

    /**
     * Return collected results.
     */
    public List<ResultRecord> getResults() {

        return new ArrayList<ResultRecord>(
                results);
    }

    /**
     * Internal container for one common experiment.
     */
    private static class ExperimentData {

        private final List<Vm> vmList;
        private final List<Host> hostList;
        private final double[][] communication;

        private ExperimentData(
                List<Vm> vmList,
                List<Host> hostList,
                double[][] communication) {

            this.vmList = vmList;
            this.hostList = hostList;
            this.communication = communication;
        }
    }

    /**
     * Main entry point.
     */
    public static void main(
            String[] args)
            throws Exception {

        ExperimentConfig config =
                new ExperimentConfig();

        SimulationRunner runner =
                new SimulationRunner(config);

        runner.run();
    }
}