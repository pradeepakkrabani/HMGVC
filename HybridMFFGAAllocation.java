/*
src/org/cloudbus/cloudsim/hybridvmca/allocation/
*/
package org.cloudbus.cloudsim.hybridvmca.allocation;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;
import org.cloudbus.cloudsim.hybridvmca.ga.Chromosome;
import org.cloudbus.cloudsim.hybridvmca.ga.GAOptimizer;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hybrid MFF-GA VM Allocation
 *
 * MFF-VMCA provides a fast initial feasible placement.
 * GA subsequently refines the MFF placement to improve
 * energy efficiency, SLA compliance, host utilization,
 * communication cost and active-host count.
 */
public class HybridMFFGAAllocation {

    private final MFFVMCAAllocationPolicy mffPolicy;
    private final GAOptimizer gaOptimizer;

    private Chromosome mffChromosome;
    private Chromosome optimizedChromosome;

    private int[] finalMapping;

    public HybridMFFGAAllocation(
            MFFVMCAAllocationPolicy mffPolicy,
            GAOptimizer gaOptimizer) {

        this.mffPolicy = mffPolicy;
        this.gaOptimizer = gaOptimizer;
    }

    /**
     * Execute complete Hybrid MFF-GA-VMCA optimization.
     */
    public int[] optimize(
            List<Vm> vmList,
            List<Host> hostList,
            double communicationCost) {

        /*
         * ----------------------------------------------------
         * STEP 1: Generate MFF-VMCA initial solution
         * ----------------------------------------------------
         */
        int[] mffMapping =
                generateMFFPlacement(vmList, hostList);

        /*
         * Convert MFF mapping into GA chromosome.
         */
        mffChromosome =
                new Chromosome(mffMapping);

        /*
         * ----------------------------------------------------
         * STEP 2: GA refinement
         * ----------------------------------------------------
         */
        optimizedChromosome =
                gaOptimizer.optimizeWithMFFSeed(
                        mffChromosome,
                        vmList,
                        hostList,
                        communicationCost);

        /*
         * ----------------------------------------------------
         * STEP 3: Decode chromosome
         * ----------------------------------------------------
         */
        finalMapping =
                optimizedChromosome.getGenes().clone();

        return finalMapping;
    }

    /**
     * Generate the initial MFF-VMCA placement.
     *
     * The policy attempts to place each VM on an already
     * active feasible host first. If no active host can
     * accommodate the VM, the first feasible host is used.
     */
    private int[] generateMFFPlacement(
            List<Vm> vmList,
            List<Host> hostList) {

        int[] mapping =
                new int[vmList.size()];

        Arrays.fill(mapping, -1);

        /*
         * Used MIPS on each host.
         */
        double[] usedMips =
                new double[hostList.size()];

        /*
         * Track active hosts.
         */
        boolean[] activeHost =
                new boolean[hostList.size()];

        /*
         * ----------------------------------------------------
         * MFF placement
         * ----------------------------------------------------
         */
        for (int vmIndex = 0;
             vmIndex < vmList.size();
             vmIndex++) {

            Vm vm =
                    vmList.get(vmIndex);

            boolean allocated = false;

            /*
             * First pass:
             * Search active hosts.
             */
            for (int hostIndex = 0;
                 hostIndex < hostList.size();
                 hostIndex++) {

                if (!activeHost[hostIndex]) {
                    continue;
                }

                Host host =
                        hostList.get(hostIndex);

                double capacity =
                        host.getTotalMips();

                if (usedMips[hostIndex]
                        + vm.getMips()
                        <= capacity) {

                    mapping[vmIndex] =
                            hostIndex;

                    usedMips[hostIndex] +=
                            vm.getMips();

                    allocated = true;
                    break;
                }
            }

            /*
             * Second pass:
             * Find a new feasible host.
             */
            if (!allocated) {

                for (int hostIndex = 0;
                     hostIndex < hostList.size();
                     hostIndex++) {

                    Host host =
                            hostList.get(hostIndex);

                    double capacity =
                            host.getTotalMips();

                    if (usedMips[hostIndex]
                            + vm.getMips()
                            <= capacity) {

                        mapping[vmIndex] =
                                hostIndex;

                        usedMips[hostIndex] +=
                                vm.getMips();

                        activeHost[hostIndex] =
                                true;

                        allocated = true;
                        break;
                    }
                }
            }

            /*
             * No feasible host.
             *
             * The GA will subsequently receive this
             * chromosome and the fitness/constraint
             * mechanism will penalize the placement.
             */
            if (!allocated) {
                mapping[vmIndex] = -1;
            }
        }

        return mapping;
    }

    /**
     * Return MFF initial chromosome.
     */
    public Chromosome getMFFChromosome() {
        return mffChromosome;
    }

    /**
     * Return optimized chromosome.
     */
    public Chromosome getOptimizedChromosome() {
        return optimizedChromosome;
    }

    /**
     * Return final VM-host mapping.
     */
    public int[] getFinalMapping() {

        if (finalMapping == null) {
            return null;
        }

        return finalMapping.clone();
    }

    /**
     * Get host assigned to a VM.
     */
    public int getHostForVm(int vmIndex) {

        if (finalMapping == null
                || vmIndex < 0
                || vmIndex >= finalMapping.length) {

            return -1;
        }

        return finalMapping[vmIndex];
    }

    /**
     * Return mapping in readable form.
     */
    public String mappingToString() {

        if (finalMapping == null) {
            return "No placement generated.";
        }

        StringBuilder builder =
                new StringBuilder();

        for (int i = 0;
             i < finalMapping.length;
             i++) {

            builder.append("VM_")
                    .append(i)
                    .append(" -> Host_")
                    .append(finalMapping[i]);

            if (i < finalMapping.length - 1) {
                builder.append(System.lineSeparator());
            }
        }

        return builder.toString();
    }
}