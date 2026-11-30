package com.philosophizer.smoothie.service;

import com.philosophizer.smoothie.connectivity.OpenFoodFacts.OpenFoodFactsClient;
import com.philosophizer.smoothie.model.OpenFoodFacts.OpenFoodFactsProduct;
import com.philosophizer.smoothie.model.OpenFoodFacts.OpenFoodFactsResponse;
import com.philosophizer.smoothie.model.OpenFoodFactsItem;
import com.philosophizer.smoothie.repository.OpenFoodFactsRepository;
import com.philosophizer.smoothie.utils.SearchTermNormalizer;
import com.philosophizer.smoothie.utils.UpcUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class OpenFoodFactsService {

    @Autowired
    private OpenFoodFactsRepository openFoodFactsRepository;

    @Autowired
    private SearchTermNormalizer searchTermNormalizer;

    @Autowired
    private OpenFoodFactsClient openFoodFactsClient;

    private Logger log = LoggerFactory.getLogger(OpenFoodFactsService.class);

    static boolean isValidGtin(String d) {
        if (!d.matches("\\d{8}|\\d{12}|\\d{13}|\\d{14}")) return false;
        int sum = 0;
        for (int i = 0; i < d.length() - 1; i++) {
            int digit = d.charAt(d.length() - 2 - i) - '0';
            sum += (i % 2 == 0) ? digit * 3 : digit;
        }
        return (10 - sum % 10) % 10 == d.charAt(d.length() - 1) - '0';
    }

    public OpenFoodFactsService(){}

    public void save(OpenFoodFactsItem openFoodFactsItem) {
        log.debug("Saved OpenFoodFactsItem {}", openFoodFactsItem.toString());
        openFoodFactsRepository.save(openFoodFactsItem);
    }

    public OpenFoodFactsItem resolve(String upc) {
        String key = UpcUtils.normalize(upc);
        Optional<OpenFoodFactsItem> cached = openFoodFactsRepository.findByUpc(key);

        if(cached.isPresent()) {
            log.debug("OpenFoodFacts item cache hit {}", key);
            return cached.get();
        }

        Optional<OpenFoodFactsResponse> openFoodFactsResponse = openFoodFactsClient.getItemByUpc(key);
        if(openFoodFactsResponse.isPresent()){
            OpenFoodFactsItem openFoodFactsItem = OpenFoodFactsItem.from(key, openFoodFactsResponse.get().product());
            openFoodFactsRepository.save(openFoodFactsItem);
            log.debug("OpenFoodFacts item saved {}", openFoodFactsItem.toString());
            return openFoodFactsItem;
        }
        else {
            OpenFoodFactsItem openFoodFactsItem = OpenFoodFactsItem.noMatch(key);
            openFoodFactsRepository.save(openFoodFactsItem);
            log.debug("OpenFoodFacts query with no match saved {}", openFoodFactsItem.toString());
            return openFoodFactsItem;
        }
    }


}
