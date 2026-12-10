package com.elsewhere.travel.booking;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class OfferCatalogFallback implements OfferCatalogClient {
    @Override
    public List<Offer> search(String type, String destination) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Travel search is temporarily unavailable.");
    }
}
