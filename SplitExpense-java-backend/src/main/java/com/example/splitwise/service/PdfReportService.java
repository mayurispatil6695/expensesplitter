package com.example.splitwise.service;

import com.example.splitwise.model.Expense;
import com.example.splitwise.model.User;
import com.example.splitwise.repository.UserRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.util.List;

@Service
public class PdfReportService {

    private final UserRepository userRepo;

    public PdfReportService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public File generateUserReport(User user, List<Expense> expenses,
                                   double totalPaid, double totalOwed, double totalToReceive) {

        try {
            File file = File.createTempFile("report_" + user.getId(), ".pdf");

            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 20, Font.BOLD);
            Paragraph title = new Paragraph("Monthly Expense Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            document.add(new Paragraph("User: " + user.getName()));
            document.add(new Paragraph("Email: " + user.getEmail()));
            document.add(new Paragraph("Generated on: " + LocalDate.now()));
            document.add(new Paragraph(" "));

            Font sectionFont = new Font(Font.HELVETICA, 16, Font.BOLD);
            document.add(new Paragraph("Summary", sectionFont));
            document.add(new Paragraph("Total Paid: ₹" + totalPaid));
            document.add(new Paragraph("Total You Owe: ₹" + totalOwed));
            document.add(new Paragraph("Total Others Owe You: ₹" + totalToReceive));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Recent Expenses", sectionFont));

            PdfPTable table = new PdfPTable(4);
            table.addCell("Title");
            table.addCell("Amount");
            table.addCell("Paid By");
            table.addCell("Date");

            for (Expense e : expenses) {

                User payer = userRepo.findById(e.getCreatedBy()).orElse(null);

                table.addCell(e.getTitle());
                table.addCell("₹" + e.getTotalAmount());
                table.addCell(payer != null ? payer.getName() : "Unknown");
                table.addCell(e.getPaidAt() != null ? e.getPaidAt().toString() : "");
            }

            document.add(table);

            document.close();
            return file;

        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed: " + e.getMessage());
        }
    }
}
