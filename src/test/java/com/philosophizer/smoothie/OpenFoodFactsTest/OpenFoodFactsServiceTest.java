package com.philosophizer.smoothie.OpenFoodFactsTest;


import com.philosophizer.smoothie.configuration.aws.DynamoDbConfig;
import com.philosophizer.smoothie.connectivity.OpenFoodFacts.OpenFoodFactsClient;
import com.philosophizer.smoothie.connectivity.kroger.KrogerClient;
import com.philosophizer.smoothie.model.MatchStatus;
import com.philosophizer.smoothie.model.OpenFoodFactsItem;
import com.philosophizer.smoothie.repository.KrogerItemRepository;
import com.philosophizer.smoothie.repository.OpenFoodFactsRepository;
import com.philosophizer.smoothie.service.KrogerItemService;
import com.philosophizer.smoothie.service.OpenFoodFactsService;
import com.philosophizer.smoothie.service.SmoothieResultService;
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
        DynamoDbConfig.class,
        SearchTermNormalizer.class,
        KrogerItemService.class,
        OpenFoodFactsService.class,
        SmoothieResultService.class,
        KrogerClient.class,
        OpenFoodFactsClient.class,
        OpenFoodFactsRepository.class,
        KrogerItemRepository.class})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class OpenFoodFactsServiceTest {

    @Autowired
    public SearchTermNormalizer normalizer;

    @Autowired
    public KrogerItemService krogerItemService;

    @Autowired
    public OpenFoodFactsService openFoodFactsService;

    @Autowired
    public SmoothieResultService smoothieResultService;

    @Autowired
    public OpenFoodFactsRepository openFoodFactsRepository;

    public static String cacheMissUpc = "689544083009"; //fage 5%
    public static String cacheHitUpc = "052000122060"; //gatorade
    public static OpenFoodFactsItem cacheHitItem;

    @MockitoSpyBean
    OpenFoodFactsClient offClient;


    @BeforeAll
    void setUp(){
        cacheHitItem = openFoodFactsService.resolveAndSave(cacheHitUpc);
    }

    @AfterAll
    void cleanUp() {
        openFoodFactsRepository.deleteByUpc(cacheMissUpc);
    }

    @Test
    public void resolveCacheMiss() {
        OpenFoodFactsItem offItem = openFoodFactsService.resolveAndSave(cacheMissUpc);
        System.out.println(offItem.toString());

        assertFalse(offItem.getProductName().isEmpty());
        assertEquals("0689544083009", offItem.getUpc());
        assertEquals(MatchStatus.MATCH, offItem.getStatus());
        assertEquals("Total 5% MILKFAT", offItem.getProductName());
        assertEquals("milk", offItem.getAllergens());
        assertEquals("a", offItem.getEcoscoreGrade());
        assertEquals("en:milk-and-yogurt", offItem.getFoodGroups());
        assertEquals("https://images.openfoodfacts.net/images/products/068/954/408/3009/front_en.86.200.jpg", offItem.getImageFrontSmallUrl());
        assertEquals("GRADE A PASTEURIZED SKIMMED MILK AND CREAM, LIVE ACTIVE YOGURT CULTURES (L. BULGARICUS, S. THERMOPHILUS, L. ACIDOPHILUS, BIFIDUS, L. CASEI)", offItem.getIngredientsText());
        assertEquals("b", offItem.getNutriscoreGrade());
        assertEquals(Double.valueOf(.8), offItem.getCompleteness());
        assertEquals(List.of(), offItem.getAdditiveTags());
        assertEquals(List.of("en:1-unprocessed-or-minimally-processed-foods"), offItem.getNovaGroupsTags());
        assertEquals(1, offItem.getNovaGroup());


    }

//    @Test
//    public void resolveCacheHit() {
//
//        OpenFoodFactsItem offItem = cacheHitItem;
//        assertFalse(cacheHitItem.getProductName().isEmpty());
//        assertEquals("0052000122060", cacheHitItem.getUpc());
//        assertEquals(MatchStatus.MATCH, cacheHitItem.getStatus());
//        assertEquals("THIRST QUENCHER COOL BLUE", cacheHitItem.getProductName());
//        assertEquals("", cacheHitItem.getAllergens());
//        assertEquals("unknown", cacheHitItem.getEcoscoreGrade());
//        assertEquals("en:sweetened-beverages", cacheHitItem.getFoodGroups());
//        assertEquals("https://images.openfoodfacts.net/images/products/005/200/012/2060/front_en.17.200.jpg", cacheHitItem.getImageFrontSmallUrl());
//        assertEquals("Water, sugar, dextrose, citric acid, natural and artificial flavor, salt, sodium citrate, monopotassium phosphate, modified food starch, glycerol ester of rosin, blue 1.", cacheHitItem.getIngredientsText());
//        assertEquals("c", cacheHitItem.getNutriscoreGrade());
//        assertEquals(Double.valueOf(.575), cacheHitItem.getCompleteness());
//        assertEquals(List.of("en:e133",
//                "en:e330",
//                "en:e331",
//                "en:e340",
//                "en:e340i"), cacheHitItem.getAdditiveTags());
//        assertEquals(List.of("en:4-ultra-processed-food-and-drink-products"), cacheHitItem.getNovaGroupsTags());
//        assertEquals(4, cacheHitItem.getNovaGroup());
//
//
//
//
//    }
@Test
void resolveCacheHit() {
    OpenFoodFactsItem first = openFoodFactsService.resolveAndSave(cacheHitUpc);   // may fetch, always saved
    clearInvocations(offClient); //you have to clear the in memory cache to drop the current query then attempt to reach the DB again

    OpenFoodFactsItem second = openFoodFactsService.resolveAndSave(cacheHitUpc);  // must come from DynamoDB

    verify(offClient, never()).getItemByUpc(any());
    assertEquals(first.getCachedAt(), second.getCachedAt());
    assertEquals(first.getAllergens(), second.getAllergens());   // checks the DynamoDB round trip, including ""
}

}
