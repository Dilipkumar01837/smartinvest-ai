package com.smartinvest.assistant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BudgetParsingTest {
    @Test void decimalLakhMustNotBeSilentlyTruncated() {
        assertTrue(AnalysisService.budgetAmount("what can i buy with rs 1.5 lakh").isEmpty());
    }
    @Test void rupeeWholeAmount() {
        assertEquals(100000, AnalysisService.budgetAmount("₹1,00,000").orElseThrow());
    }
}
