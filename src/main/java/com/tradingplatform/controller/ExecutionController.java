package com.tradingplatform.controller;

import com.tradingplatform.dto.ExecutionRequest;
import com.tradingplatform.dto.ExecutionResponse;
import com.tradingplatform.service.ExecutionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/executions")
public class ExecutionController {
    private final ExecutionService executionService;

    public ExecutionController(ExecutionService executionService) {
        this.executionService = executionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExecutionResponse create(@Valid @RequestBody ExecutionRequest request) {
        return executionService.createExecution(request);
    }

    @GetMapping
    public List<ExecutionResponse> list(@RequestParam Long orderId) {
        return executionService.listExecutions(orderId);
    }
}
