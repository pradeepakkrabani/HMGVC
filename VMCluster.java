/*keep it in path = cloudsim/src/org/cloudbus/cloudsim/hybridvmca/clustering/VMCluster.java*/
package org.cloudbus.cloudsim.hybridvmca.clustering;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * VMCluster.java
 *
 * Represents a communication-aware VM cluster used by
 * MFF-VMCA, GA-VMCA and Hybrid MFF-GA-VMCA.
 *
 * Author : Your Name
 * Version: 1.0
 */
public class VMCluster {

    private int clusterId;

    private List<Vm> vmList;

    private double communicationCost;

    public VMCluster(int clusterId) {
        this.clusterId = clusterId;
        this.vmList = new ArrayList<>();
        this.communicationCost = 0.0;
    }

    /**
     * Add VM to cluster
     */
    public void addVm(Vm vm) {
        vmList.add(vm);
    }

    /**
     * Remove VM
     */
    public void removeVm(Vm vm) {
        vmList.remove(vm);
    }

    /**
     * Return VM list
     */
    public List<Vm> getVmList() {
        return vmList;
    }

    /**
     * Cluster ID
     */
    public int getClusterId() {
        return clusterId;
    }

    /**
     * Number of VMs
     */
    public int size() {
        return vmList.size();
    }

    /**
     * Total CPU demand
     */
    public double getCpuDemand() {

        double cpu = 0;

        for (Vm vm : vmList)
            cpu += vm.getMips();

        return cpu;
    }

    /**
     * Total RAM
     */
    public double getRamDemand() {

        double ram = 0;

        for (Vm vm : vmList)
            ram += vm.getRam();

        return ram;
    }

    /**
     * Total Bandwidth
     */
    public double getBandwidthDemand() {

        double bw = 0;

        for (Vm vm : vmList)
            bw += vm.getBw();

        return bw;
    }

    /**
     * Total Storage
     */
    public double getStorageDemand() {

        double storage = 0;

        for (Vm vm : vmList)
            storage += vm.getSize();

        return storage;
    }

    /**
     * Set communication cost
     */
    public void setCommunicationCost(double cost) {
        this.communicationCost = cost;
    }

    /**
     * Get communication cost
     */
    public double getCommunicationCost() {
        return communicationCost;
    }

    /**
     * Average CPU utilization
     */
    public double getAverageCpu() {

        if (vmList.isEmpty())
            return 0;

        return getCpuDemand() / vmList.size();
    }

    /**
     * Check whether cluster fits host
     */
    public boolean canFit(Host host) {

        return host.getRamProvisioner().getAvailableRam() >= getRamDemand()
                && host.getBwProvisioner().getAvailableBw() >= getBandwidthDemand()
                && host.getStorage() >= getStorageDemand();
    }

    /**
     * Merge another cluster
     */
    public void merge(VMCluster cluster) {

        vmList.addAll(cluster.getVmList());

        communicationCost += cluster.communicationCost;
    }

    /**
     * Sort VMs by CPU demand
     */
    public void sortByCpu() {

        Collections.sort(vmList, Comparator.comparingDouble(Vm::getMips).reversed());
    }

    /**
     * Sort by RAM
     */
    public void sortByRam() {

        Collections.sort(vmList, Comparator.comparingInt(Vm::getRam).reversed());
    }

    /**
     * Calculate simple cluster fitness
     */
    public double getFitness() {

        return (0.4 * getCpuDemand())
                + (0.3 * getRamDemand())
                + (0.2 * communicationCost)
                + (0.1 * size());
    }

    @Override
    public String toString() {

        return "Cluster " + clusterId +
                " [VMs=" + vmList.size() +
                ", CPU=" + getCpuDemand() +
                ", RAM=" + getRamDemand() +
                ", BW=" + getBandwidthDemand() +
                ", Comm=" + communicationCost +
                "]";
    }

}