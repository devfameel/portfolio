package com.fameel.portfolio.repository;

import com.fameel.portfolio.entity.BlogPost;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BlogPostRepository extends JpaRepository<BlogPost, Long> {

    List<BlogPost> findByOwner_IdOrderByIdDesc(Long ownerId);

    Optional<BlogPost> findByIdAndOwner_Id(Long id, Long ownerId);
}
