package co.nz.mcrd.dto;

public record AccountResponse(
        Long id,
        String accountNumber,
        String customerName,
        String nickName
) {
}
