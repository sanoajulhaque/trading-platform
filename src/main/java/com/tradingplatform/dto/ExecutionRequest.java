package com.tradingplatform.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class ExecutionRequest {
    @NotNull
    private Long orderId;

    @NotNull
    @DecimalMin("0.00000001")
    @Digits(integer = 11, fraction = 8)
    private BigDecimal executedQuantity;

    @NotNull
    @DecimalMin("0.00000001")
    @Digits(integer = 11, fraction = 8)
    private BigDecimal executionPrice;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public BigDecimal getExecutedQuantity() {
        return executedQuantity;
    }

    public void setExecutedQuantity(BigDecimal executedQuantity) {
        this.executedQuantity = executedQuantity;
    }

    public BigDecimal getExecutionPrice() {
        return executionPrice;
    }

    public void setExecutionPrice(BigDecimal executionPrice) {
        this.executionPrice = executionPrice;
    }
}
