package com.ira.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "invoice_items")
public class InvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "invoice_item_seq")
    @SequenceGenerator(name = "invoice_item_seq", sequenceName = "invoice_item_seq", allocationSize = 1)
    private Long invoiceItemId;
    private String description;
    private Integer qty;
    private Double price;
    private String createdBy;
    private LocalDate createdDt = LocalDate.now();;
    private String updatedBy;
    private LocalDate updatedDt;

    @ManyToOne
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;
}
