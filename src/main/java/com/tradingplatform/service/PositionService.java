package com.tradingplatform.service;

import com.tradingplatform.domain.Order;
import com.tradingplatform.domain.OrderSide;
import com.tradingplatform.domain.Position;
import com.tradingplatform.dto.PositionResponse;
import com.tradingplatform.repository.PositionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PositionService {
    private static final int PRICE_SCALE = 8;

    private final PositionRepository positionRepository;

    public PositionService(PositionRepository positionRepository) {
        this.positionRepository = positionRepository;
    }

    @Transactional
    public void applyExecution(Order order, BigDecimal executedQuantity, BigDecimal executionPrice) {
        Position position = positionRepository.findByAccountIdAndSymbol(order.getAccountId(), order.getSymbol())
                .orElseGet(() -> {
                    Position newPosition = new Position();
                    newPosition.setAccountId(order.getAccountId());
                    newPosition.setSymbol(order.getSymbol());
                    return newPosition;
                });

        BigDecimal currentQty = position.getQuantity();
        BigDecimal currentAvg = position.getAvgPrice();

        if (order.getSide() == OrderSide.BUY) {
            BigDecimal newQty = currentQty.add(executedQuantity);
            BigDecimal totalCost = currentAvg.multiply(currentQty).add(executionPrice.multiply(executedQuantity));
            BigDecimal newAvg = totalCost.divide(newQty, PRICE_SCALE, RoundingMode.HALF_UP);
            position.setQuantity(newQty);
            position.setAvgPrice(newAvg);
        } else {
            BigDecimal newQty = currentQty.subtract(executedQuantity);
            position.setQuantity(newQty);
            if (newQty.compareTo(BigDecimal.ZERO) == 0) {
                position.setAvgPrice(BigDecimal.ZERO);
            }
        }

        positionRepository.save(position);
    }

    @Transactional(readOnly = true)
    public List<PositionResponse> listPositions(String accountId) {
        return positionRepository.findByAccountId(accountId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private PositionResponse toResponse(Position position) {
        PositionResponse response = new PositionResponse();
        response.setId(position.getId());
        response.setAccountId(position.getAccountId());
        response.setSymbol(position.getSymbol());
        response.setQuantity(position.getQuantity());
        response.setAvgPrice(position.getAvgPrice());
        response.setUpdatedAt(position.getUpdatedAt());
        return response;
    }
}
