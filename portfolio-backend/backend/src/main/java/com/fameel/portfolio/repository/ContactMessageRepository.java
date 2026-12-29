package com.fameel.portfolio.repository;

import com.fameel.portfolio.entity.ContactMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {

    Page<ContactMessage> findByOwner_IdOrderByReceivedAtDescIdDesc(Long ownerId, Pageable pageable);
}
