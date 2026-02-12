package com.tradingplatform.repository;

import com.tradingplatform.domain.Order;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByClientOrderId(String clientOrderId);
}
