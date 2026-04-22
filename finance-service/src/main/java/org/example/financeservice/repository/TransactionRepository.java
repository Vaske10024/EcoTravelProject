package org.example.financeservice.repository;

import org.example.financeservice.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByInvoiceIdOrderByTransactionDateDesc(Long invoiceId);

    @Query("select coalesce(sum(t.amount), 0) from Transaction t where t.invoice.id = :invoiceId")
    BigDecimal sumAmountByInvoiceId(@Param("invoiceId") Long invoiceId);

    boolean existsByInvoice_Id(Long invoiceId);

    boolean existsByPaymentMethod_Id(Long paymentMethodId);

    boolean existsByExternalTransactionIdIgnoreCase(String externalTransactionId);
}