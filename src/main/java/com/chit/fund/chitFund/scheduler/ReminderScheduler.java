package com.chit.fund.chitFund.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.chit.fund.chitFund.service.ReminderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReminderScheduler {

    private final ReminderService reminders;

    @Scheduled(cron = "${app.reminder.cron:0 0 9 * * *}", zone = "Asia/Kolkata")
    public void run() {
        int n = reminders.sendDueReminders();
        log.info("Reminder job finished: {} reminder(s) processed", n);
    }
}