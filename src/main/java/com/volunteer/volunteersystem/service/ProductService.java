package com.volunteer.volunteersystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.Product;

public interface ProductService {
    /**
     * 获取商品列表（支持关键词和状态筛选）
     */
    Page<Product> getProductList(String keyword, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 获取商品列表（旧接口兼容）
     */
    Page<Product> getProductList(Integer pageNum, Integer pageSize);

    /**
     * 获取商品详情
     */
    Product getProductById(Long id);

    /**
     * 兑换商品
     */
    boolean exchangeProduct(Long volunteerId, Long productId, Integer quantity,
                            String receiverName, String receiverPhone, String receiverAddress);

    /**
     * 新增商品
     */
    String addProduct(Product product);

    /**
     * 更新商品
     */
    String updateProduct(Product product);

    /**
     * 删除商品
     */
    String deleteProduct(Long id);
}
