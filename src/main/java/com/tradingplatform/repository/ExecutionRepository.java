package com.tradingplatform.repository;

import com.tradingplatform.domain.Execution;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExecutionRepository extends JpaRepository<Execution, Long> {
    List<Execution> findByOrderId(Long orderId);
}
