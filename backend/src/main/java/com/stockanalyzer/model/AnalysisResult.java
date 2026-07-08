package com.stockanalyzer.model;

import java.math.BigDecimal;

public class AnalysisResult {

    private Long id;
    private Long uploadId;
    private BigDecimal highestPrice;
    private BigDecimal lowestPrice;
    private BigDecimal averagePrice;
    private BigDecimal largestSwing;
    private int highPriceIndex;
    private int lowPriceIndex;
    private String highPriceTime;
    private String lowPriceTime;
    private String feedStatus;

    public AnalysisResult() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUploadId() {
        return uploadId;
    }

    public void setUploadId(Long uploadId) {
        this.uploadId = uploadId;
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
}
