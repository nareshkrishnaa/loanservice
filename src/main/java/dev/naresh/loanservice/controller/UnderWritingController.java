package dev.naresh.loanservice.controller;


import dev.naresh.loanservice.entity.Underwriting;
import dev.naresh.loanservice.service.UnderWritingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/under-writing")
public class UnderWritingController {

    private final UnderWritingService underWritingService;

    public UnderWritingController(UnderWritingService underWritingService) {
        this.underWritingService = underWritingService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile (@RequestParam("file") MultipartFile file) throws IOException{

        String message = underWritingService.upload(file);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(message);
    }

    @GetMapping
    public ResponseEntity<List<Underwriting>> getAllUnderwritings(){
        return ResponseEntity.ok(underWritingService.getAllUnderWritings());
    }

    @PatchMapping("/activate/{underwriting-id}")
    public ResponseEntity<Underwriting> activate(@PathVariable("underwriting-id") Long id){
        Underwriting activatedUnderwriting = underWritingService.activateUnderwriting(id);
        return ResponseEntity.ok(activatedUnderwriting);
    }
}
