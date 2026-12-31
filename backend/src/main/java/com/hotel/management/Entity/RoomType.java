package com.hotel.management.Entity;

import com.hotel.management.Exception.BookingException;

public enum RoomType {
    Single(1, 500), Double(2, 799), Deluxe(3, 1000), Suite(4, 1500);

    public final int capacity;
    public final int price;

    RoomType(int capacity, int price) {
        this.capacity = capacity;
        this.price = price;
    }

    public static RoomType from(String name) {
        for (RoomType t : values()) {
            if (t.name().equalsIgnoreCase(name)) return t;
        }
        throw new BookingException("Invalid room type");
    }
}
