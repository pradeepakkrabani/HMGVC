/*
cloudsim/src/org/cloudbus/cloudsim/hybridvmca/allocation/
MFFVMCAAllocationPolicy.java
*/
package org.cloudbus.cloudsim.hybridvmca.allocation;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;
import org.cloudbus.cloudsim.VmAllocationPolicy;

import org.cloudbus.cloudsim.hybridvmca.clustering.VMCluster;
import org.cloudbus.cloudsim.hybridvmca.clustering.CommunicationMatrix;
import org.cloudbus.cloudsim.hybridvmca.workload.WorkloadPredictor;

import java.util.*;

/**
 * -------------------------------------------------------------------------
 * MFFVMCAAllocationPolicy
 * -------------------------------------------------------------------------
 * Modified First-Fit VM Clustering Algorithm
 *
 * Features
 * --------
 * ✔ Workload-aware placement
 * ✔ Communication-aware clustering
 * ✔ Energy-aware host selection
 * ✔ SLA-aware allocation
 * ✔ Active host minimization
 * ✔ Resource-aware placement
 *
 * Time Complexity
 * ---------------
 * O(N² + NM)
 *
 * where
 * N = Number of VMs
 * M = Number of Hosts
 *
 * -------------------------------------------------------------------------
 */
public class MFFVMCAAllocationPolicy extends VmAllocationPolicy {

    /**
     * Communication matrix
     */
    private CommunicationMatrix communicationMatrix;

    /**
     * Workload predictor
     */
    private WorkloadPredictor predictor;

    /**
     * VM clusters
     */
    private List<VMCluster> clusters;

    /**
     * VM → Host mapping
     */
    private final Map<Vm, Host> vmTable;

    /**
     * Used host list
     */
    private final Set<Host> activeHosts;

    /**
     * Constructor
     */
    public MFFVMCAAllocationPolicy(List<? extends Host> hostList) {

        super(hostList);

        this.vmTable = new HashMap<>();

        this.activeHosts = new HashSet<>();

        this.clusters = new ArrayList<>();

        this.predictor = new WorkloadPredictor();
    }

    /**
     * ---------------------------------------------------------
     * Initialize Communication Matrix
     * ---------------------------------------------------------
     */
    public void initializeCommunication(List<Vm> vmList) {

        communicationMatrix = new CommunicationMatrix(vmList);

        communicationMatrix.initialize();
    }

    /**
     * ---------------------------------------------------------
     * Build VM Clusters
     * ---------------------------------------------------------
     */
    public void buildClusters(double threshold) {

        clusters =
                communicationMatrix.generateClusters(threshold);

        Collections.sort(
                clusters,
                Comparator.comparingDouble(
                        VMCluster::getFitness).reversed());
    }

    /**
     * Return clusters
     */
    public List<VMCluster> getClusters() {

        return clusters;
    }