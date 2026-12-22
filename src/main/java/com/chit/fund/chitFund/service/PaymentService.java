package com.chit.fund.chitFund.service;

import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chit.fund.chitFund.domain.ChitGroup;
import com.chit.fund.chitFund.domain.GroupStatus;
import com.chit.fund.chitFund.domain.Payment;
import com.chit.fund.chitFund.domain.PaymentAudit;
import com.chit.fund.chitFund.domain.PaymentMode;
import com.chit.fund.chitFund.domain.PaymentStatus;
import com.chit.fund.chitFund.dto.PendingRow;
import com.chit.fund.chitFund.expection.ConflictException;
import com.chit.fund.chitFund.expection.NotFoundException;
import com.chit.fund.chitFund.repository.PaymentAuditRepository;
import com.chit.fund.chitFund.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final PaymentRepository payments;
    private final PaymentAuditRepository audit;

    @Value("${app.upi.vpa:}")
    private String vpa;
    @Value("${app.upi.payee:}")
    private String payee;

    /** Member submits a UPI transaction id. */
    @Transactional
    public void submitUpi(Long paymentId, Long userId, String utr) {
        Payment p = payments.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
        if (!p.getGroupMember().getUser().getId().equals(userId)) {
            throw new NotFoundException("Payment not found"); // not yours: looks like it doesn't exist
        }
        if (p.getStatus() != PaymentStatus.PENDING && p.getStatus() != PaymentStatus.REJECTED) {
            throw new ConflictException("This payment is already " + p.getStatus());
        }
        if (payments.existsByUtrNumberAndIdNot(utr, p.getId())) {
            throw new IllegalArgumentException("This transaction id has already been used");
        }
        PaymentStatus from = p.getStatus();
        p.setUtrNumber(utr);
        p.setMode(PaymentMode.UPI);
        p.setStatus(PaymentStatus.PENDING_VERIFICATION);
        record(p, "SUBMITTED", from, userId, null);
    }

    /** Admin marks paid: offline, or approves a submitted UPI payment. */
    @Transactional
    public void markPaid(Long paymentId, Long adminId, PaymentMode mode, String reference, LocalDate paidOn) {
        Payment p = payments.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
        if (p.getStatus() == PaymentStatus.PAID) {
            throw new ConflictException("Payment is already marked paid");
        }
        LocalDate today = LocalDate.now(IST);
        if (paidOn != null && paidOn.isAfter(today)) {
            throw new IllegalArgumentException("Paid date cannot be in the future");
        }

        PaymentStatus from = p.getStatus();
        if (from != PaymentStatus.PENDING_VERIFICATION) { // when approving, keep the member's UPI details
            p.setMode(mode);
            if (reference != null && !reference.isBlank()) {
                if (payments.existsByUtrNumberAndIdNot(reference.trim(), p.getId())) {
                    throw new IllegalArgumentException("This reference has already been used");
                }
                p.setUtrNumber(reference.trim());
            }
        }
        p.setStatus(PaymentStatus.PAID);
        p.setAmountPaid(p.getAmountDue());
        p.setPaidOn(paidOn != null ? paidOn : today);
        p.setReceiptNo("RCPT-%d-%06d".formatted(today.getYear(), payments.nextReceiptNumber()));
        record(p, "PAID", from, adminId, null);

        ChitGroup group = p.getGroupMonth().getChitGroup();
        if (!payments.existsByGroupMonthChitGroupIdAndStatusNot(group.getId(), PaymentStatus.PAID)) {
            group.setStatus(GroupStatus.COMPLETED);
        }
    }

    @Transactional
    public void reject(Long paymentId, Long adminId, String reason) {
        Payment p = payments.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
        if (p.getStatus() != PaymentStatus.PENDING_VERIFICATION) {
            throw new ConflictException("Only submitted payments can be rejected");
        }
        PaymentStatus from = p.getStatus();
        p.setStatus(PaymentStatus.REJECTED);
        p.setUtrNumber(null); // lets the member correct and resubmit
        record(p, "REJECTED", from, adminId, reason);
    }

    @Transactional(readOnly = true)
    public List<PendingRow> pendingVerification() {
        return payments.findPendingVerification();
    }

    @Transactional(readOnly = true)
    public Map<String, String> upiLink(Long paymentId, Long userId) {
        Payment p = payments.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
        if (!p.getGroupMember().getUser().getId().equals(userId)) {
            throw new NotFoundException("Payment not found");
        }
        if (p.getStatus() != PaymentStatus.PENDING && p.getStatus() != PaymentStatus.REJECTED) {
            throw new ConflictException("Nothing to pay on this payment");
        }
        String note = "Chit " + p.getGroupMonth().getChitGroup().getName()
                + " month " + p.getGroupMonth().getMonthNo();
        String link = "upi://pay?pa=" + enc(vpa) + "&pn=" + enc(payee)
                + "&am=" + p.getAmountDue().setScale(2, RoundingMode.HALF_UP).toPlainString()
                + "&cu=INR&tn=" + enc(note);
        return Map.of("link", link, "amount", p.getAmountDue().toPlainString());
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private void record(Payment p, String action, PaymentStatus from, Long actorId, String note) {
        PaymentAudit a = new PaymentAudit();
        a.setPaymentId(p.getId());
        a.setAction(action);
        a.setFromStatus(from);
        a.setToStatus(p.getStatus());
        a.setActorUserId(actorId);
        a.setNote(note);
        a.setCreatedAt(LocalDateTime.now());
        audit.save(a);
    }
}
