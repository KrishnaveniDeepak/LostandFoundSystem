package org.example.repository;
import org.example.model.FoundItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FoundItemRepository extends JpaRepository<FoundItem, Long> {
    List<FoundItem> findByUserEmail(String userEmail);

    List<FoundItem> findByLocation(String adminLocation);
}