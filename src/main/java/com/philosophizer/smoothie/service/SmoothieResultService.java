package com.philosophizer.smoothie.service;

import com.philosophizer.smoothie.model.KrogerItem;
import com.philosophizer.smoothie.model.OpenFoodFactsItem;
import com.philosophizer.smoothie.model.Smoothie.SmoothieResult;
import com.philosophizer.smoothie.model.Smoothie.SmoothieStatus;
import com.philosophizer.smoothie.model.SmoothieResultHistory;
import com.philosophizer.smoothie.repository.SmoothieResultRepository;
import com.philosophizer.smoothie.utils.JobContext;
import com.philosophizer.smoothie.utils.UpcUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class SmoothieResultService {

    @Autowired
    public KrogerItemService krogerItemService;

    @Autowired
    public OpenFoodFactsService openFoodFactsService;

    @Autowired
    public SmoothieResultRepository smoothieResultRepository;

    private Logger log = LoggerFactory.getLogger(SmoothieResultService.class);
    private static final int MAX_ATTEMPTS = 3;

    public SmoothieResult assess(String rawLine) {
KrogerItem kroger = null;
        try {
            kroger = krogerItemService.resolve(rawLine);
        } catch (RestClientException e) {
            log.warn("Kroger unavailable for {} : {}", rawLine, e.getMessage());
            SmoothieResult smoothieResult = new SmoothieResult(rawLine, kroger, null, SmoothieStatus.KROGER_UNAVAILABLE);
            return smoothieResult;
        }
        String key = UpcUtils.normalize(kroger.getUpc());
        OpenFoodFactsItem openFoodFacts = openFoodFactsService.resolveAndSave(key);
        if(kroger.getProductId().isEmpty() && openFoodFacts.getProductName().isEmpty()){
            return new SmoothieResult(key, kroger, openFoodFacts, SmoothieStatus.NO_RESULT);
        } else if (!kroger.getProductId().isEmpty() && openFoodFacts.getProductName().isEmpty()) {
            return new SmoothieResult(key, kroger, openFoodFacts, SmoothieStatus.NO_OFF);

        }
        else if (kroger.getProductId().isEmpty() && !openFoodFacts.getProductName().isEmpty()){
            return new SmoothieResult(key, kroger, openFoodFacts, SmoothieStatus.NO_KROGER);
        }
        else {
            return new SmoothieResult(key, kroger, openFoodFacts, SmoothieStatus.COMPLETE);
        }

    }

    public List<SmoothieResult> processJob(String jobId, String userId, List<String> lines) {
        JobContext ctx = new JobContext(jobId, userId, Duration.ofSeconds(30)); //duration here being a deadline
        List<SmoothieResult> results = new ArrayList<>();
        for(int i = 0; i < lines.size(); i++) {
            SmoothieResult result = assess(lines.get(i));
            smoothieResultRepository.save(SmoothieResultHistory.from(
                    ctx.getJobId(),
                    i + 1,
                    Long.parseLong(ctx.getUserId()),
                    result.status(),
                    result.offItem(),
                    result.krogerItem()));
            results.add(result);

        }
        return results;


    }
}
