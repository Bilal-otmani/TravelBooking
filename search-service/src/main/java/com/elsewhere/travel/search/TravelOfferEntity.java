package com.elsewhere.travel.search;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "travel_offers")
public class TravelOfferEntity {
    @Id
    public String id;
    @Column(nullable = false)
    public String type;
    @Column(nullable = false)
    public String title;
    @Column(nullable = false)
    public String description;
    @Column(nullable = false, precision = 12, scale = 2)
    public BigDecimal price;
    public String originCode;
    public String destinationCode;

    protected TravelOfferEntity() {}

    TravelOfferEntity(String id, String type, String title, String description, BigDecimal price,
                      String originCode, String destinationCode) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.description = description;
        this.price = price;
        this.originCode = originCode;
        this.destinationCode = destinationCode;
    }
}
