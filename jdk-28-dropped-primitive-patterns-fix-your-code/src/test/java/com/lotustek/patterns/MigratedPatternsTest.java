package com.lotustek.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MigratedPatternsTest {

    @Test
    void fitsInIntChecksBothEnds() {
        assertTrue(ExactConversions.fitsInInt(Integer.MAX_VALUE));
        assertTrue(ExactConversions.fitsInInt(Integer.MIN_VALUE));
        assertFalse(ExactConversions.fitsInInt(Integer.MAX_VALUE + 1L));
        assertFalse(ExactConversions.fitsInInt(Integer.MIN_VALUE - 1L));
    }

    @Test
    void fitsInFloatRejectsLostPrecision() {
        assertTrue(ExactConversions.fitsInFloat(0.5));
        assertTrue(ExactConversions.fitsInFloat(Double.NaN));
        assertTrue(ExactConversions.fitsInFloat(Double.POSITIVE_INFINITY));
        assertFalse(ExactConversions.fitsInFloat(0.1));
        assertFalse(ExactConversions.fitsInFloat(1e40));
    }

    @Test
    void fitsInFloatForIntDoesNotTrustSaturatingCasts() {
        assertTrue(ExactConversions.fitsInFloat(16_777_216));
        assertFalse(ExactConversions.fitsInFloat(16_777_217));
        // (int) (float) Integer.MAX_VALUE == Integer.MAX_VALUE is true, yet the value is not exact.
        assertTrue((int) (float) Integer.MAX_VALUE == Integer.MAX_VALUE);
        assertFalse(ExactConversions.fitsInFloat(Integer.MAX_VALUE));
    }

    @Test
    void gridMapperMatchesOnlyPointsThatFitInInt() {
        assertEquals("cell 3,4", GridMapper.cell(new Point(3, 4)));
        assertEquals("cell -2147483648,0", GridMapper.cell(new Point(Integer.MIN_VALUE, 0)));
        assertEquals("off-grid", GridMapper.cell(new Point(5_000_000_000L, 1)));
        assertEquals("off-grid", GridMapper.cell(new Point(1, -5_000_000_000L)));
        assertEquals("not a point", GridMapper.cell("hello"));
    }

    @Test
    void readingEncoderPicksFloatOnlyWhenExact() {
        assertEquals("float:0.25", ReadingEncoder.encode(0.25));
        assertEquals("double:0.1", ReadingEncoder.encode(0.1));
    }

    @ParameterizedTest
    @ValueSource(ints = {100, 200, 301, 399, 400, 404, 499, 500, 503})
    void bothStatusClassifiersAgree(int status) {
        assertEquals(StatusClassifier.classify(status), StatusClassifier.classifyBoxed(status));
    }

    @Test
    void statusClassifierBuckets() {
        assertEquals("OK", StatusClassifier.classify(200));
        assertEquals("Redirect or info", StatusClassifier.classify(302));
        assertEquals("Client error", StatusClassifier.classify(404));
        assertEquals("Server error", StatusClassifier.classify(503));
    }
}
