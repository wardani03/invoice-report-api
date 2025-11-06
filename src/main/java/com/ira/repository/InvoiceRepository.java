package com.ira.repository;

import com.ira.model.Invoice;
import com.ira.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByInvoiceDateBetween(LocalDate start, LocalDate end);

    List<Invoice> findByOwner(User user);

    Optional<Invoice> findByInvoiceIdAndOwner(Long id, User user);

    List<Invoice> findByIsRecurringTrue();
}
