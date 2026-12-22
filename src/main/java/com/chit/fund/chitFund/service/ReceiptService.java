package com.chit.fund.chitFund.service;

import java.io.ByteArrayOutputStream;
import java.math.RoundingMode;

import org.openpdf.text.Chunk;
import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chit.fund.chitFund.dto.Receipt;
import com.chit.fund.chitFund.dto.ReceiptData;
import com.chit.fund.chitFund.expection.NotFoundException;
import com.chit.fund.chitFund.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReceiptService {

    private final PaymentRepository payments;

    @Value("${app.business.name:Chit Fund}")
    private String businessName;

    @Transactional(readOnly = true)
    public Receipt build(Long paymentId, Long requesterId, boolean admin) {
        ReceiptData d = payments.findReceiptData(paymentId)
                .orElseThrow(() -> new NotFoundException("Receipt not found")); // unpaid, or no such payment
        if (!admin && !d.userId().equals(requesterId)) {
            throw new NotFoundException("Receipt not found"); // someone else's
        }
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A5);
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(new Paragraph(businessName, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            doc.add(new Paragraph("PAYMENT RECEIPT", FontFactory.getFont(FontFactory.HELVETICA, 12)));
            doc.add(Chunk.NEWLINE);

            PdfPTable t = new PdfPTable(2);
            t.setWidthPercentage(100);
            row(t, "Receipt no", d.receiptNo());
            row(t, "Group", d.groupName());
            row(t, "Member", d.memberName());
            row(t, "Month", String.valueOf(d.monthNo()));
            row(t, "Due date", d.dueDate().toString());
            row(t, "Amount paid", "Rs. " + d.amountPaid().setScale(2, RoundingMode.HALF_UP));
            row(t, "Mode", d.mode() == null ? "-" : d.mode().name());
            row(t, "Reference", d.reference() == null ? "-" : d.reference());
            row(t, "Paid on", d.paidOn().toString());
            doc.add(t);
            doc.close();
            return new Receipt("receipt-" + d.receiptNo() + ".pdf", out.toByteArray());
        } catch (DocumentException e) {
            throw new IllegalStateException("Could not build the receipt", e);
        }
    }

    private static void row(PdfPTable t, String label, String value) {
        t.addCell(new Phrase(label, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
        t.addCell(new Phrase(value, FontFactory.getFont(FontFactory.HELVETICA, 10)));
    }
}
