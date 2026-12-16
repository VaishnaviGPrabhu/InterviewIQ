package com.interviewiq.repository;

import com.interviewiq.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TopicRepository extends JpaRepository<Topic, Long> {
    List<Topic> findAllByOrderByNameAsc();
    Optional<Topic> findBySlug(String slug);
}
