package dev.naresh.loanservice.util;


import dev.naresh.listtotree.decisionengine.DecisionTree;
import dev.naresh.listtotree.parsingengine.CsvParser;
import dev.naresh.listtotree.parsingengine.DecisionModel;
import org.springframework.beans.factory.annotation.Value;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class LoanUtil {

        public static final DecisionModel DECISION_MODEL;
        public static final DecisionTree DECISION_TREE;
        public static final Integer USER_PARAMETER_LIST_SIZE = 5;
        public static final Integer DECISION_PARAMETER_LIST_SIZE=3;
        public static final List<String> USER_PARAMETERS;
        public static final List<String> DECISION_PARAMETERS;


    public static List<String> getUserParameters() {
        return USER_PARAMETERS;
    }

    public static List<String> getDecisionParameters() {
        return DECISION_PARAMETERS;
    }



        static {



            Path filePath = Paths.get("uploads", "underwriting", "input2.csv");
            try (InputStream inputStream = Files.newInputStream(filePath)) {

                if (inputStream == null) {
                    throw new RuntimeException("input2.csv not found");
                }

                DECISION_MODEL = CsvParser.getDecisionTree(inputStream);
                DECISION_TREE = DECISION_MODEL.getDecisionTree();
                USER_PARAMETERS = new ArrayList<>(
                        DECISION_MODEL.getDecisionTree()
                                .getHeaders()
                                .subList(0, USER_PARAMETER_LIST_SIZE)
                );
                List<String> headers = DECISION_MODEL.getDecisionTree().getHeaders();
                DECISION_PARAMETERS = new ArrayList<>(
                               headers.subList(
                                headers.size() - DECISION_PARAMETER_LIST_SIZE,
                                headers.size()
                        )
                );


            } catch (Exception e) {
                throw new RuntimeException("Failed to load decision tree", e);
            }
        }

        public static DecisionModel getDecisionModel() {
            return DECISION_MODEL;
        }


}
