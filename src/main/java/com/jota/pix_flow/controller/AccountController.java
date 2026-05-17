package com.jota.pix_flow.controller;

import com.jota.pix_flow.dtos.request.AccountRequestDTO;
import com.jota.pix_flow.dtos.response.AccountResponseDTO;
import com.jota.pix_flow.service.AccountService;
import org.hibernate.validator.constraints.ParameterScriptAssert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class AccountController {

    @Autowired
    private AccountService service;

    @PostMapping("/account")
    public ResponseEntity<AccountResponseDTO> postAccount(@RequestBody AccountRequestDTO dto){
        AccountResponseDTO responseDTO = service.createAccount(dto);
        return ResponseEntity.status(201).body(responseDTO);
    }

    @GetMapping("/account/{id}")
    public ResponseEntity<AccountResponseDTO> getAccount(@PathVariable Long id){
        AccountResponseDTO responseDTO = service.returnAccount(id);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/account")
    public ResponseEntity<List<AccountResponseDTO>> getAllAccounts(){
        List<AccountResponseDTO> dtoList = service.listAccount();
        return ResponseEntity.of(Optional.ofNullable(dtoList));
    }


}
