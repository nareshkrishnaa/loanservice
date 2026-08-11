package dev.naresh.loanservice.controller;

import dev.naresh.loanservice.service.LoanService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/loan")
public class LoanController {

    LoanService loanService;

    public LoanController(LoanService service){
        this.loanService = service;
    }

    @GetMapping
    public ResponseEntity<Map<String,String>> getLoanDecision(@RequestBody Map<String,String> userScore){
        return ResponseEntity.status(HttpStatus.OK).body(loanService.getDecision(userScore));
    }
}
