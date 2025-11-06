package com.ira.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "invoice_seq")
    @SequenceGenerator(name = "invoice_seq", sequenceName = "invoice_seq", allocationSize = 1)
    private Long invoiceId;
    private String invoiceNumber;
    private String customerName;
    private String customerEmail;
    private String description;
    private Double totalAmount;
    private LocalDate invoiceDate;
    private LocalDate dueDate;
    private String createdBy;
    private LocalDate createdDt = LocalDate.now();;
    private String updatedBy;
    private LocalDate updatedDt;
    private Boolean isRecurring = false;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User owner;
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceItem> items = new ArrayList<>();
}
