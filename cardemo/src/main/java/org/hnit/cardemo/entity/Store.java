package org.hnit.cardemo.entity;

import java.time.LocalTime;

public record Store(long id, String city, String name, String address, String phone, String hours) {
    public boolean openAt(LocalTime time) {
        String[] bounds = hours.split(" - ");
        return !time.isBefore(LocalTime.parse(bounds[0])) && !time.isAfter(LocalTime.parse(bounds[1]));
    }
}
