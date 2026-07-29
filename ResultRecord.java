/*
src/org/cloudbus/cloudsim/hybridvmca/results/ResultRecord.java
*/

package org.cloudbus.cloudsim.hybridvmca.results;

/**
 * Stores the performance results of one experimental run
 * for one VM placement method.
 *
 * Metrics:
 *  - Run_ID
 *  - Method
 *  - Energy
 *  - SLA
 *  - Utilization
 *  - Execution_Time
 *  - Active_Hosts
 *  - Bandwidth
 */
public class ResultRecord {

    private final int runId;
    private final String method;

    private final double energy;
    private final double sla;
    private final double utilization;
    private final double executionTime;

    private final int activeHosts;
    private final double bandwidth;

    public ResultRecord(
            int runId,
            String method,
            double energy,
            double sla,
            double utilization,
            double executionTime,
            int activeHosts,
            double bandwidth) {

        this.runId = runId;
        this.method = method;
        this.energy = energy;
        this.sla = sla;
        this.utilization = utilization;
        this.executionTime = executionTime;
        this.activeHosts = activeHosts;
        this.bandwidth = bandwidth;
    }

    public int getRunId() {
        return runId;
    }

    public String getMethod() {
        return method;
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

    public double getExecutionTime() {
        return executionTime;
    }

    public int getActiveHosts() {
        return activeHosts;
    }

    public double getBandwidth() {
        return bandwidth;
    }

    /**
     * CSV representation.
     */
    public String toCSV() {

        return runId + ","
                + method + ","
                + String.format("%.6f", energy) + ","
                + String.format("%.6f", sla) + ","
                + String.format("%.6f", utilization) + ","
                + String.format("%.6f", executionTime) + ","
                + activeHosts + ","
                + String.format("%.6f", bandwidth);
    }

    @Override
    public String toString() {

        return "ResultRecord{" +
                "runId=" + runId +
                ", method='" + method + '\'' +
                ", energy=" + energy +
                ", sla=" + sla +
                ", utilization=" + utilization +
                ", executionTime=" + executionTime +
                ", activeHosts=" + activeHosts +
                ", bandwidth=" + bandwidth +
                '}';
    }
}