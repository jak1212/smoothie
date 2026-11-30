package com.philosophizer.smoothie.service;

import com.philosophizer.smoothie.model.SmoothieResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SmoothieResultService {

    @Autowired
    public KrogerItemService krogerItemService;

    @Autowired
    public OpenFoodFactsService openFoodFactsService;

    public SmoothieResult assess(String rawLine) {

    }
}
