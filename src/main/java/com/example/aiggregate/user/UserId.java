package com.example.aiggregate.user;

import java.util.Objects;

import static tw.teddysoft.ucontract.Contract.requireNotNull;

/**
 * User ID Value Object
 */
public record UserId(String value) {
    public UserId {
        requireNotNull("User id", value);
    }

    public static UserId valueOf(String value) {
        return new UserId(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
