package com.ira.service;

import com.ira.model.Invoice;
import com.ira.model.InvoiceItem;
import com.ira.repository.InvoiceRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@EnableScheduling
public class MonthlyReportScheduler {

    private final InvoiceRepository invoiceRepo;
    private final InvoiceService invoiceService;
    private final EmailService emailService;

    public MonthlyReportScheduler(InvoiceService invoiceService, EmailService emailService, InvoiceRepository invoiceRepo) {
        this.invoiceService = invoiceService;
        this.emailService = emailService;
        this.invoiceRepo = invoiceRepo;
    }

    @PostConstruct
    public void init() {
        System.out.println("Scheduler aktif: laporan bulanan akan dikirim otomatis");
    }

    // ✅ Run setiap tanggal 1 jam 00:05
    @Scheduled(cron = "0 5 0 1 * *")
    public void generateMonthlyInvoices() {

        List<Invoice> list = invoiceRepo.findByIsRecurringTrue();

        for (Invoice invoice : list) {

            // ✅ Duplicate invoice
            Invoice newInvoice = new Invoice();
            newInvoice.setInvoiceNumber(invoice.getInvoiceNumber() + "-" + System.currentTimeMillis());
            newInvoice.setDescription(invoice.getDescription());
            newInvoice.setTotalAmount(invoice.getTotalAmount());
            newInvoice.setOwner(invoice.getOwner());
            newInvoice.setIsRecurring(true);

            List<InvoiceItem> newItems = new ArrayList<>();

            for (InvoiceItem it : invoice.getItems()) {
                InvoiceItem item = new InvoiceItem();
                item.setDescription(it.getDescription());
                item.setQty(it.getQty());
                item.setPrice(it.getPrice());
                item.setInvoice(newInvoice);

                newItems.add(item);
            }

            newInvoice.setItems(newItems);

            Invoice saved = invoiceRepo.save(newInvoice);

            // ✅ Generate PDF Premium
            byte[] pdf = invoiceService.getInvoicePdfPremium(saved.getInvoiceId());

            // ✅ Send Email
            emailService.sendInvoiceWithPdf(
                    invoice.getCustomerEmail(), // email user
                    "Monthly Invoice - " + newInvoice.getInvoiceNumber(),
                    "Hi, here is your monthly invoice.",
                    pdf,
                    newInvoice.getInvoiceNumber() + ".pdf"
            );
        }
    }
}
