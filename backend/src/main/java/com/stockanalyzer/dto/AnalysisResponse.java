package com.stockanalyzer.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AnalysisResponse {

    private Long uploadId;
    private String fileName;
    private String uploadSource;
    private LocalDateTime uploadedAt;
    private String uploadedBy;
    private BigDecimal highestPrice;
    private BigDecimal lowestPrice;
    private BigDecimal averagePrice;
    private BigDecimal largestSwing;
    private int highPriceIndex;
    private int lowPriceIndex;
    private String highPriceTime;
    private String lowPriceTime;
    private String feedStatus;
    private List<TickResponse> ticks;

    public Long getUploadId() {
        return uploadId;
    }

    public void setUploadId(Long uploadId) {
        this.uploadId = uploadId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getUploadSource() {
        return uploadSource;
    }

    public void setUploadSource(String uploadSource) {
        this.uploadSource = uploadSource;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public String getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(String uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public BigDecimal getHighestPrice() {
        return highestPrice;
    }

    public void setHighestPrice(BigDecimal highestPrice) {
        this.highestPrice = highestPrice;
    }

    public BigDecimal getLowestPrice() {
        return lowestPrice;
    }

    public void setLowestPrice(BigDecimal lowestPrice) {
        this.lowestPrice = lowestPrice;
    }

    public BigDecimal getAveragePrice() {
        return averagePrice;
    }

    public void setAveragePrice(BigDecimal averagePrice) {
        this.averagePrice = averagePrice;
    }

    public BigDecimal getLargestSwing() {
        return largestSwing;
    }

    public void setLargestSwing(BigDecimal largestSwing) {
        this.largestSwing = largestSwing;
    }

    public int getHighPriceIndex() {
        return highPriceIndex;
    }

    public void setHighPriceIndex(int highPriceIndex) {
        this.highPriceIndex = highPriceIndex;
    }

    public int getLowPriceIndex() {
        return lowPriceIndex;
    }

    public void setLowPriceIndex(int lowPriceIndex) {
        this.lowPriceIndex = lowPriceIndex;
    }

    public String getHighPriceTime() {
        return highPriceTime;
    }

    public void setHighPriceTime(String highPriceTime) {
        this.highPriceTime = highPriceTime;
    }

    public String getLowPriceTime() {
        return lowPriceTime;
    }

    public void setLowPriceTime(String lowPriceTime) {
        this.lowPriceTime = lowPriceTime;
    }

    public String getFeedStatus() {
        return feedStatus;
    }

    public void setFeedStatus(String feedStatus) {
        this.feedStatus = feedStatus;
    }

    public List<TickResponse> getTicks() {
        return ticks;
    }

    public void setTicks(List<TickResponse> ticks) {
        this.ticks = ticks;
    }
}
