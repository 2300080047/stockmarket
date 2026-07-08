package com.stockanalyzer.dto;

import java.math.BigDecimal;

public class TickResponse {

    private int index;
    private String time;
    private BigDecimal price;

    public TickResponse() {
    }

    public TickResponse(int index, String time, BigDecimal price) {
        this.index = index;
        this.time = time;
        this.price = price;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
