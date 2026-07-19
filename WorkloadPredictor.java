/*cloudsim/src/org/cloudbus/cloudsim/hybridvmca/workload/WorkloadPredictor.java*/

package org.cloudbus.cloudsim.hybridvmca.workload;

import org.cloudbus.cloudsim.Vm;

import java.util.*;

/**
 * -------------------------------------------------------------------------
 * WorkloadPredictor.java
 * -------------------------------------------------------------------------
 * Predicts future workload of VMs using Moving Average and
 * Exponential Smoothing.
 *
 * This predictor is used before VM clustering and placement.
 *
 * Used by
 *   - MFF-VMCA
 *   - GA-VMCA
 *   - Hybrid MFF-GA-VMCA
 *
 * Author : Your Name
 * -------------------------------------------------------------------------
 */

public class WorkloadPredictor {

    /**
     * Historical CPU utilization of each VM
     */
    private final Map<Integer, List<Double>> cpuHistory;

    /**
     * Historical RAM utilization
     */
    private final Map<Integer, List<Double>> ramHistory;

    /**
     * Historical Bandwidth utilization
     */
    private final Map<Integer, List<Double>> bwHistory;

    /**
     * Smoothing factor
     */
    private static final double ALPHA = 0.30;

    public WorkloadPredictor() {

        cpuHistory = new HashMap<>();
        ramHistory = new HashMap<>();
        bwHistory = new HashMap<>();
    }

    /**
     * Store utilization values.
     */
    public void updateHistory(Vm vm,
                              double cpu,
                              double ram,
                              double bw) {

        cpuHistory.computeIfAbsent(vm.getId(), k -> new ArrayList<>()).add(cpu);

        ramHistory.computeIfAbsent(vm.getId(), k -> new ArrayList<>()).add(ram);

        bwHistory.computeIfAbsent(vm.getId(), k -> new ArrayList<>()).add(bw);
    }

    /**
     * Moving Average CPU prediction.
     */
    public double predictCpu(Vm vm) {

        List<Double> history = cpuHistory.get(vm.getId());

        if (history == null || history.isEmpty())
            return vm.getMips();

        double sum = 0;

        for (double value : history)
            sum += value;

        return sum / history.size();
    }

    /**
     * Moving Average RAM prediction.
     */
    public double predictRam(Vm vm) {

        List<Double> history = ramHistory.get(vm.getId());

        if (history == null || history.isEmpty())
            return vm.getRam();

        double sum = 0;

        for (double value : history)
            sum += value;

        return sum / history.size();
    }

    /**
     * Moving Average Bandwidth prediction.
     */
    public double predictBandwidth(Vm vm) {

        List<Double> history = bwHistory.get(vm.getId());

        if (history == null || history.isEmpty())
            return vm.getBw();

        double sum = 0;

        for (double value : history)
            sum += value;

        return sum / history.size();
    }

    /**
     * Exponential Smoothing.
     */
    public double exponentialPrediction(List<Double> history) {

        if (history == null || history.isEmpty())
            return 0;

        double prediction = history.get(0);

        for (int i = 1; i < history.size(); i++) {

            prediction =
                    ALPHA * history.get(i)
                    + (1 - ALPHA) * prediction;
        }

        return prediction;
    }

    /**
     * Predict CPU using exponential smoothing.
     */
    public double predictCpuES(Vm vm) {

        return exponentialPrediction(cpuHistory.get(vm.getId()));
    }

    /**
     * Predict RAM using exponential smoothing.
     */
    public double predictRamES(Vm vm) {

        return exponentialPrediction(ramHistory.get(vm.getId()));
    }

    /**
     * Predict BW using exponential smoothing.
     */
    public double predictBwES(Vm vm) {

        return exponentialPrediction(bwHistory.get(vm.getId()));
    }

    /**
     * Overall workload score.
     */
    public double workloadScore(Vm vm) {

        double cpu = predictCpu(vm);

        double ram = predictRam(vm);

        double bw = predictBandwidth(vm);

        return 0.5 * cpu
                + 0.3 * ram
                + 0.2 * bw;
    }

    /**
     * Sort VMs according to workload.
     */
    public List<Vm> sortByWorkload(List<Vm> vmList) {

        vmList.sort((v1, v2) ->
                Double.compare(
                        workloadScore(v2),
                        workloadScore(v1)));

        return vmList;
    }

    /**
     * Print workload prediction.
     */
    public void printPrediction(List<Vm> vmList) {

        System.out.println();

        System.out.println("Predicted VM Workload");

        for (Vm vm : vmList) {

            System.out.printf(
                    "VM %-4d CPU=%8.2f RAM=%8.2f BW=%8.2f Score=%8.2f%n",
                    vm.getId(),
                    predictCpu(vm),
                    predictRam(vm),
                    predictBandwidth(vm),
                    workloadScore(vm));
        }
    }

}