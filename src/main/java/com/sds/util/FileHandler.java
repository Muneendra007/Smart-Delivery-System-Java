package com.sds.util;

import com.sds.model.Package;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class FileHandler {

    public static void generateInvoice(Package pkg) {
        if (pkg == null || pkg.getTrackingId() == null) {
            return;
        }
        String safeTrackingId = pkg.getTrackingId().replaceAll("[^a-zA-Z0-9_-]", "_");
        String filename = "Invoice_" + safeTrackingId + ".txt";

        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(Paths.get(filename), StandardCharsets.UTF_8))) {
            writer.println("=========================================");
            writer.println("              TAX INVOICE                ");
            writer.println("=========================================");
            writer.println("Tracking ID: " + pkg.getTrackingId());
            writer.println("Description: " + nullSafe(pkg.getDescription()));
            writer.println("Weight: " + pkg.getWeight() + " kg");
            writer.println("From: " + nullSafe(pkg.getSourceCity()));
            writer.println("To: " + nullSafe(pkg.getDestinationCity()));
            writer.println("-----------------------------------------");
            writer.println("Total Cost: Rs." + (pkg.getDeliveryCost() != null ? pkg.getDeliveryCost() : "N/A"));
            writer.println("=========================================");
            LoggerUtil.info("Generated invoice: " + filename);
        } catch (IOException e) {
            LoggerUtil.error("Failed to generate invoice for " + pkg.getTrackingId(), e);
        }
    }

    public static void exportPackagesToCSV(List<Package> packages) {
        if (packages == null) {
            return;
        }
        String filename = "Packages_Report.csv";
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(Paths.get(filename), StandardCharsets.UTF_8))) {
            writer.println("Tracking ID,From,To,Weight,Cost,Status");
            for (Package p : packages) {
                writer.printf("%s,%s,%s,%.2f,%.2f,%s%n",
                        nullSafe(p.getTrackingId()),
                        nullSafe(p.getSourceCity()),
                        nullSafe(p.getDestinationCity()),
                        p.getWeight(),
                        (p.getDeliveryCost() != null ? p.getDeliveryCost() : 0.0),
                        nullSafe(p.getStatus()));
            }
            LoggerUtil.info("Exported " + packages.size() + " packages to CSV.");
        } catch (IOException e) {
            LoggerUtil.error("Failed to export packages.", e);
        }
    }

    private static String nullSafe(String value) {
        return value != null ? value : "";
    }
}
