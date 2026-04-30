package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.ExchangeRecord;
import com.volunteer.volunteersystem.Entity.Product;
import com.volunteer.volunteersystem.Entity.User;
import com.volunteer.volunteersystem.mapper.ExchangeRecordMapper;
import com.volunteer.volunteersystem.mapper.ProductMapper;
import com.volunteer.volunteersystem.mapper.UserMapper;
import com.volunteer.volunteersystem.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ExchangeRecordMapper exchangeRecordMapper;

    @Override
    public Page<Product> getProductList(String keyword, Integer status, Integer pageNum, Integer pageSize) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) wrapper.like(Product::getName, keyword);
        if (status != null) wrapper.eq(Product::getStatus, status);

        wrapper.orderByDesc(Product::getCreateTime);
        return productMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<Product> getProductList(Integer pageNum, Integer pageSize) {
        return getProductList(null, 1, pageNum, pageSize);
    }

    @Override
    public Product getProductById(Long id) {
        return productMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean exchangeProduct(Long volunteerId, Long productId, Integer quantity,
                                   String receiverName, String receiverPhone, String receiverAddress) {
        // 检查商品
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        if (product.getStatus() != 1) {
            throw new RuntimeException("商品已下架");
        }

        if (product.getStock() < quantity) {
            throw new RuntimeException("库存不足");
        }

        // 检查用户积分
        User user = userMapper.selectById(volunteerId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        int costPoints = product.getPrice() * quantity;
        Integer currentBalance = user.getPoints() == null ? 0 : user.getPoints();

        if (currentBalance < costPoints) {
            throw new RuntimeException("积分不足");
        }

        // 扣减积分
        user.setPoints(currentBalance - costPoints);
        userMapper.updateById(user);

        // 扣减库存
        product.setStock(product.getStock() - quantity);
        productMapper.updateById(product);

        // 创建兑换记录
        ExchangeRecord record = new ExchangeRecord();
        record.setOrderNo(generateOrderNo());
        record.setVolunteerId(volunteerId);
        record.setProductId(productId);
        record.setProductName(product.getName());
        record.setQuantity(quantity);
        record.setTotalPoints(costPoints);
        record.setReceiveStatus(0);
        record.setReceiverName(receiverName);
        record.setReceiverPhone(receiverPhone);
        record.setReceiverAddress(receiverAddress);
        record.setCreateTime(LocalDateTime.now());

        return exchangeRecordMapper.insert(record) > 0;
    }

    @Override
    public String addProduct(Product product) {
        product.setStatus(1);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        return productMapper.insert(product) > 0 ? "添加成功" : "添加失败";
    }

    @Override
    public String updateProduct(Product product) {
        product.setUpdateTime(LocalDateTime.now());
        return productMapper.updateById(product) > 0 ? "更新成功" : "更新失败";
    }

    @Override
    public String deleteProduct(Long id) {
        return productMapper.deleteById(id) > 0 ? "删除成功" : "删除失败";
    }

    private String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "EX" + LocalDateTime.now().format(formatter) + (int) (Math.random() * 1000);
    }
}
