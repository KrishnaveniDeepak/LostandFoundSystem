package org.example.repository;

import org.example.model.Login;
import org.example.model.LostItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LostItemRepository extends JpaRepository<LostItem, Long> {
    List<LostItem> findByUserEmail(String userEmail);



}