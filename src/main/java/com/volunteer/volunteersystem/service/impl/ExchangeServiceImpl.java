package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.ExchangeRecord;
import com.volunteer.volunteersystem.mapper.ExchangeRecordMapper;
import com.volunteer.volunteersystem.service.ExchangeService;
import com.volunteer.volunteersystem.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ExchangeServiceImpl implements ExchangeService {

    @Autowired
    private ExchangeRecordMapper exchangeRecordMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    public Page<ExchangeRecord> getMyExchanges(Long volunteerId, Integer pageNum, Integer pageSize) {
        Page<ExchangeRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExchangeRecord::getVolunteerId, volunteerId);
        wrapper.orderByDesc(ExchangeRecord::getCreateTime);
        return exchangeRecordMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<ExchangeRecord> getAllExchanges(Integer pageNum, Integer pageSize, Integer status) {
        Page<ExchangeRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(ExchangeRecord::getReceiveStatus, status);
        }
        wrapper.orderByDesc(ExchangeRecord::getCreateTime);
        return exchangeRecordMapper.selectPage(page, wrapper);
    }

    @Override
    public String shipOrder(Long id) {
        ExchangeRecord record = exchangeRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("订单不存在");
        }
        record.setReceiveStatus(1);
        record.setUpdateTime(LocalDateTime.now());
        exchangeRecordMapper.updateById(record);

        // 通知志愿者商品已发货
        notificationService.sendNotification(
                record.getVolunteerId(),
                "商品已发货",
                "您兑换的「" + record.getProductName() + "」已发货，请留意查收",
                "EXCHANGE_SHIPPED",
                record.getId()
        );

        return "发货成功";
    }
}
