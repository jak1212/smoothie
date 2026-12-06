package com.philosophizer.smoothie.service;

import com.philosophizer.smoothie.connectivity.kroger.KrogerClient;
import com.philosophizer.smoothie.model.Kroger.KrogerItemDto;
import com.philosophizer.smoothie.model.Kroger.ScoredProduct;
import com.philosophizer.smoothie.model.KrogerItem;
import com.philosophizer.smoothie.model.MatchStatus;
import com.philosophizer.smoothie.repository.KrogerItemRepository;
import com.philosophizer.smoothie.utils.SearchTermNormalizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.List;

import java.util.Optional;

@Service
public class KrogerItemService {


    @Autowired
    private KrogerClient krogerClient;

    @Autowired
    private SearchTermNormalizer searchTermNormalizer;

    @Autowired
    private KrogerItemRepository krogerItemRepository;

    private static final Logger log = LoggerFactory.getLogger(KrogerItemService.class);

    public KrogerItemService(){}

    public void saveKrogerItem(KrogerItem krogerItem)
    {
        log.debug("new item saved to kroger cache layer {}", krogerItem.toString());
        krogerItemRepository.save(krogerItem);
    }

//    public Optional<KrogerItem> getKrogerItemByRawTerm(String rawLine) {
//        String searchKey = searchTermNormalizer.tokenize(rawLine);
//        String query = searchTermNormalizer.standardize(rawLine);
//        if(query.equals(SearchTermNormalizer.version + "#")) {
//            log.debug("raw search term standardized to empty search {}", rawLine);
//            return Optional.empty();
//        }
//        Optional<KrogerItem> krogerItem = krogerItemRepository.findByKey(searchKey);
//        if(krogerItem.isPresent()) {
//            Optional<ScoredProduct> bestResult = krogerClient.getBestItemForRawSearchTerm(rawLine);
//            if(!bestResult.isEmpty()) {
//                log.debug("best result returned from Kroger API {}", bestResult.get().toString());
//                KrogerItem apiResult = KrogerItem.from(bestResult.get().product(), searchKey, query, bestResult.get().coverage());
//                krogerItemRepository.save(apiResult);
//                return Optional.of(apiResult);
//            }
//            else {
//                log.debug("No result returned from Kroger search {}", rawLine);
//                KrogerItem noResult = KrogerItem.noMatch(searchKey);
//                return Optional.empty();
//            }
//
//        }
//        else {
//            log.debug("Cache hit for kroger search term {}", krogerItem.get().toString());
//            return Optional.of(krogerItem.get());
//        }
//
//    }

    public KrogerItem resolve(String rawLine) {
        String searchKey = searchTermNormalizer.tokenize(rawLine);

        Optional<KrogerItem> cached = krogerItemRepository.findByKey(searchKey);
        if (cached.isPresent()) {
            log.debug("Kroger cache hit for {}", searchKey);
            return cached.get();                       // MATCH or NO_MATCH; the caller checks isMatch()
        }

        String query = searchTermNormalizer.standardize(rawLine);
        KrogerItem item = krogerClient.getBestItemForRawSearchTerm(rawLine)   // throws on API errors, so nothing is cached
                .map(best -> KrogerItem.from(best.product(), searchKey, query, best.coverage()))
                .orElseGet(() -> KrogerItem.noMatch(searchKey));

        if(!item.getUpc().isEmpty()){
            item.setStatus(MatchStatus.MATCH);
        }else {
            item.setStatus(MatchStatus.NO_MATCH);
        }

        krogerItemRepository.save(item);               // saves NO_MATCH too
        return item;
    }

}
