package dev.naresh.loanservice.service;


import dev.naresh.listtotree.decisionengine.DecisionEngine;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static dev.naresh.loanservice.util.LoanUtil.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mockStatic;

class LoanServiceTest {

    private final LoanService loanService = new LoanService();

    @Test
    void shouldReturnDecisionWhenValidParametersProvided() {

        Map<String, String> userScore = new HashMap<>();

        for (String parameter : USER_PARAMETERS) {
            userScore.put(parameter, "1.0");
        }

        Map<String, String> expectedResponse = Map.of(
                "loanStatus", "APPROVED"
        );

        try (MockedStatic<DecisionEngine> mockedDecisionEngine =
                     mockStatic(DecisionEngine.class)) {

            mockedDecisionEngine.when(() ->
                    DecisionEngine.getDecision(
                            eq(DECISION_TREE),
                            any(ArrayList.class),
                            eq(DECISION_PARAMETER_LIST_SIZE)
                    )
            ).thenReturn(expectedResponse);

            Map<String, String> actualResponse =
                    loanService.getDecision(userScore);

            assertEquals(expectedResponse, actualResponse);
        }
    }

    @Test
    void shouldThrowExceptionWhenParametersAreInvalid() {

        Map<String, String> invalidRequest = Map.of(
                "salary", "50000"
        );

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> loanService.getDecision(invalidRequest)
                );

        assertTrue(
                exception.getMessage().contains("Invalid request parameters")
        );
    }
}