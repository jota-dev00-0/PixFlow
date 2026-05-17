package com.jota.pix_flow.mapper;

import com.jota.pix_flow.dtos.request.AccountRequestDTO;
import com.jota.pix_flow.dtos.response.AccountResponseDTO;
import com.jota.pix_flow.entity.Account;
import org.hibernate.boot.internal.Target;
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
public interface AccountMapper {

    List<AccountResponseDTO> toListDto(List<Account> accounts);

    @Mapping(target = "balance", ignore = false)
    AccountResponseDTO toDto(Account account);

    @Mapping(target = "id", ignore = true)
    Account toEntity(AccountRequestDTO dto) ;
}
