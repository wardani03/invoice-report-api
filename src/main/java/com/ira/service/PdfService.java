package com.ira.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

@Service
public class PdfService {

    public byte[] generateInvoicePdf(String html) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, outputStream);

            document.open();

            com.lowagie.text.html.simpleparser.HTMLWorker worker =
                    new com.lowagie.text.html.simpleparser.HTMLWorker(document);

            worker.parse(new StringReader(html));

            document.close();

            return outputStream.toByteArray();

        } catch (DocumentException | IOException e) {
            throw new RuntimeException("Gagal generate PDF: " + e.getMessage());
        }
    }

    public String loadInvoiceTemplate() {
        try {
            InputStream inputStream = new ClassPathResource("templates/invoice.html").getInputStream();
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Template tidak ditemukan");
        }
    }

    public String loadInvoiceTemplatePremium() {
        try {
            InputStream inputStream = new ClassPathResource("templates/invoice-premium.html").getInputStream();
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Template tidak ditemukan");
        }
    }
}
