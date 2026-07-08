package com.stockanalyzer.model;

import java.math.BigDecimal;

public class StockTick {

    private Long id;
    private Long uploadId;
    private int tickIndex;
    private String timeLabel;
    private BigDecimal price;

    public StockTick() {
    }

    public StockTick(Long uploadId, int tickIndex, String timeLabel, BigDecimal price) {
        this.uploadId = uploadId;
        this.tickIndex = tickIndex;
        this.timeLabel = timeLabel;
        this.price = price;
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

    public int getTickIndex() {
        return tickIndex;
    }

    public void setTickIndex(int tickIndex) {
        this.tickIndex = tickIndex;
    }

    public String getTimeLabel() {
        return timeLabel;
    }

    public void setTimeLabel(String timeLabel) {
        this.timeLabel = timeLabel;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
