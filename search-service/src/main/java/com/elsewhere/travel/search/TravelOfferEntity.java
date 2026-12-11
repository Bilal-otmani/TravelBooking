package com.elsewhere.travel.search;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "travel_offers")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TravelOfferEntity {
    @Id
    private String id;
    @Column(nullable = false)
    private String type;
    @Column(nullable = false)
    private String title;
    @Column(nullable = false)
    private String description;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
    private String originCode;
    private String destinationCode;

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
