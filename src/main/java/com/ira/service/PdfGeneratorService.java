package com.ira.service;

import com.ira.model.Invoice;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class PdfGeneratorService {

    public byte[] generateInvoicePdf(Invoice invoice) {
        try {
            Document document = new Document();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Paragraph title = new Paragraph("INVOICE #" + invoice.getInvoiceNumber(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.addCell(new PdfPCell(new Phrase("Customer Name")));
            table.addCell(new PdfPCell(new Phrase(invoice.getCustomerName())));
            table.addCell(new PdfPCell(new Phrase("Customer Email")));
            table.addCell(new PdfPCell(new Phrase(invoice.getCustomerEmail())));
            table.addCell(new PdfPCell(new Phrase("Total Amount")));
            table.addCell(new PdfPCell(new Phrase("Rp " + invoice.getTotalAmount())));
            table.addCell(new PdfPCell(new Phrase("Invoice Date")));
            table.addCell(new PdfPCell(new Phrase(invoice.getInvoiceDate().toString())));
            table.addCell(new PdfPCell(new Phrase("Due Date")));
            table.addCell(new PdfPCell(new Phrase(invoice.getDueDate().toString())));
            document.add(table);

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Gagal membuat PDF invoice", e);
        }
    }
}
