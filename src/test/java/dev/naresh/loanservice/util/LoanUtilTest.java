package dev.naresh.loanservice.util;

import dev.naresh.listtotree.decisionengine.DecisionTree;
import dev.naresh.listtotree.parsingengine.DecisionModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoanUtilTest {

    @Test
    void shouldLoadDecisionModel() {

        DecisionModel model = LoanUtil.getDecisionModel();

        assertNotNull(model);
        assertNotNull(model.getDecisionTree());
    }

    @Test
    void shouldLoadHeaders() {

        DecisionModel model = LoanUtil.getDecisionModel();

        assertNotNull(model.getDecisionTree().getHeaders());
        assertFalse(model.getDecisionTree().getHeaders().isEmpty());
    }

    @Test
    void shouldContainExpectedHeaderCount() {

        DecisionModel model = LoanUtil.getDecisionModel();

        assertEquals(
                8,
                model.getDecisionTree().getHeaders().size()
        );
    }

    @Test
    void shouldReturnFiveUserParameters() {

        assertEquals(
                5,
                LoanUtil.getUserParameters().size()
        );
    }

    @Test
    void shouldReturnThreeDecisionParameters() {

        assertEquals(
                3,
                LoanUtil.getDecisionParameters().size()
        );
    }

    @Test
    void shouldSplitHeadersCorrectly() {

        int totalHeaders =
                LoanUtil.getDecisionModel()
                        .getDecisionTree()
                        .getHeaders()
                        .size();

        int userHeaders =
                LoanUtil.getUserParameters().size();

        int decisionHeaders =
                LoanUtil.getDecisionParameters().size();

        assertEquals(
                totalHeaders,
                userHeaders + decisionHeaders
        );
    }
    
//    @Test
//    void printDecisionTree(){
//        DecisionTree decisionTree = LoanUtil.DECISION_TREE;
//        decisionTree.printDecisionTree();
//    }
}
