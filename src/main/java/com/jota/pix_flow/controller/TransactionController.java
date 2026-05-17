package com.jota.pix_flow.controller;

import com.jota.pix_flow.dtos.request.TransactionRequestDTO;
import com.jota.pix_flow.dtos.response.TransactionResponseDTO;
import com.jota.pix_flow.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TransactionController {

    @Autowired
    private TransactionService service;

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponseDTO> transactionPost(@RequestBody TransactionRequestDTO dto){
        TransactionResponseDTO responseDTO = service.createTransfer(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponseDTO>> transactionGetList(){
        List<TransactionResponseDTO> responseDTOList = service.listTransactions();
        return ResponseEntity.status(HttpStatus.OK).body(responseDTOList);
    }
}
