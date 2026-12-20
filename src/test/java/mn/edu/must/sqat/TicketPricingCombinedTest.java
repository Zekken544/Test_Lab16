package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TicketPricingCombinedTest {

    private final TicketPricing tp = new TicketPricing();

    @ParameterizedTest(name = "age={0}, weekend={1}, group={2} -> {3}")
    @CsvSource({
        "3, true, 1, 0",
        "3, false, 10, 0",
        "12, true, 1, 6000",
        "12, false, 10, 4250",
        "12, true, 10, 5100",
        "30, true, 10, 10200",
        "30, true, 9, 12000",
        "65, true, 10, 4080",
        "70, true, 1, 4800",
        "70, false, 10, 3400",
        "70, true, 10, 4080",
        "120, true, 1, 4800"
    })
    void weekendAndGroupCombined(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }

    @Test
    void finalPriceNegativeGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, -1));
    }

    @Test
    void finalPriceInvalidAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(121, false, 1));
    }
}