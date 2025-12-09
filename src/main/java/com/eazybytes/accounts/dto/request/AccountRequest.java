package com.eazybytes.accounts.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountRequest {

    @NotNull(message = "customerId must not be null")
    private Integer customerId;

    @NotBlank(message = "accountType must not be blank")
    private String accountType;

    @NotBlank(message = "branchAddress must not be blank")
    private String branchAddress;
}
