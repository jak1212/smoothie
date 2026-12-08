package com.philosophizer.smoothie.utils;

import java.time.Duration;
import java.time.Instant;

public class JobContext {
    private final String jobId;
    private final String userId;
    private final Instant deadline;
    private int consecutiveOffFailures = 0;

    public JobContext(String jobId, String userId, Duration budget) {
        this.jobId = jobId;
        this.userId = userId;
        this.deadline = Instant.now().plus(budget);
    }

    public String getJobId() {return jobId;}
    public String getUserId() {return userId;}
    public boolean expired() {return Instant.now().isAfter(deadline); }
    public boolean offTripped() { return consecutiveOffFailures >= 3;}
    public void offSucceeded() {consecutiveOffFailures = 0;}
    public void offFailed() {consecutiveOffFailures++;}
}
