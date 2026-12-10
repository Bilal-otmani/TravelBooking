package com.elsewhere.travel.search;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class OfferCatalogSeed implements ApplicationRunner {
    private final TravelOfferRepository offers;

    public OfferCatalogSeed(TravelOfferRepository offers) {
        this.offers = offers;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (offers.count() > 0) return;
        offers.saveAll(List.of(
                new TravelOfferEntity("flight-lisbon", "FLIGHT", "Lisbon, Portugal", "Round trip from New York", new BigDecimal("429.00"), "JFK", "LIS"),
                new TravelOfferEntity("flight-kyoto", "FLIGHT", "Kyoto, Japan", "Round trip from New York", new BigDecimal("748.00"), "JFK", "KIX"),
                new TravelOfferEntity("flight-cape-town", "FLIGHT", "Cape Town, South Africa", "Round trip from New York", new BigDecimal("896.00"), "JFK", "CPT"),
                new TravelOfferEntity("stay-casa-mae", "STAY", "Casa Mãe", "Lagos, Portugal · Boutique hotel", new BigDecimal("184.00"), null, null),
                new TravelOfferEntity("stay-the-audo", "STAY", "The Audo", "Copenhagen, Denmark · Design hotel", new BigDecimal("236.00"), null, null),
                new TravelOfferEntity("stay-bawah", "STAY", "Bawah Reserve", "Anambas Islands · Private island", new BigDecimal("612.00"), null, null)
        ));
    }
}
