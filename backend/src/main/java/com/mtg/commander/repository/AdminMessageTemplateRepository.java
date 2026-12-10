package com.mtg.commander.repository;

import com.mtg.commander.model.AdminMessageTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdminMessageTemplateRepository extends JpaRepository<AdminMessageTemplate, Long> {
    List<AdminMessageTemplate> findAllByOrderByIdAsc();
}
