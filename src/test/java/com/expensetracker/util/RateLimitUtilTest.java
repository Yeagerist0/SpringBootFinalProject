package com.expensetracker.util;

import com.expensetracker.exception.RateLimitExceededException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class RateLimitUtilTest {

    @Test
    void rejectsBlankKeysAndUsesFallbackPositiveLimits() {
        RateLimitUtil util = new RateLimitUtil();
        ReflectionTestUtils.setField(util, "enabled", true);
        ReflectionTestUtils.setField(util, "capacity", 2);
        ReflectionTestUtils.setField(util, "refillTokens", 1);
        ReflectionTestUtils.setField(util, "refillDuration", 60);

        assertThrows(IllegalArgumentException.class, () -> util.resolveBucket("   "));

        assertDoesNotThrow(() -> util.checkRateLimit("user-1"));
        assertDoesNotThrow(() -> util.checkRateLimit("user-1"));
        assertThrows(RateLimitExceededException.class, () -> util.checkRateLimit("user-1"));
    }

    @Test
    void skipsLimitChecksWhenDisabled() {
        RateLimitUtil util = new RateLimitUtil();
        ReflectionTestUtils.setField(util, "enabled", false);
        assertDoesNotThrow(() -> util.checkRateLimit(""));
    }
}
