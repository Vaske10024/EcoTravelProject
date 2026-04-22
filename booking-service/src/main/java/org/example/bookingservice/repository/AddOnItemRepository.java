package org.example.bookingservice.repository;

import org.example.bookingservice.entity.AddOnItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddOnItemRepository extends JpaRepository<AddOnItem, Long> {
}
