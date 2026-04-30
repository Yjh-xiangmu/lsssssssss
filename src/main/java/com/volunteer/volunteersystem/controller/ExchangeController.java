package com.volunteer.volunteersystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.ExchangeRecord;
import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.service.ExchangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "兑换记录", description = "积分兑换记录查询、发货等接口")
@RestController
@RequestMapping("/api/exchange")
public class ExchangeController {

    @Autowired
    private ExchangeService exchangeService;

    /**
     * 志愿者查询自己的兑换记录
     */
    @Operation(summary = "查询我的兑换记录", description = "志愿者查询自己的积分兑换记录")
    @GetMapping("/my")
    public Result<Page<ExchangeRecord>> getMyExchanges(
            @RequestParam Long volunteerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(exchangeService.getMyExchanges(volunteerId, pageNum, pageSize));
    }

    /**
     * 管理员查询所有订单
     */
    @Operation(summary = "查询所有兑换订单", description = "管理员查询所有积分兑换订单")
    @GetMapping("/list")
    public Result<Page<ExchangeRecord>> getAllExchanges(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status
    ) {
        return Result.success(exchangeService.getAllExchanges(pageNum, pageSize, status));
    }

    /**
     * 管理员发货
     */
    @Operation(summary = "订单发货", description = "管理员处理兑换订单发货")
    @PutMapping("/ship/{id}")
    public Result<String> shipOrder(@PathVariable Long id) {
        return Result.success(exchangeService.shipOrder(id));
    }
}
