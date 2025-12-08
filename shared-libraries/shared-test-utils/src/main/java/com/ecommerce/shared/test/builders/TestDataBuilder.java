package com.ecommerce.shared.test.builders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Base class for test data builders providing common utility methods.
 */
public abstract class TestDataBuilder<T> {

    /**
     * Build the test object
     */
    public abstract T build();

    /**
     * Generate a random UUID string
     */
    protected String randomId() {
        return UUID.randomUUID().toString();
    }

    /**
     * Generate a random string with prefix
     */
    protected String randomString(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Generate a random integer between min and max (inclusive)
     */
    protected int randomInt(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    /**
     * Generate a random BigDecimal between min and max
     */
    protected BigDecimal randomPrice(double min, double max) {
        double value = ThreadLocalRandom.current().nextDouble(min, max);
        return BigDecimal.valueOf(value).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Generate a random boolean
     */
    protected boolean randomBoolean() {
        return ThreadLocalRandom.current().nextBoolean();
    }

    /**
     * Get current timestamp
     */
    protected LocalDateTime now() {
        return LocalDateTime.now();
    }

    /**
     * Pick a random element from an array
     */
    @SafeVarargs
    protected final <E> E randomFrom(E... elements) {
        if (elements == null || elements.length == 0) {
            throw new IllegalArgumentException("Array must not be empty");
        }
        int index = ThreadLocalRandom.current().nextInt(elements.length);
        return elements[index];
    }
}
