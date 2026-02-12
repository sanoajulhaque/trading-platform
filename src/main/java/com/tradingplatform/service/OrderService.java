package com.tradingplatform.service;

import com.tradingplatform.domain.Order;
import com.tradingplatform.domain.OrderStatus;
import com.tradingplatform.domain.OrderType;
import com.tradingplatform.dto.OrderRequest;
import com.tradingplatform.dto.OrderResponse;
import com.tradingplatform.exception.BadRequestException;
import com.tradingplatform.exception.NotFoundException;
import com.tradingplatform.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        if (request.getType() == OrderType.LIMIT && request.getPrice() == null) {
            throw new BadRequestException("Limit orders require price");
        }
        if (request.getType() == OrderType.MARKET && request.getPrice() != null) {
            throw new BadRequestException("Market orders must not include price");
        }
        orderRepository.findByClientOrderId(request.getClientOrderId())
                .ifPresent(existing -> {
                    throw new BadRequestException("clientOrderId already exists");
                });

        Order order = new Order();
        order.setAccountId(request.getAccountId());
        order.setClientOrderId(request.getClientOrderId());
        order.setSymbol(request.getSymbol());
        order.setSide(request.getSide());
        order.setType(request.getType());
        order.setQuantity(request.getQuantity());
        order.setPrice(request.getPrice());
        order.setFilledQuantity(BigDecimal.ZERO);
        order.setStatus(OrderStatus.NEW);

        Order saved = orderRepository.save(order);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        Long orderId = Objects.requireNonNull(id, "id");
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders() {
        return orderRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse cancelOrder(Long id) {
        Long orderId = Objects.requireNonNull(id, "id");
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        if (order.getStatus() == OrderStatus.FILLED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Order cannot be cancelled");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return toResponse(order);
    }

    public OrderResponse toResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setAccountId(order.getAccountId());
        response.setClientOrderId(order.getClientOrderId());
        response.setSymbol(order.getSymbol());
        response.setSide(order.getSide());
        response.setType(order.getType());
        response.setQuantity(order.getQuantity());
        response.setPrice(order.getPrice());
        response.setFilledQuantity(order.getFilledQuantity());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        return response;
    }
}
