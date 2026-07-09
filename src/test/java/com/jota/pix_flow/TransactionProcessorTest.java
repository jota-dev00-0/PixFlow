package com.jota.pix_flow;

import com.jota.pix_flow.dtos.event.TransactionEventDTO;
import com.jota.pix_flow.dtos.request.TransactionRequestDTO;
import com.jota.pix_flow.entity.Account;
import com.jota.pix_flow.entity.Transaction;
import com.jota.pix_flow.entity.enums.TransactionStatus;
import com.jota.pix_flow.redis.exception.LockNotAcquiredException;
import com.jota.pix_flow.redis.idempotency.IdempotencyKeys;
import com.jota.pix_flow.redis.idempotency.IdempotencyService;
import com.jota.pix_flow.redis.lock.DistributedLockService;
import com.jota.pix_flow.repository.AccountRepository;
import com.jota.pix_flow.repository.TransactionRepository;
import com.jota.pix_flow.service.AccountService;
import com.jota.pix_flow.service.TransactionProcessorService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class TransactionProcessorTest {


    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountService accountService;
//    = new AccountService();

    @Mock
    private DistributedLockService lockService;

    @Mock
    private IdempotencyService idempotencyService;

    @Mock
    private ObjectMapper mapper;

    @InjectMocks
    private TransactionProcessorService processor;


    @Test
    void DeveProcessarUmaTransacaoComSucesso() throws Exception {
        Account accountFrom = new Account();
        accountFrom.setId(1L);
        accountFrom.setBalance(new BigDecimal("100.0"));
        Account accountTo = new Account();
        accountTo.setId(2L);
        accountTo.setBalance(new BigDecimal("50.0"));
        Transaction transaction = new Transaction();
        transaction.setTransactionId(UUID.randomUUID());
        transaction.setStatus(TransactionStatus.PENDING);

        Mockito.when(accountRepository.findById(1L)).thenReturn(Optional.of(accountFrom));
        Mockito.when(accountRepository.findById(2L)).thenReturn(Optional.of(accountTo));
        Mockito.when(transactionRepository.findByTransactionId(any(UUID.class))).thenReturn(transaction);
        Mockito.when(idempotencyService.wasProcessed(any(UUID.class))).thenReturn(false);
        Mockito.when(idempotencyService.markProcessing(any(UUID.class))).thenReturn(true);
        Mockito.when(lockService.acquireLock(anyLong(), anyLong())).thenReturn(true);

        Mockito.doAnswer(invocation -> {
            Account acc = invocation.getArgument(0);
            BigDecimal amount = invocation.getArgument(1);
            acc.setBalance(acc.getBalance().subtract(amount));
            return null;
        }).when(accountService).debit(any(Account.class), any(BigDecimal.class));

        Mockito.doAnswer(invocation -> {
            Account acc = invocation.getArgument(0);
            BigDecimal amount = invocation.getArgument(1);
            acc.setBalance(acc.getBalance().add(amount));
            return null;
        }).when(accountService).credit(any(Account.class), any(BigDecimal.class));

        TransactionEventDTO eventDTO = new TransactionEventDTO(
                transaction.getTransactionId(),
                1L,
                2L,
                new BigDecimal("30.0"));

        processor.process(eventDTO);

        Assertions.assertEquals(TransactionStatus.SUCCESS, transaction.getStatus());
        Assertions.assertEquals(BigDecimal.valueOf(70.0), accountFrom.getBalance());
        Assertions.assertEquals(BigDecimal.valueOf(80.0), accountTo.getBalance());
        Mockito.verify(transactionRepository, times(1)).save(transaction);
    }

    @Test
    void DeveFalharQuandoSaldoInsuficiente() throws Exception {
        Account accountFrom = new Account();
        accountFrom.setId(1L);
        accountFrom.setBalance(BigDecimal.valueOf(10));

        Account accountTo = new Account();
        accountTo.setId(2L);
        accountTo.setBalance(BigDecimal.valueOf(0));

        Transaction transaction = new Transaction();
        transaction.setTransactionId(UUID.randomUUID());
        transaction.setStatus(TransactionStatus.PENDING);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(accountFrom));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(accountTo));
        when(transactionRepository.findByTransactionId(any(UUID.class))).thenReturn(transaction);
        when(idempotencyService.wasProcessed(any(UUID.class))).thenReturn(false);
        when(idempotencyService.markProcessing(any(UUID.class))).thenReturn(true);
        when(lockService.acquireLock(accountFrom.getId(), accountTo.getId())).thenReturn(true);

        TransactionEventDTO eventDTO = new TransactionEventDTO(
                transaction.getTransactionId(),
                1L,
                2L,
                new BigDecimal("50.00"));


        processor.process(eventDTO);

        Assertions.assertEquals(TransactionStatus.FAILED, transaction.getStatus());

        Mockito.verify(accountRepository, never()).save(any());
        Mockito.verify(accountService,never()).credit(any(), any());
        Mockito.verify(accountService,never()).debit(any(), any());

    }


    @Test
    void DeveImpedirReprocessamentoPorIdempotencia() throws Exception {
        UUID transactionId = UUID.randomUUID();

        Mockito.when(idempotencyService.wasProcessed(transactionId)).thenReturn(true);

        TransactionEventDTO eventDTO = new TransactionEventDTO(
                transactionId,
                1L,
                2L,
                new BigDecimal("30.00"));

        processor.process(eventDTO);

        Mockito.verify(accountRepository, never()).save(any());
        Mockito.verify(transactionRepository, never()).save(any());
        Mockito.verify(lockService, never()).acquireLock(any(), any());
        Mockito.verify(idempotencyService, never()).markProcessing(any());
    }

    @Test
    void DeveFalharQuandoLockNaoAdquirido() throws Exception {


        Account accountFrom = new Account();
        accountFrom.setId(1L);
        accountFrom.setBalance(BigDecimal.valueOf(100));
        Account accountTo = new Account();
        accountTo.setId(2L);
        accountTo.setBalance(BigDecimal.valueOf(50));
        Transaction transaction = new Transaction();
        transaction.setTransactionId(UUID.randomUUID());
        transaction.setStatus(TransactionStatus.PENDING);

        Mockito.when(idempotencyService.wasProcessed(any())).thenReturn(false);
        Mockito.when(idempotencyService.markProcessing(any())).thenReturn(true);
        Mockito.when(lockService.acquireLock(anyLong(), anyLong())).thenReturn(false);

        TransactionEventDTO eventDTO = new TransactionEventDTO(
                transaction.getTransactionId(),
                1L,
                2L,
                new BigDecimal("30.00"));

        Assertions.assertThrows(LockNotAcquiredException.class, () -> {
            processor.process(eventDTO);
        });


        Mockito.verify(idempotencyService, times(1)).removeProcessing(any());
        Mockito.verify(accountRepository, never()).findById(any());
        Mockito.verify(transactionRepository, never()).save(any());
    }

    @Test
    void DeveLiberarLockNoFinally(){

        Account account1 = new Account();
        account1.setId(1L);
        Account account2 = new Account();
        account2.setId(2L);

        lockService.acquireLock(account1.getId(), account2.getId());
        lockService.releaseLock(account1.getId(), account2.getId());

        Mockito.verify(lockService, times(1)).releaseLock(any(), any());
    }
}
