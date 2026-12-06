package com.philosophizer.smoothie.service;

import com.philosophizer.smoothie.model.KrogerItem;
import com.philosophizer.smoothie.model.OpenFoodFactsItem;
import com.philosophizer.smoothie.model.SmoothieResult;
import com.philosophizer.smoothie.model.SmoothieStatus;
import com.philosophizer.smoothie.utils.UpcUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

@Service
public class SmoothieResultService {

    @Autowired
    public KrogerItemService krogerItemService;

    @Autowired
    public OpenFoodFactsService openFoodFactsService;

    private Logger log = LoggerFactory.getLogger(SmoothieResultService.class);
    private static final int MAX_ATTEMPTS = 3;

    public SmoothieResult assess(String rawLine) {
KrogerItem kroger = null;
        try {
            kroger = krogerItemService.resolve(rawLine);
        } catch (RestClientException e) {
            log.warn("Kroger unavailable for {} : {}", rawLine, e.getMessage());
            return new SmoothieResult(rawLine, kroger, null, SmoothieStatus.KROGER_UNAVAILABLE);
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
}
