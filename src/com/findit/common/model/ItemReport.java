package com.findit.common.model;

/**
 * Shared representation of a lost or found item report.
 */
public class ItemReport {

    private final int id;
    private final int userId;
    private final String reporterName;
    private final String itemName;
    private final String description;
    private final String category;
    private final String location;
    private final String dateLostOrFound;
    private final String status;
    private final String createdAt;

    public ItemReport(
            int id,
            int userId,
            String reporterName,
            String itemName,
            String description,
            String category,
            String location,
            String dateLostOrFound,
            String status,
            String createdAt) {
        this.id = id;
        this.userId = userId;
        this.reporterName = reporterName;
        this.itemName = itemName;
        this.description = description;
        this.category = category;
        this.location = location;
        this.dateLostOrFound = dateLostOrFound;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getReporterName() {
        return reporterName;
    }

    public String getItemName() {
        return itemName;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getLocation() {
        return location;
    }

    public String getDateLostOrFound() {
        return dateLostOrFound;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
