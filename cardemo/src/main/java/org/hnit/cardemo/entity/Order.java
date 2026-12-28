package org.hnit.cardemo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {
    public Long id, userId, carId, storeId;
    public String carName, imageUrl, storeName;
    public LocalDateTime startTime, endTime, createTime;
    public BigDecimal dailyPrice, totalAmount;
    public Integer status, plan;
    public String contactName, contactPhone, payment, remark;
    public boolean reviewed;
}
