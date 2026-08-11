package dev.naresh.loanservice.service;


import dev.naresh.listtotree.decisionengine.DecisionEngine;
import dev.naresh.loanservice.util.LoanUtil;
import org.springframework.stereotype.Service;

import java.util.*;

import static dev.naresh.loanservice.util.LoanUtil.*;

@Service
public class LoanService {

    public Map<String,String>  getDecision(Map<String, String> userScore) {

        Set<String> requestUserParameters = userScore.keySet();

        Set<String> expectedParameters =
                new HashSet<>(LoanUtil.USER_PARAMETERS);

        if (!requestUserParameters.equals(expectedParameters)) {
            throw new IllegalArgumentException(
                    "Invalid request parameters. Expected: "
                            + LoanUtil.USER_PARAMETERS
                            + ", Received: "
                            + requestUserParameters
            );
        }

        ArrayList<Double> userScores = new ArrayList<>();

        for (String parameter : USER_PARAMETERS) {
            userScores.add(Double.parseDouble(userScore.get(parameter)));
        }

        Map<String,String> engineResponse = DecisionEngine.getDecision(DECISION_TREE,userScores, DECISION_PARAMETER_LIST_SIZE);


        return engineResponse;
    }
}
