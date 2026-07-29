/*
src/org/cloudbus/cloudsim/hybridvmca/evaluation/PlacementMetrics.java
*/

package org.cloudbus.cloudsim.hybridvmca.evaluation;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * -------------------------------------------------------------------------
 * PlacementMetrics.java
 * -------------------------------------------------------------------------
 * Calculates the performance metrics used for evaluating:
 *
 * 1. MFF-VMCA
 * 2. GA-VMCA
 * 3. Hybrid MFF-GA-VMCA
 *
 * Metrics:
 *   - Energy
 *   - SLA violation
 *   - Resource utilization
 *   - Active host count
 *   - Bandwidth / communication cost
 *
 * Execution time is measured externally using System.nanoTime()
 * because it represents the actual algorithm execution overhead.
 * -------------------------------------------------------------------------
 */
public class PlacementMetrics {

    /**
     * Calculate the number of active hosts.
     *
     * @param mapping VM-to-host mapping
     * @return number of hosts containing at least one VM
     */
    public static int calculateActiveHosts(int[] mapping) {

        if (mapping == null) {
            return 0;
        }

        Set<Integer> activeHosts =
                new HashSet<Integer>();

        for (int host : mapping) {

            if (host >= 0) {
                activeHosts.add(host);
            }
        }

        return activeHosts.size();
    }

    /**
     * Calculate total VM CPU utilization relative to
     * total available host CPU capacity.
     *
     * Utilization (%) =
     *
     *       Total VM MIPS
     * ------------------------ x 100
     *       Total Host MIPS
     *
     * @param hostList CloudSim hosts
     * @param vmList CloudSim VMs
     * @return utilization percentage
     */
    public static double calculateUtilization(
            List<? extends Host> hostList,
            List<Vm> vmList) {

        if (hostList == null
                || hostList.isEmpty()) {

            return 0.0;
        }

        double totalHostMips = 0.0;
        double totalVmMips = 0.0;

        for (Host host : hostList) {

            totalHostMips +=
                    Math.max(0.0, host.getTotalMips());
        }

        for (Vm vm : vmList) {

            totalVmMips +=
                    Math.max(0.0, vm.getMips());
        }

        if (totalHostMips <= 0.0) {
            return 0.0;
        }

        return
                (totalVmMips / totalHostMips) * 100.0;
    }

    /**
     * Calculate utilization based on a particular
     * VM-host mapping.
     *
     * This version accounts for only the hosts activated
     * by the placement.
     */
    public static double calculatePlacementUtilization(
            List<? extends Host> hostList,
            List<Vm> vmList,
            int[] mapping) {

        if (hostList == null
                || vmList == null
                || mapping == null) {

            return 0.0;
        }

        double totalCapacity = 0.0;
        double totalDemand = 0.0;

        Set<Integer> activeHosts =
                new HashSet<Integer>();

        for (int host : mapping) {

            if (host >= 0) {
                activeHosts.add(host);
            }
        }

        for (Integer hostIndex : activeHosts) {

            if (hostIndex >= 0
                    && hostIndex < hostList.size()) {

                totalCapacity +=
                        hostList.get(hostIndex)
                                .getTotalMips();
            }
        }

        for (Vm vm : vmList) {

            totalDemand +=
                    Math.max(0.0, vm.getMips());
        }

        if (totalCapacity <= 0.0) {
            return 0.0;
        }

        return
                (totalDemand / totalCapacity) * 100.0;
    }

    /**
     * Calculate SLA violation caused by CPU overload.
     *
     * The method compares aggregate VM CPU demand on each
     * host against its available MIPS capacity.
     *
     * @return normalized SLA violation
     */
    public static double calculateSLAViolation(
            List<? extends Host> hostList,
            List<Vm> vmList,
            int[] mapping) {

        if (hostList == null
                || vmList == null
                || mapping == null) {

            return 0.0;
        }

        double[] hostDemand =
                new double[hostList.size()];

        /*
         * Aggregate VM CPU demand per host.
         */
        for (int i = 0;
             i < vmList.size() && i < mapping.length;
             i++) {

            int hostIndex =
                    mapping[i];

            if (hostIndex >= 0
                    && hostIndex < hostList.size()) {

                hostDemand[hostIndex] +=
                        Math.max(0.0,
                                vmList.get(i).getMips());
            }
        }

        double totalViolation = 0.0;
        double totalDemand = 0.0;

        for (int i = 0;
             i < hostList.size();
             i++) {

            double capacity =
                    Math.max(
                            1.0,
                            hostList.get(i)
                                    .getTotalMips());

            totalDemand +=
                    hostDemand[i];

            if (hostDemand[i] > capacity) {

                totalViolation +=
                        hostDemand[i] - capacity;
            }
        }

        if (totalDemand <= 0.0) {
            return 0.0;
        }

        /*
         * Return normalized SLA violation.
         */
        return
                totalViolation / totalDemand;
    }

    /**
     * Calculate communication / bandwidth cost.
     *
     * If two communicating VMs are placed on different
     * hosts, their communication affinity contributes to
     * the network cost.
     *
     * @param communication communication matrix
     * @param mapping VM-host mapping
     * @return communication cost
     */
    public static double calculateBandwidthCost(
            double[][] communication,
            int[] mapping) {

        if (communication == null
                || mapping == null) {

            return 0.0;
        }

        double bandwidthCost = 0.0;

        int vmCount =
                Math.min(
                        communication.length,
                        mapping.length);

        for (int i = 0;
             i < vmCount;
             i++) {

            for (int j = i + 1;
                 j < vmCount;
                 j++) {

                /*
                 * Communication between VMs placed
                 * on different hosts generates network
                 * communication cost.
                 */
                if (mapping[i] != mapping[j]) {

                    bandwidthCost +=
                            communication[i][j];
                }
            }
        }

        return bandwidthCost;
    }

    /**
     * Alias for bandwidth cost.
     *
     * Useful when the paper refers to this metric
     * as communication cost.
     */
    public static double calculateCommunicationCost(
            double[][] communication,
            int[] mapping) {

        return calculateBandwidthCost(
                communication,
                mapping);
    }

    /**
     * Estimate energy consumption using a simple
     * active-host and utilization-based model.
     *
     * Energy =
     *
     *   BasePower x ActiveHosts
     *       +
     *   DynamicPower x Utilization
     *
     * This is a normalized evaluation metric. For
     * CloudSim experiments using an actual PowerModel,
     * the simulation-level energy measurement should
     * be used instead.
     */
    public static double calculateEnergy(
            List<? extends Host> hostList,
            List<Vm> vmList,
            int[] mapping) {

        if (hostList == null
                || vmList == null
                || mapping == null) {

            return 0.0;
        }

        int activeHosts =
                calculateActiveHosts(mapping);

        double utilization =
                calculatePlacementUtilization(
                        hostList,
                        vmList,
                        mapping);

        /*
         * Normalized energy model.
         *
         * Base component represents the static power
         * required to keep active hosts running.
         *
         * Dynamic component represents workload-related
         * power consumption.
         */
        final double BASE_POWER = 100.0;
        final double DYNAMIC_POWER = 100.0;

        double energy =
                activeHosts * BASE_POWER
                        +
                (utilization / 100.0)
                        * DYNAMIC_POWER
                        * activeHosts;

        return energy;
    }

    /**
     * Calculate all metrics for a placement.
     */
    public static MetricsResult evaluate(
            List<? extends Host> hostList,
            List<Vm> vmList,
            int[] mapping,
            double[][] communication) {

        int activeHosts =
                calculateActiveHosts(mapping);

        double utilization =
                calculatePlacementUtilization(
                        hostList,
                        vmList,
                        mapping);

        double sla =
                calculateSLAViolation(
                        hostList,
                        vmList,
                        mapping);

        double energy =
                calculateEnergy(
                        hostList,
                        vmList,
                        mapping);

        double bandwidth =
                calculateBandwidthCost(
                        communication,
                        mapping);

        return new MetricsResult(
                energy,
                sla,
                utilization,
                activeHosts,
                bandwidth);
    }

    /**
     * ---------------------------------------------------------
     * Container for all placement metrics.
     * ---------------------------------------------------------
     */
    public static class MetricsResult {

        private final double energy;
        private final double sla;
        private final double utilization;
        private final int activeHosts;
        private final double bandwidth;

        public MetricsResult(
                double energy,
                double sla,
                double utilization,
                int activeHosts,
                double bandwidth) {

            this.energy = energy;
            this.sla = sla;
            this.utilization = utilization;
            this.activeHosts = activeHosts;
            this.bandwidth = bandwidth;
        }

        public double getEnergy() {
            return energy;
        }

        public double getSla() {
            return sla;
        }

        public double getUtilization() {
            return utilization;
        }

        public int getActiveHosts() {
            return activeHosts;
        }

        public double getBandwidth() {
            return bandwidth;
        }

        @Override
        public String toString() {

            return
                    "Energy=" + energy
                    + ", SLA=" + sla
                    + ", Utilization=" + utilization
                    + ", ActiveHosts=" + activeHosts
                    + ", Bandwidth=" + bandwidth;
        }
    }
}