package com.jota.pix_flow.mapper;

import com.jota.pix_flow.dtos.request.TransactionRequestDTO;
import com.jota.pix_flow.dtos.response.TransactionResponseDTO;
import com.jota.pix_flow.entity.Account;
import com.jota.pix_flow.entity.Transaction;
import org.mapstruct.Builder;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        builder = @Builder(disableBuilder = true)
)
public interface TransactionMapper {

    List<TransactionResponseDTO> toListDto(List<Transaction> transactions);

    TransactionResponseDTO toDto(Transaction transaction);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "transactionId", ignore = true)
    Transaction toEntity(TransactionRequestDTO dto);
}
