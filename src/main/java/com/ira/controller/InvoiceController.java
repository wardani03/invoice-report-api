package com.ira.controller;


import com.ira.model.Invoice;
import com.ira.service.EmailService;
import com.ira.service.InvoiceService;
import com.ira.service.PdfGeneratorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final EmailService emailService;
    private final PdfGeneratorService pdfGeneratorService;

    public InvoiceController(InvoiceService invoiceService, EmailService emailService, PdfGeneratorService pdfGeneratorService) {
        this.invoiceService = invoiceService;
        this.emailService = emailService;
        this.pdfGeneratorService = pdfGeneratorService;
    }

    @PostMapping
    public Invoice createInvoice(@RequestBody Invoice invoice) {
        Invoice saved = invoiceService.createInvoice(invoice);

        byte[] pdfBytes = pdfGeneratorService.generateInvoicePdf(saved);
        emailService.sendInvoiceWithPdf(
                saved.getCustomerEmail(),
                "Invoice #" + saved.getInvoiceNumber(),
                "Hai " + saved.getCustomerName() + ",\nBerikut invoice kamu senilai Rp " + saved.getTotalAmount(),
                pdfBytes, "Invoice_" + saved.getInvoiceNumber() + ".pdf"
        );
        return saved;
    }

    @GetMapping
    public List<Invoice> getAll() {
        return invoiceService.getAllInvoices();
    }

    @GetMapping("/{id}")
    public Invoice detail(@PathVariable Long id) {
        return invoiceService.getMyInvoiceById(id);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        byte[] pdfBytes = invoiceService.getInvoicePdf(id);
        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "attachment; filename=invoice-" + id + ".pdf")
                .body(pdfBytes);
    }

    @GetMapping("/{id}/pdf-premium")
    public ResponseEntity<byte[]> downloadPremium(@PathVariable Long id) {
        byte[] pdfBytes = invoiceService.getInvoicePdfPremium(id);

        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "attachment; filename=invoice-premium-" + id + ".pdf")
                .body(pdfBytes);
    }

}
