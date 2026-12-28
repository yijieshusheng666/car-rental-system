package org.hnit.cardemo.entity;

import java.math.BigDecimal;

public class Car {
    public Long id;
    public String carKey, brand, model, plateNumber, color, imageUrl, description;
    public String category, engine, transmission;
    public Integer seats, status;
    public BigDecimal dailyPrice, rating;
    public long reviewCount;
}
