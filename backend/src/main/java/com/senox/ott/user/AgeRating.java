package com.senox.ott.user;

public enum AgeRating {
    U(0),
    U7(7),
    U13(13),
    U16(16),
    A(18);

    private final int minAge;

    AgeRating(int minAge) {
        this.minAge = minAge;
    }

    public int getMinAge() {
        return minAge;
    }

    public boolean isAllowedUnder(AgeRating profileLimit) {
        return this.minAge <= profileLimit.minAge;
    }
}
