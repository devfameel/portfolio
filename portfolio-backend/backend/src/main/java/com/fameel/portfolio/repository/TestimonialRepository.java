package com.fameel.portfolio.repository;

import com.fameel.portfolio.entity.Testimonial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TestimonialRepository extends JpaRepository<Testimonial, Long> {

    List<Testimonial> findByOwner_IdOrderByIdDesc(Long ownerId);

    Optional<Testimonial> findByIdAndOwner_Id(Long id, Long ownerId);
}
