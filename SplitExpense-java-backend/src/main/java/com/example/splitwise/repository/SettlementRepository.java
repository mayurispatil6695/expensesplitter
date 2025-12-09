package com.example.splitwise.repository;

import com.example.splitwise.model.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {

    List<Settlement> findByFromUserOrToUser(Long fromUser, Long toUser);

    List<Settlement> findByGroupId(Long groupId);
}
