package org.example.bookingservice.repository;

import org.example.bookingservice.entity.Booking;
import org.example.bookingservice.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("""
        select b
        from Booking b
        join fetch b.guest g
        join fetch b.cancellationPolicy cp
        where (:guestId is null or g.id = :guestId)
          and (:unitId is null or b.unitId = :unitId)
          and (:status is null or b.status = :status)
        order by b.startDate desc
        """)
    List<Booking> findAllByFilters(@Param("guestId") Long guestId,
                                   @Param("unitId") Long unitId,
                                   @Param("status") BookingStatus status);

    @Query("""
        select case when count(b) > 0 then true else false end
        from Booking b
        where b.unitId = :unitId
          and b.status <> org.example.bookingservice.enums.BookingStatus.CANCELLED
          and b.startDate < :endDate
          and b.endDate > :startDate
          and (:excludeBookingId is null or b.id <> :excludeBookingId)
        """)
    boolean existsOverlappingBooking(@Param("unitId") Long unitId,
                                     @Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate,
                                     @Param("excludeBookingId") Long excludeBookingId);

    boolean existsByGuest_Id(Long guestId);

    boolean existsByCancellationPolicy_Id(Long policyId);
}
