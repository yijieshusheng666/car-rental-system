package org.hnit.cardemo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;

public class Review {
    public Long id, orderId;
    public String carName, userName, content;
    @JsonIgnore public Long userId;
    public Integer rating;
    public LocalDateTime createTime;
}
