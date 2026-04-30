package com.volunteer.volunteersystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.ExchangeRecord;

public interface ExchangeService {

    /**
     * 志愿者查询自己的兑换记录
     */
    Page<ExchangeRecord> getMyExchanges(Long volunteerId, Integer pageNum, Integer pageSize);

    /**
     * 管理员查询所有订单
     */
    Page<ExchangeRecord> getAllExchanges(Integer pageNum, Integer pageSize, Integer status);

    /**
     * 管理员发货
     */
    String shipOrder(Long id);
}
