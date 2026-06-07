package com.jota.pix_flow.controller;

import com.jota.pix_flow.dtos.request.TransactionRequestDTO;
import com.jota.pix_flow.dtos.response.TransactionResponseDTO;
import com.jota.pix_flow.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class TransactionController {

    @Autowired
    private TransactionService service;

    @PostMapping("/transfers")
    public ResponseEntity<TransactionResponseDTO> transfer(
            @RequestHeader("Idempotency-Key") UUID idempotencyKey,
            @RequestBody TransactionRequestDTO dto){
        TransactionResponseDTO responseDTO = service.createTransfer(dto, idempotencyKey);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(responseDTO);
    }

    @GetMapping("/transactions/{transactionId}")
    public ResponseEntity<TransactionResponseDTO> transactionGet (
            @PathVariable("transactionId") UUID transactionId){

        TransactionResponseDTO responseDTO = service.returnTransaction(transactionId);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponseDTO>> transactionGetList(){
        List<TransactionResponseDTO> responseDTOList = service.listTransactions();
        return ResponseEntity.status(HttpStatus.OK).body(responseDTOList);
    }
}
