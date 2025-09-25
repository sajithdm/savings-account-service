package co.nz.mcrd.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateAccountRequest(
        @NotBlank(message = "customerName is required")
        String customerName,

        String nickName
) {}
