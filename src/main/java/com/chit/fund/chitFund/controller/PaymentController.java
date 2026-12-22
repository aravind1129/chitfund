package com.chit.fund.chitFund.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.chit.fund.chitFund.dto.MarkPaidRequest;
import com.chit.fund.chitFund.dto.PendingRow;
import com.chit.fund.chitFund.dto.Receipt;
import com.chit.fund.chitFund.dto.RejectRequest;
import com.chit.fund.chitFund.dto.SubmitUpiRequest;
import com.chit.fund.chitFund.service.PaymentService;
import com.chit.fund.chitFund.service.ReceiptService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService payments;
    private final ReceiptService receipts;

    @PostMapping("/api/me/payments/{id}/submit-upi")
    public Map<String, String> submitUpi(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SubmitUpiRequest r) {
        payments.submitUpi(id, Long.valueOf(jwt.getSubject()), r.utr());
        return Map.of("message", "Submitted. Waiting for admin verification");
    }

    @PostMapping("/api/admin/payments/{id}/mark-paid")
    public Map<String, String> markPaid(@PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody MarkPaidRequest r) {
        payments.markPaid(id, Long.valueOf(jwt.getSubject()), r.mode(), r.reference(), r.paidOn());
        return Map.of("message", "Payment marked as paid");
    }

    @PostMapping("/api/admin/payments/{id}/reject")
    public Map<String, String> reject(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody RejectRequest r) {
        payments.reject(id, Long.valueOf(jwt.getSubject()), r.reason());
        return Map.of("message", "Payment rejected");
    }

    @GetMapping("/api/admin/payments/pending-verification")
    public List<PendingRow> pending() {
        return payments.pendingVerification();
    }

    @GetMapping("/api/me/payments/{id}/upi-link")
    public Map<String, String> upiLink(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return payments.upiLink(id, Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/api/me/payments/{id}/receipt")
    public ResponseEntity<byte[]> myReceipt(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return pdf(receipts.build(id, Long.valueOf(jwt.getSubject()), false));
    }

    @GetMapping("/api/admin/payments/{id}/receipt")
    public ResponseEntity<byte[]> anyReceipt(@PathVariable Long id) {
        return pdf(receipts.build(id, null, true));
    }

    private ResponseEntity<byte[]> pdf(Receipt r) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + r.fileName() + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(r.bytes());
    }
}
