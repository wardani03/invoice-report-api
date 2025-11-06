package com.ira.service;

import com.ira.config.SecurityUtil;
import com.ira.model.Invoice;
import com.ira.model.InvoiceItem;
import com.ira.model.User;
import com.ira.repository.InvoiceRepository;
import com.ira.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepo;
    private final UserRepository userRepo;
    private final PdfService pdfService;

    public InvoiceService(InvoiceRepository invoiceRepo, UserRepository userRepo, PdfService pdfService) {
        this.invoiceRepo = invoiceRepo;
        this.userRepo = userRepo;
        this.pdfService = pdfService;
    }

    public Invoice createInvoice(Invoice invoice) {
        User user = userRepo.findByUserId(SecurityUtil.getCurrentUserId());
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setOwner(user);
        return invoiceRepo.save(invoice);
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepo.findAll();
    }

    public List<Invoice> getInvoicesByMonth(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1).minusDays(1);
        return invoiceRepo.findByInvoiceDateBetween(start, end);
    }

    private User getCurrentUser() {
        User user = SecurityUtil.getCurrentUsername();
        return userRepo.findByUsername(user.getUsername())
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
    }

    public List<Invoice> getMyInvoices() {
        return invoiceRepo.findByOwner(getCurrentUser());
    }

    public Invoice getMyInvoiceById(Long id) {
        return invoiceRepo.findByInvoiceIdAndOwner(id, getCurrentUser())
                .orElseThrow(() -> new RuntimeException("Invoice tidak ditemukan atau bukan milik kamu"));
    }

    public String generateInvoiceHtml(Invoice invoice) {
        String template = pdfService.loadInvoiceTemplate();

        return template
                .replace("{{invoiceNumber}}", invoice.getInvoiceNumber())
                .replace("{{description}}", invoice.getDescription())
                .replace("{{amount}}", invoice.getTotalAmount().toString())
                .replace("{{owner}}", invoice.getOwner().getUsername());
    }

    public byte[] getInvoicePdf(Long id) {
        Invoice invoice = getMyInvoiceById(id);
        String html = generateInvoiceHtml(invoice);
        return pdfService.generateInvoicePdf(html);
    }

    private String buildItemRows(List<InvoiceItem> items) {
        StringBuilder rows = new StringBuilder();

        for (InvoiceItem item : items) {
            double lineTotal = item.getQty() * item.getPrice();

            rows.append("<tr>")
                    .append("<td>").append(item.getDescription()).append("</td>")
                    .append("<td>").append(item.getQty()).append("</td>")
                    .append("<td>").append(item.getPrice()).append("</td>")
                    .append("<td>").append(lineTotal).append("</td>")
                    .append("</tr>");
        }
        return rows.toString();
    }

    public String generatePremiumHtml(Invoice invoice) {
        String template = pdfService.loadInvoiceTemplatePremium();

        double subtotal = invoice.getItems()
                .stream()
                .mapToDouble(i -> i.getQty() * i.getPrice())
                .sum();

        double tax = subtotal * 0.11;
        double total = subtotal + tax;

        String rows = buildItemRows(invoice.getItems());

        return template
                .replace("{{logoUrl}}", "https://i.imgur.com/ZK8Q2.png")
                .replace("{{companyName}}", "InvoicePro Asia")
                .replace("{{companyAddress}}", "Jl. Mawar No. 10 - Jakarta")
                .replace("{{companyPhone}}", "+62 812-3456-7890")
                .replace("{{invoiceNumber}}", invoice.getInvoiceNumber())
                .replace("{{invoiceDate}}", invoice.getInvoiceDate().toString())
                .replace("{{owner}}", invoice.getOwner().getUsername())
                .replace("{{items}}", rows)
                .replace("{{subtotal}}", String.valueOf(subtotal))
                .replace("{{tax}}", String.valueOf(tax))
                .replace("{{total}}", String.valueOf(total));
    }

    public byte[] getInvoicePdfPremium(Long id) {
        Invoice invoice = getMyInvoiceById(id);
        String html = generatePremiumHtml(invoice);
        return pdfService.generateInvoicePdf(html);
    }

}
