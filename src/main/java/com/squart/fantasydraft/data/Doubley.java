package com.squart.fantasydraft.data;

import com.fasterxml.jackson.annotation.JsonValue;

public class Doubley {
    @JsonValue
    private String val;

    public Doubley(String val) {
        this.val = val;
    }

    public Double getValue() {
        try {
            return Double.parseDouble(val);
        } catch (Exception e) {

        }

        return 0d;
    }

    @Override
    public String toString() {
        return val;
    }
}


