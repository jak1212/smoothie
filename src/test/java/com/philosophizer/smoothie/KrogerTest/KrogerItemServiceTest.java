package com.philosophizer.smoothie.KrogerTest;


import com.philosophizer.smoothie.configuration.aws.DynamoDbConfig;
import com.philosophizer.smoothie.connectivity.OpenFoodFacts.OpenFoodFactsClient;
import com.philosophizer.smoothie.connectivity.kroger.KrogerClient;
import com.philosophizer.smoothie.model.KrogerItem;
import com.philosophizer.smoothie.model.MatchStatus;
import com.philosophizer.smoothie.model.OpenFoodFactsItem;
import com.philosophizer.smoothie.repository.KrogerItemRepository;
import com.philosophizer.smoothie.repository.OpenFoodFactsRepository;
import com.philosophizer.smoothie.service.KrogerItemService;
import com.philosophizer.smoothie.service.OpenFoodFactsService;
import com.philosophizer.smoothie.utils.SearchTermNormalizer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.*;

@SpringBootTest(classes = {
        KrogerClient.class,
        KrogerItemService.class,
        KrogerItemRepository.class,
        DynamoDbConfig.class,
        SearchTermNormalizer.class,
        OpenFoodFactsRepository.class,
        OpenFoodFactsClient.class,
        OpenFoodFactsRepository.class,
        OpenFoodFactsService.class
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
        public class KrogerItemServiceTest {

    @Autowired
    public KrogerItemService krogerItemService;

    @Autowired
    public OpenFoodFactsService openFoodFactsService;

    @Autowired
    public SearchTermNormalizer searchTermNormalizer;

    @Autowired
    public KrogerItemRepository krogerItemRepository;

    public static final String cacheHitTerm = "blue gatorade";
    public static final String cacheMissTerm = "chocolate chip perfect bar";

    @MockitoSpyBean
    public KrogerClient krogerClient;


    @BeforeAll
    public void saveTerm() {
        krogerItemService.resolve("blue gatorade");
    }

    @AfterAll
    public void deleteEntry() {
        krogerItemRepository.deleteByKey(searchTermNormalizer.tokenize(cacheMissTerm));

    }


    @Test
    public void resolveCacheMiss() {
        KrogerItem krogerItem = krogerItemService.resolve(cacheMissTerm);
        System.out.println(krogerItem.toString());

        assertFalse(krogerItem.getUpc().isEmpty());
        assertEquals(MatchStatus.MATCH, krogerItem.getStatus());
        assertEquals("0085556911060", krogerItem.getProductId());
        assertEquals("0085556911060", krogerItem.getUpc());
        assertEquals("Perfect Bar Refrigerated Dark Chocolate Chip Peanut Butter Protein Bar", krogerItem.getDescription());
        assertEquals("Perfect Bar", krogerItem.getBrand());
        assertEquals("chocolate chip perfect bar", krogerItem.getMatchedQuery());
        assertEquals(1.0, krogerItem.getMatchScore());
    }

    @Test
    public void resolveCacheHit() {
        KrogerItem first = krogerItemService.resolve(cacheHitTerm);
        clearInvocations(krogerClient);

        KrogerItem second = krogerItemService.resolve(cacheHitTerm);
        //verify(never(), krogerClient).getItemBy

        verify(krogerClient, never()).getProductsForRawTerm(any());

        assertEquals(first.getCachedAt(), second.getCachedAt());
        assertEquals(first.getMatchedQuery(), second.getMatchedQuery());   // checks the DynamoDB round trip, including ""

    }

}
