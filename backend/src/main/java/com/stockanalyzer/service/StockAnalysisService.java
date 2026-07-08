package com.stockanalyzer.service;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import com.stockanalyzer.dao.StockUploadDao;
import com.stockanalyzer.dao.UserDao;
import com.stockanalyzer.dto.*;
import com.stockanalyzer.exception.BadRequestException;
import com.stockanalyzer.exception.ResourceNotFoundException;
import com.stockanalyzer.model.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class StockAnalysisService {

    private final StockUploadDao stockUploadDao;
    private final UserDao userDao;

    public StockAnalysisService(StockUploadDao stockUploadDao, UserDao userDao) {
        this.stockUploadDao = stockUploadDao;
        this.userDao = userDao;
    }

    @Transactional
    public AnalysisResponse analyzeCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("CSV file is required");
        }

        List<TickData> tickDataList = parseCsv(file);
        return saveAndAnalyze(tickDataList, file.getOriginalFilename(), "CSV");
    }

    @Transactional
    public AnalysisResponse analyzeManual(ManualUploadRequest request) {
        List<TickData> tickDataList = new ArrayList<>();
        for (ManualTickRequest tick : request.getTicks()) {
            tickDataList.add(new TickData(tick.getTime(), tick.getPrice()));
        }
        return saveAndAnalyze(tickDataList, "manual-entry", "MANUAL");
    }

    @Transactional(readOnly = true)
    public AnalysisResponse getAnalysisById(Long uploadId, boolean isAdmin) {
        StockUpload upload = stockUploadDao.findByIdWithDetails(uploadId)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis not found"));

        User currentUser = getCurrentUser();
        if (!isAdmin && !upload.getUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Access denied to this analysis");
        }

        return toAnalysisResponse(upload);
    }

    @Transactional(readOnly = true)
    public List<UploadHistoryResponse> getHistory(boolean isAdmin) {
        User currentUser = getCurrentUser();
        List<StockUpload> uploads = isAdmin
                ? stockUploadDao.findAllWithDetails()
                : stockUploadDao.findByUserIdWithDetails(currentUser.getId());

        List<UploadHistoryResponse> history = new ArrayList<>();
        for (StockUpload upload : uploads) {
            history.add(toHistoryResponse(upload));
        }
        return history;
    }

    private AnalysisResponse saveAndAnalyze(List<TickData> tickDataList, String fileName, String source) {
        if (tickDataList.isEmpty()) {
            throw new BadRequestException("No valid tick data found");
        }

        User user = getCurrentUser();
        AnalysisMetrics metrics = calculateMetrics(tickDataList);

        StockUpload upload = new StockUpload();
        upload.setUser(user);
        upload.setFileName(fileName);
        upload.setUploadSource(source);

        List<StockTick> ticks = new ArrayList<>();
        for (int i = 0; i < tickDataList.size(); i++) {
            TickData data = tickDataList.get(i);
            ticks.add(new StockTick(null, i, data.getTime(), data.getPrice()));
        }
        upload.setTicks(ticks);

        AnalysisResult result = new AnalysisResult();
        result.setHighestPrice(metrics.getHighestPrice());
        result.setLowestPrice(metrics.getLowestPrice());
        result.setAveragePrice(metrics.getAveragePrice());
        result.setLargestSwing(metrics.getLargestSwing());
        result.setHighPriceIndex(metrics.getHighPriceIndex());
        result.setLowPriceIndex(metrics.getLowPriceIndex());
        result.setHighPriceTime(tickDataList.get(metrics.getHighPriceIndex()).getTime());
        result.setLowPriceTime(tickDataList.get(metrics.getLowPriceIndex()).getTime());
        result.setFeedStatus(metrics.getFeedStatus());
        upload.setAnalysisResult(result);

        StockUpload saved = stockUploadDao.save(upload);
        return toAnalysisResponse(saved);
    }

    private List<TickData> parseCsv(MultipartFile file) {
        try (CSVReader reader = new CSVReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            List<String[]> rows = reader.readAll();
            if (rows.isEmpty()) {
                throw new BadRequestException("CSV file is empty");
            }

            int startIndex = 0;
            String[] header = rows.get(0);
            if (header.length >= 2 && !isNumeric(header[1])) {
                startIndex = 1;
            }

            List<TickData> ticks = new ArrayList<>();
            for (int i = startIndex; i < rows.size(); i++) {
                String[] row = rows.get(i);
                if (row.length < 2) {
                    continue;
                }
                String time = row[0].trim();
                String priceStr = row[1].trim();
                if (time.isEmpty() || priceStr.isEmpty()) {
                    continue;
                }
                try {
                    BigDecimal price = new BigDecimal(priceStr);
                    ticks.add(new TickData(time, price));
                } catch (NumberFormatException e) {
                    throw new BadRequestException("Invalid price at row " + (i + 1) + ": " + priceStr);
                }
            }
            return ticks;
        } catch (IOException | CsvException e) {
            throw new BadRequestException("Failed to parse CSV: " + e.getMessage());
        }
    }

    private boolean isNumeric(String value) {
        try {
            new BigDecimal(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private AnalysisMetrics calculateMetrics(List<TickData> ticks) {
        BigDecimal highest = ticks.get(0).getPrice();
        BigDecimal lowest = ticks.get(0).getPrice();
        int highIndex = 0;
        int lowIndex = 0;
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal largestSwing = BigDecimal.ZERO;
        boolean allSame = true;
        BigDecimal firstPrice = ticks.get(0).getPrice();

        for (int i = 0; i < ticks.size(); i++) {
            BigDecimal price = ticks.get(i).getPrice();
            sum = sum.add(price);

            if (price.compareTo(highest) > 0) {
                highest = price;
                highIndex = i;
            }
            if (price.compareTo(lowest) < 0) {
                lowest = price;
                lowIndex = i;
            }
            if (price.compareTo(firstPrice) != 0) {
                allSame = false;
            }
            if (i > 0) {
                BigDecimal swing = ticks.get(i).getPrice().subtract(ticks.get(i - 1).getPrice()).abs();
                if (swing.compareTo(largestSwing) > 0) {
                    largestSwing = swing;
                }
            }
        }

        BigDecimal average = sum.divide(BigDecimal.valueOf(ticks.size()), 2, RoundingMode.HALF_UP);
        String feedStatus = allSame ? "Stale Feed Detected" : "Normal Feed";

        return new AnalysisMetrics(highest, lowest, average, largestSwing, highIndex, lowIndex, feedStatus);
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userDao.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("Authenticated user not found"));
    }

    private AnalysisResponse toAnalysisResponse(StockUpload upload) {
        AnalysisResult result = upload.getAnalysisResult();

        List<TickResponse> ticks = new ArrayList<>();
        for (StockTick t : upload.getTicks()) {
            ticks.add(new TickResponse(t.getTickIndex(), t.getTimeLabel(), t.getPrice()));
        }

        AnalysisResponse response = new AnalysisResponse();
        response.setUploadId(upload.getId());
        response.setFileName(upload.getFileName());
        response.setUploadSource(upload.getUploadSource());
        response.setUploadedAt(upload.getUploadedAt());
        response.setUploadedBy(upload.getUser().getUsername());
        response.setHighestPrice(result.getHighestPrice());
        response.setLowestPrice(result.getLowestPrice());
        response.setAveragePrice(result.getAveragePrice());
        response.setLargestSwing(result.getLargestSwing());
        response.setHighPriceIndex(result.getHighPriceIndex());
        response.setLowPriceIndex(result.getLowPriceIndex());
        response.setHighPriceTime(result.getHighPriceTime());
        response.setLowPriceTime(result.getLowPriceTime());
        response.setFeedStatus(result.getFeedStatus());
        response.setTicks(ticks);
        return response;
    }

    private UploadHistoryResponse toHistoryResponse(StockUpload upload) {
        AnalysisResult result = upload.getAnalysisResult();

        UploadHistoryResponse response = new UploadHistoryResponse();
        response.setUploadId(upload.getId());
        response.setFileName(upload.getFileName());
        response.setUploadSource(upload.getUploadSource());
        response.setUploadedAt(upload.getUploadedAt());
        response.setUploadedBy(upload.getUser().getUsername());
        response.setHighestPrice(result.getHighestPrice());
        response.setLowestPrice(result.getLowestPrice());
        response.setAveragePrice(result.getAveragePrice());
        response.setFeedStatus(result.getFeedStatus());
        return response;
    }

    private static class TickData {
        private final String time;
        private final BigDecimal price;

        TickData(String time, BigDecimal price) {
            this.time = time;
            this.price = price;
        }

        String getTime() {
            return time;
        }

        BigDecimal getPrice() {
            return price;
        }
    }

    private static class AnalysisMetrics {
        private final BigDecimal highestPrice;
        private final BigDecimal lowestPrice;
        private final BigDecimal averagePrice;
        private final BigDecimal largestSwing;
        private final int highPriceIndex;
        private final int lowPriceIndex;
        private final String feedStatus;

        AnalysisMetrics(BigDecimal highestPrice, BigDecimal lowestPrice, BigDecimal averagePrice,
                        BigDecimal largestSwing, int highPriceIndex, int lowPriceIndex, String feedStatus) {
            this.highestPrice = highestPrice;
            this.lowestPrice = lowestPrice;
            this.averagePrice = averagePrice;
            this.largestSwing = largestSwing;
            this.highPriceIndex = highPriceIndex;
            this.lowPriceIndex = lowPriceIndex;
            this.feedStatus = feedStatus;
        }

        BigDecimal getHighestPrice() { return highestPrice; }
        BigDecimal getLowestPrice() { return lowestPrice; }
        BigDecimal getAveragePrice() { return averagePrice; }
        BigDecimal getLargestSwing() { return largestSwing; }
        int getHighPriceIndex() { return highPriceIndex; }
        int getLowPriceIndex() { return lowPriceIndex; }
        String getFeedStatus() { return feedStatus; }
    }
}
