import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DigitSumBoundaryTest {
    @Test
    void sumsDigitsOfMinimumInt() {
        // Taking the absolute value of the entire input would overflow here.
        assertEquals(47, DigitSum.digitSum(Integer.MIN_VALUE));
    }

    @Test
    void sumsDigitsOfMaximumInt() {
        assertEquals(46, DigitSum.digitSum(Integer.MAX_VALUE));
    }
}
