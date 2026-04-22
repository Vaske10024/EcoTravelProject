package org.example.financeservice.repository;

import org.example.financeservice.entity.Invoice;
import org.example.financeservice.enums.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @Query("""
        select i
        from Invoice i
        join fetch i.taxRate tr
        where (:bookingId is null or i.bookingId = :bookingId)
          and (:status is null or i.status = :status)
        order by i.id desc
        """)
    List<Invoice> findAllByFilters(@Param("bookingId") Long bookingId,
                                   @Param("status") InvoiceStatus status);

    boolean existsByTaxRate_Id(Long taxRateId);


    @Query("""
        select i
        from Invoice i
        join fetch i.taxRate tr
        where i.status <> org.example.financeservice.enums.InvoiceStatus.PAID
          and i.status <> org.example.financeservice.enums.InvoiceStatus.CANCELLED
        order by i.id desc
        """)
    List<Invoice> findAllActiveForStatusSync();
}