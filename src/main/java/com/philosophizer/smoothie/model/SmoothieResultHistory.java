package com.philosophizer.smoothie.model;

import com.philosophizer.smoothie.model.Smoothie.SmoothieResult;
import com.philosophizer.smoothie.model.Smoothie.SmoothieStatus;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;

@DynamoDbBean
public class SmoothieResultHistory {

    //@Generated(value = {})

    public String jobId;
    public String userId;
    public int jobSequence;
    private Instant timestamp;
    private long ttl;
    private String rawInput;
    private SmoothieStatus smoothieStatus;
    private KrogerItem krogerItem;
    private OpenFoodFactsItem offItem;

    public SmoothieResultHistory() {}

    @DynamoDbPartitionKey
    public String getJobId() {
        return jobId;
    }

    @DynamoDbSortKey
    public int getJobSequence() {
        return jobSequence;
    }

    public void setJobSequence(int jobSequence) {
        this.jobSequence = jobSequence;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }


    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public long getTtl() {
        return ttl;
    }

    public void setTtl(long ttl) {
        this.ttl = ttl;
    }

    public String getRawInput() {
        return rawInput;
    }

    public void setRawInput(String rawInput) {
        this.rawInput = rawInput;
    }

    public SmoothieStatus getSmoothieStatus() {
        return smoothieStatus;
    }

    public void setSmoothieStatus(SmoothieStatus smoothieStatus) {
        this.smoothieStatus = smoothieStatus;
    }

    public KrogerItem getKrogerItem() {
        return krogerItem;
    }

    public void setKrogerItem(KrogerItem krogerItem) {
        this.krogerItem = krogerItem;
    }

    public OpenFoodFactsItem getOffItem() {
        return offItem;
    }

    public void setOffItem(OpenFoodFactsItem offItem) {
        this.offItem = offItem;
    }

    public static SmoothieResultHistory from(String jobId, int sequence, Long userId, SmoothieStatus smoothieStatus, OpenFoodFactsItem offItem, KrogerItem krogerItem){
        SmoothieResultHistory smoothieResultHistory = new SmoothieResultHistory();
        smoothieResultHistory.setJobSequence(sequence);
        smoothieResultHistory.setJobId(jobId);
        smoothieResultHistory.setTtl(Instant.now().plus(Duration.ofDays(30)).getEpochSecond());
        smoothieResultHistory.setSmoothieStatus(smoothieStatus);
        smoothieResultHistory.setOffItem(offItem);
        smoothieResultHistory.setKrogerItem(krogerItem);
        smoothieResultHistory.setTimestamp(Instant.now());//defaults to GMT globally
        return smoothieResultHistory;

    }
}
