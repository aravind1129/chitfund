package com.chit.fund.chitFund.service;

import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.chit.fund.chitFund.domain.ReminderLog;
import com.chit.fund.chitFund.domain.ReminderStatus;
import com.chit.fund.chitFund.dto.ReminderRow;
import com.chit.fund.chitFund.repository.PaymentRepository;
import com.chit.fund.chitFund.repository.ReminderLogRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final PaymentRepository payments;
    private final ReminderLogRepository logs;
    private final NotificationService notifier;

    @Value("${app.reminder.lead-days:2}")
    private int leadDays;
    @Value("${app.reminder.interval-days:2}")
    private int intervalDays;

    // NOT @Transactional on purpose: each log row commits on its own,
    // so one failed SMS can't roll back the records of the others.
    public int sendDueReminders() {
        LocalDate today = LocalDate.now(IST);
        // "recent" = sent on one of the last (intervalDays - 1) days or today, so a job
        // that runs at
        // the same time every day sends exactly every intervalDays days
        LocalDateTime since = today.minusDays(intervalDays - 1L).atStartOfDay();

        List<ReminderRow> due = payments.findDueReminders(today.plusDays(leadDays), since);
        due.forEach(r -> sendOne(r, today));
        return due.size();
    }

    public int remindMonth(Long groupId, int monthNo) {
        LocalDate today = LocalDate.now(IST);
        List<ReminderRow> rows = payments.findUnpaidForMonth(groupId, monthNo);
        rows.forEach(r -> sendOne(r, today));
        return rows.size();
    }

    private void sendOne(ReminderRow r, LocalDate today) {
        String text = message(r, today);

        ReminderLog entry = new ReminderLog();
        entry.setPaymentId(r.paymentId());
        entry.setStatus(ReminderStatus.QUEUED); // written before sending, so a crash leaves a trace
        entry.setMessage(text);
        entry.setSentAt(LocalDateTime.now(IST));
        logs.save(entry);

        try {
            notifier.send(r.phone(), text);
            entry.setStatus(ReminderStatus.SENT);
        } catch (Exception e) {
            entry.setStatus(ReminderStatus.FAILED);
            entry.setError(e.getMessage() == null ? e.getClass().getSimpleName()
                    : e.getMessage().substring(0, Math.min(190, e.getMessage().length())));
            log.warn("Reminder failed for payment {}: {}", r.paymentId(), e.getMessage());
        }
        logs.save(entry);
    }

    private String message(ReminderRow r, LocalDate today) {
        long late = ChronoUnit.DAYS.between(r.dueDate(), today);
        String amount = "Rs. " + r.amountDue().setScale(0, RoundingMode.HALF_UP);
        String what = amount + " for " + r.groupName() + ", month " + r.monthNo();
        if (late > 0) {
            return "Reminder: your payment of " + what + " was due on " + r.dueDate()
                    + " (" + late + " day(s) ago). Please pay and submit the UPI reference in the app.";
        } else if (late == 0) {
            return "Reminder: your payment of " + what
                    + " is due today. Please pay and submit the UPI reference in the app.";
        }
        return "Reminder: your payment of " + what + " is due on " + r.dueDate() + ".";
    }
}
