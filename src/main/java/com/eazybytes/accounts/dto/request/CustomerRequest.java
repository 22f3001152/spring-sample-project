package com.eazybytes.accounts.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerRequest {

    @NotBlank(message = "name must not be blank")
    private String name;

    @NotBlank(message = "email must not be blank")
    @Email(message = "email must be a valid email address")
    private String email;

    @NotBlank(message = "mobileNumber must not be blank")
    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "mobileNumber must be a valid phone number with 7 to 15 digits, optional leading +")
    private String mobileNumber;
}
