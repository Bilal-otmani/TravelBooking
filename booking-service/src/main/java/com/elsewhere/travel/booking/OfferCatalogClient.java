package com.elsewhere.travel.booking;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "search-service", fallback = OfferCatalogFallback.class)
public interface OfferCatalogClient {
    @GetMapping("/api/search")
    List<Offer> search(@RequestParam("type") String type, @RequestParam(value = "destination", required = false) String destination);

    record Offer(String id, String type, String title, String description, BigDecimal price,
                 String originCode, String destinationCode) {}
}
