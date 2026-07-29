/*
src/org/cloudbus/cloudsim/hybridvmca/results/CSVResultWriter.java*/

package org.cloudbus.cloudsim.hybridvmca.results;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Writes VM placement experiment results to CSV.
 *
 * CSV columns:
 *
 * Run_ID
 * Method
 * Energy
 * SLA
 * Utilization
 * Execution_Time
 * Active_Hosts
 * Bandwidth
 *
 * The generated CSV can be directly used for:
 * - aggregated results
 * - standard deviation calculation
 * - paired t-test
 * - Wilcoxon signed-rank test
 * - Python graphs
 * - LaTeX table generation
 */
public class CSVResultWriter {

    private static final String HEADER =
            "Run_ID,Method,Energy,SLA,Utilization,"
            + "Execution_Time,Active_Hosts,Bandwidth";

    /**
     * Write all experiment results to CSV.
     *
     * @param filename output CSV filename
     * @param records experiment results
     * @throws IOException if the file cannot be written
     */
    public void write(
            String filename,
            List<ResultRecord> records)
            throws IOException {

        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Output filename cannot be empty.");
        }

        File outputFile = new File(filename);

        File parentDirectory =
                outputFile.getParentFile();

        if (parentDirectory != null
                && !parentDirectory.exists()) {

            if (!parentDirectory.mkdirs()
                    && !parentDirectory.exists()) {

                throw new IOException(
                        "Unable to create output directory: "
                                + parentDirectory.getAbsolutePath());
            }
        }

        try (BufferedWriter writer =
                     new BufferedWriter(
                             new FileWriter(outputFile))) {

            writer.write(HEADER);
            writer.newLine();

            if (records == null) {
                return;
            }

            for (ResultRecord record : records) {

                if (record == null) {
                    continue;
                }

                writer.write(
                        formatRecord(record));

                writer.newLine();
            }
        }
    }

    /**
     * Append records to an existing CSV file.
     *
     * If the file does not exist, the header is automatically
     * created.
     */
    public void append(
            String filename,
            List<ResultRecord> records)
            throws IOException {

        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Output filename cannot be empty.");
        }

        File outputFile = new File(filename);

        File parentDirectory =
                outputFile.getParentFile();

        if (parentDirectory != null
                && !parentDirectory.exists()) {

            if (!parentDirectory.mkdirs()
                    && !parentDirectory.exists()) {

                throw new IOException(
                        "Unable to create output directory.");
            }
        }

        boolean writeHeader =
                !outputFile.exists()
                        || outputFile.length() == 0;

        try (BufferedWriter writer =
                     new BufferedWriter(
                             new FileWriter(
                                     outputFile,
                                     true))) {

            if (writeHeader) {
                writer.write(HEADER);
                writer.newLine();
            }

            if (records == null) {
                return;
            }

            for (ResultRecord record : records) {

                if (record == null) {
                    continue;
                }

                writer.write(
                        formatRecord(record));

                writer.newLine();
            }
        }
    }

    /**
     * Write a single result record.
     */
    public void writeRecord(
            String filename,
            ResultRecord record)
            throws IOException {

        if (record == null) {
            throw new IllegalArgumentException(
                    "Result record cannot be null.");
        }

        java.util.ArrayList<ResultRecord> records =
                new java.util.ArrayList<ResultRecord>();

        records.add(record);

        write(filename, records);
    }

    /**
     * Convert ResultRecord to CSV row.
     *
     * Locale.US is used so decimal separators remain
     * consistent across different machines.
     */
    private String formatRecord(
            ResultRecord record) {

        return String.format(
                Locale.US,
                "%d,%s,%.6f,%.6f,%.6f,%.6f,%d,%.6f",
                record.getRunId(),
                escapeCSV(record.getMethod()),
                record.getEnergy(),
                record.getSla(),
                record.getUtilization(),
                record.getExecutionTime(),
                record.getActiveHosts(),
                record.getBandwidth());
    }

    /**
     * Basic CSV escaping for method names.
     */
    private String escapeCSV(String value) {

        if (value == null) {
            return "";
        }

        if (value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r")) {

            return "\"" +
                    value.replace("\"", "\"\"") +
                    "\"";
        }

        return value;
    }

    /**
     * Return CSV header.
     */
    public static String getHeader() {
        return HEADER;
    }
}