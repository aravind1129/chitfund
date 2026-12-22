package com.chit.fund.chitFund.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SubmitUpiRequest(
        @NotBlank @Pattern(regexp = "\\d{12}", message = "UTR must be 12 digits") String utr) {
}
