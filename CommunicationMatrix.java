/*cloudsim/src/org/cloudbus/cloudsim/hybridvmca/clustering/CommunicationMatrix.java*/
package org.cloudbus.cloudsim.hybridvmca.clustering;

import org.cloudbus.cloudsim.Vm;

import java.util.ArrayList;
import java.util.List;

/**
 * -------------------------------------------------------------------------
 * CommunicationMatrix.java
 * -------------------------------------------------------------------------
 * Builds the communication matrix between Virtual Machines and provides
 * utilities for communication-aware clustering.
 *
 * Used by:
 *  - MFF-VMCA
 *  - GA-VMCA
 *  - Hybrid MFF-GA-VMCA
 *
 * Author : Your Name
 * Version: 1.0
 * -------------------------------------------------------------------------
 */
public class CommunicationMatrix {

    private final List<Vm> vmList;
    private final double[][] matrix;

    /**
     * Constructor
     */
    public CommunicationMatrix(List<Vm> vmList) {

        this.vmList = vmList;
        this.matrix = new double[vmList.size()][vmList.size()];
    }

    /**
     * Initialize matrix
     */
    public void initialize() {

        for (int i = 0; i < vmList.size(); i++) {

            for (int j = 0; j < vmList.size(); j++) {

                matrix[i][j] = 0.0;
            }
        }
    }

    /**
     * Add communication traffic between two VMs.
     *
     * @param vm1 source VM index
     * @param vm2 destination VM index
     * @param traffic communication traffic
     */
    public void addTraffic(int vm1, int vm2, double traffic) {

        matrix[vm1][vm2] = traffic;
        matrix[vm2][vm1] = traffic;
    }

    /**
     * Return communication value.
     */
    public double getTraffic(int vm1, int vm2) {

        return matrix[vm1][vm2];
    }

    /**
     * Calculate total communication cost.
     */
    public double getTotalCommunicationCost() {

        double total = 0;

        for (int i = 0; i < matrix.length; i++) {

            for (int j = i + 1; j < matrix.length; j++) {

                total += matrix[i][j];
            }
        }

        return total;
    }

    /**
     * Communication affinity between two VMs.
     */
    public double affinity(int vm1, int vm2) {

        return matrix[vm1][vm2];
    }

    /**
     * Create VM clusters using communication threshold.
     *
     * Highly communicating VMs are grouped together.
     */
    public List<VMCluster> generateClusters(double threshold) {

        List<VMCluster> clusters = new ArrayList<>();

        boolean[] visited = new boolean[vmList.size()];

        int clusterId = 1;

        for (int i = 0; i < vmList.size(); i++) {

            if (visited[i])
                continue;

            VMCluster cluster = new VMCluster(clusterId++);

            cluster.addVm(vmList.get(i));

            visited[i] = true;

            double commCost = 0;

            for (int j = 0; j < vmList.size(); j++) {

                if (!visited[j] && matrix[i][j] >= threshold) {

                    cluster.addVm(vmList.get(j));

                    commCost += matrix[i][j];

                    visited[j] = true;
                }
            }

            cluster.setCommunicationCost(commCost);

            clusters.add(cluster);
        }

        return clusters;
    }

    /**
     * Print matrix.
     */
    public void printMatrix() {

        System.out.println("\nCommunication Matrix");

        for (int i = 0; i < matrix.length; i++) {

            for (int j = 0; j < matrix.length; j++) {

                System.out.printf("%8.2f", matrix[i][j]);
            }

            System.out.println();
        }
    }

    /**
     * Number of VMs.
     */
    public int size() {

        return vmList.size();
    }

    /**
     * Return communication matrix.
     */
    public double[][] getMatrix() {

        return matrix;
    }

    /**
     * Communication cost of a cluster.
     */
    public double clusterCommunicationCost(VMCluster cluster) {

        double cost = 0;

        List<Vm> list = cluster.getVmList();

        for (int i = 0; i < list.size(); i++) {

            for (int j = i + 1; j < list.size(); j++) {

                int x = vmList.indexOf(list.get(i));

                int y = vmList.indexOf(list.get(j));

                cost += matrix[x][y];
            }
        }

        return cost;
    }

}