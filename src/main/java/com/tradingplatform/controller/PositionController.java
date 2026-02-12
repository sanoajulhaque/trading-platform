package com.tradingplatform.controller;

import com.tradingplatform.dto.PositionResponse;
import com.tradingplatform.service.PositionService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/positions")
public class PositionController {
    private final PositionService positionService;

    public PositionController(PositionService positionService) {
        this.positionService = positionService;
    }

    @GetMapping
    public List<PositionResponse> list(@RequestParam String accountId) {
        return positionService.listPositions(accountId);
    }
}
