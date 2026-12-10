package com.elsewhere.travel.search;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TravelOfferRepository extends JpaRepository<TravelOfferEntity, String> {
    List<TravelOfferEntity> findByTypeIgnoreCase(String type);
}
