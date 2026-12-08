package com.philosophizer.smoothie.SmoothieResults;

import com.philosophizer.smoothie.configuration.aws.DynamoDbConfig;
import com.philosophizer.smoothie.connectivity.OpenFoodFacts.OpenFoodFactsClient;
import com.philosophizer.smoothie.connectivity.kroger.KrogerClient;
import com.philosophizer.smoothie.repository.KrogerItemRepository;
import com.philosophizer.smoothie.repository.OpenFoodFactsRepository;
import com.philosophizer.smoothie.service.KrogerItemService;
import com.philosophizer.smoothie.service.OpenFoodFactsService;
import com.philosophizer.smoothie.service.SmoothieResultService;
import com.philosophizer.smoothie.utils.SearchTermNormalizer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = {
        SmoothieResultService.class,
        SearchTermNormalizer.class,
        KrogerClient.class,
        KrogerItemService.class,
        KrogerItemRepository.class,
        OpenFoodFactsService.class,
        OpenFoodFactsRepository.class,
        OpenFoodFactsClient.class,
        DynamoDbConfig.class
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SmoothieResultServiceTest {

    @Autowired
    public SmoothieResultService smoothieResultService;

    @Test
    public void getSmoothieResult() {

    }
}
