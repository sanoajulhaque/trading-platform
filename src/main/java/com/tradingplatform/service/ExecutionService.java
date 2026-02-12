package com.tradingplatform.service;

import com.tradingplatform.domain.Execution;
import com.tradingplatform.domain.Order;
import com.tradingplatform.domain.OrderStatus;
import com.tradingplatform.dto.ExecutionRequest;
import com.tradingplatform.dto.ExecutionResponse;
import com.tradingplatform.exception.BadRequestException;
import com.tradingplatform.exception.NotFoundException;
import com.tradingplatform.repository.ExecutionRepository;
import com.tradingplatform.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExecutionService {
    private final ExecutionRepository executionRepository;
    private final OrderRepository orderRepository;
    private final PositionService positionService;

    public ExecutionService(ExecutionRepository executionRepository,
                            OrderRepository orderRepository,
                            PositionService positionService) {
        this.executionRepository = executionRepository;
        this.orderRepository = orderRepository;
        this.positionService = positionService;
    }

    @Transactional
    public ExecutionResponse createExecution(ExecutionRequest request) {
        Long orderId = Objects.requireNonNull(request.getOrderId(), "orderId");
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.REJECTED) {
            throw new BadRequestException("Order is not executable");
        }

        BigDecimal remaining = order.getQuantity().subtract(order.getFilledQuantity());
        if (request.getExecutedQuantity().compareTo(remaining) > 0) {
            throw new BadRequestException("Executed quantity exceeds remaining quantity");
        }

        Execution execution = new Execution();
        execution.setOrder(order);
        execution.setExecutedQuantity(request.getExecutedQuantity());
        execution.setExecutionPrice(request.getExecutionPrice());

        Execution saved = executionRepository.save(execution);

        BigDecimal newFilled = order.getFilledQuantity().add(request.getExecutedQuantity());
        order.setFilledQuantity(newFilled);
        if (newFilled.compareTo(order.getQuantity()) == 0) {
            order.setStatus(OrderStatus.FILLED);
        } else {
            order.setStatus(OrderStatus.PARTIALLY_FILLED);
        }

        positionService.applyExecution(order, request.getExecutedQuantity(), request.getExecutionPrice());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ExecutionResponse> listExecutions(Long orderId) {
        return executionRepository.findByOrderId(orderId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ExecutionResponse toResponse(Execution execution) {
        ExecutionResponse response = new ExecutionResponse();
        response.setId(execution.getId());
        response.setOrderId(execution.getOrder().getId());
        response.setExecutedQuantity(execution.getExecutedQuantity());
        response.setExecutionPrice(execution.getExecutionPrice());
        response.setExecutedAt(execution.getExecutedAt());
        return response;
    }
}
