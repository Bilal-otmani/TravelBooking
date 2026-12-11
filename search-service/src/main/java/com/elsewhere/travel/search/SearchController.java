package com.elsewhere.travel.search;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
public class SearchController {
    private final TravelOfferRepository offers;

    public SearchController(TravelOfferRepository offers) {
        this.offers = offers;
    }

    @GetMapping
    @Cacheable(value = "travel-offers", key = "#type + ':' + (#destination == null ? 'anywhere' : #destination.toLowerCase())")
    public ResponseEntity<List<Offer>> search(@RequestParam(defaultValue = "FLIGHT") String type,
                              @RequestParam(required = false) String destination) {
        String normalizedType = type.toUpperCase(Locale.ROOT);
        String query = destination == null ? "" : destination.trim().toLowerCase(Locale.ROOT);
        List<Offer> results = offers.findByTypeIgnoreCase(normalizedType).stream()
            .filter(offer -> query.isBlank() || (offer.getTitle() + " " + offer.getDescription()).toLowerCase(Locale.ROOT).contains(query))
            .map(offer -> new Offer(offer.getId(), offer.getType(), offer.getTitle(), offer.getDescription(), offer.getPrice(),
                offer.getOriginCode(), offer.getDestinationCode()))
            .toList();
        return ResponseEntity.ok(results);
    }

    public record Offer(String id, String type, String title, String description, BigDecimal price,
                        String originCode, String destinationCode) implements java.io.Serializable {}
}
