package com.chit.fund.chitFund.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.chit.fund.chitFund.domain.Payment;
import com.chit.fund.chitFund.domain.PaymentStatus;
import com.chit.fund.chitFund.dto.GroupDashboardRow;
import com.chit.fund.chitFund.dto.MonthProgress;
import com.chit.fund.chitFund.dto.MyMonthRow;
import com.chit.fund.chitFund.dto.PaymentCell;
import com.chit.fund.chitFund.dto.PaymentRow;
import com.chit.fund.chitFund.dto.PendingRow;
import com.chit.fund.chitFund.dto.ReceiptData;
import com.chit.fund.chitFund.dto.ReminderRow;

import jakarta.persistence.LockModeType;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    // one row per ACTIVE group, for its "current month" (the latest month whose due
    // date has passed)
    @Query("""
            select new com.chit.fund.chitFund.dto.GroupDashboardRow(
                g.id, g.name, pl.name, cm.monthNo, cm.dueDate, count(p),
                sum(case when p.status = com.chit.fund.chitFund.domain.PaymentStatus.PAID then 1 else 0 end),
                sum(p.amountPaid))
            from Payment p
                join p.groupMonth cm
                join cm.chitGroup g
                join g.plan pl
            where g.status = com.chit.fund.chitFund.domain.GroupStatus.ACTIVE
              and cm.monthNo = (select coalesce(max(m2.monthNo), 1) from GroupMonth m2
                                where m2.chitGroup = g and m2.dueDate <= :today)
            group by g.id, g.name, pl.name, cm.monthNo, cm.dueDate
            order by g.name
            """)
    List<GroupDashboardRow> findDashboardRows(LocalDate today);

    @Query("""
            select new com.chit.fund.chitFund.dto.PaymentRow(
                p.id, u.name, u.phone, gm.slotNo, p.amountDue, p.amountPaid, p.status, p.paidOn)
            from Payment p
                join p.groupMember gm
                join gm.user u
            where p.groupMonth.chitGroup.id = :groupId and p.groupMonth.monthNo = :monthNo
            order by gm.slotNo
            """)
    List<PaymentRow> findMonthRows(Long groupId, int monthNo);

    @Query("""
            select new com.chit.fund.chitFund.dto.MyMonthRow(
                m.monthNo, m.dueDate, m.payoutAmount, p.id, p.status, p.amountDue, p.amountPaid, p.paidOn)
            from Payment p
                join p.groupMonth m
                join p.groupMember gm
            where m.chitGroup.id = :groupId and gm.user.id = :userId
            order by m.monthNo
            """)
    List<MyMonthRow> findMyMonths(Long groupId, Long userId);

    @Query("""
            select new com.chit.fund.chitFund.dto.MonthProgress(
                m.monthNo, count(p),
                sum(case when p.status = com.chit.fund.chitFund.domain.PaymentStatus.PAID then 1 else 0 end))
            from Payment p join p.groupMonth m
            where m.chitGroup.id = :groupId
            group by m.monthNo
            order by m.monthNo
            """)
    List<MonthProgress> findMonthProgress(Long groupId);

    @Query("""
            select new com.chit.fund.chitFund.dto.PaymentCell(
                gm.slotNo, u.name, u.phone, m.monthNo, p.id, p.status, p.amountDue, p.amountPaid, p.paidOn)
            from Payment p
                join p.groupMonth m
                join p.groupMember gm
                join gm.user u
            where m.chitGroup.id = :groupId
            order by gm.slotNo, m.monthNo
            """)
    List<PaymentCell> findAllCells(Long groupId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payment p where p.id = :id")
    Optional<Payment> findByIdForUpdate(Long id);

    boolean existsByUtrNumberAndIdNot(String utrNumber, Long id);

    boolean existsByGroupMonthChitGroupIdAndStatusNot(Long groupId, PaymentStatus status);

    @Query(value = "select nextval('receipt_seq')", nativeQuery = true)
    long nextReceiptNumber();

    @Query("""
            select new com.chit.fund.chitFund.dto.PendingRow(
                p.id, g.name, m.monthNo, u.name, u.phone, p.amountDue, p.utrNumber)
            from Payment p
                join p.groupMonth m join m.chitGroup g
                join p.groupMember gm join gm.user u
            where p.status = com.chit.fund.chitFund.domain.PaymentStatus.PENDING_VERIFICATION
            order by g.name, m.monthNo
            """)
    List<PendingRow> findPendingVerification();

    @Query("""
            select new com.chit.fund.chitFund.dto.ReceiptData(
                u.id, p.receiptNo, g.name, u.name, u.phone, m.monthNo, m.dueDate,
                p.amountPaid, p.mode, p.utrNumber, p.paidOn)
            from Payment p
                join p.groupMonth m join m.chitGroup g
                join p.groupMember gm join gm.user u
            where p.id = :id and p.status = com.chit.fund.chitFund.domain.PaymentStatus.PAID
            """)
    Optional<ReceiptData> findReceiptData(Long id);

    @Query("""
            select new com.chit.fund.chitFund.dto.ReminderRow(
                p.id, u.phone, u.name, g.name, m.monthNo, m.dueDate, p.amountDue)
            from Payment p
                join p.groupMonth m join m.chitGroup g
                join p.groupMember gm join gm.user u
            where p.status in (com.chit.fund.chitFund.domain.PaymentStatus.PENDING,
                               com.chit.fund.chitFund.domain.PaymentStatus.REJECTED)
              and p.remindersEnabled = true
              and g.status = com.chit.fund.chitFund.domain.GroupStatus.ACTIVE
              and u.active = true
              and m.dueDate <= :remindFrom
              and not exists (select 1 from ReminderLog r
                              where r.paymentId = p.id
                                and r.status = com.chit.fund.chitFund.domain.ReminderStatus.SENT
                                and r.sentAt > :since)
            order by m.dueDate, g.name
            """)
    List<ReminderRow> findDueReminders(LocalDate remindFrom, LocalDateTime since);

    @Query("""
            select new com.chit.fund.chitFund.dto.ReminderRow(
                p.id, u.phone, u.name, g.name, m.monthNo, m.dueDate, p.amountDue)
            from Payment p
                join p.groupMonth m join m.chitGroup g
                join p.groupMember gm join gm.user u
            where g.id = :groupId and m.monthNo = :monthNo
              and p.status in (com.chit.fund.chitFund.domain.PaymentStatus.PENDING,
                               com.chit.fund.chitFund.domain.PaymentStatus.REJECTED)
              and u.active = true
            order by gm.slotNo
            """)
    List<ReminderRow> findUnpaidForMonth(Long groupId, int monthNo);
}
