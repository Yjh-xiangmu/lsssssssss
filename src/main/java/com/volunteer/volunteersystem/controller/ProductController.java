package com.volunteer.volunteersystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.Product;
import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.domain.dto.ProductExchangeRequest;
import com.volunteer.volunteersystem.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "积分商品", description = "商品管理、兑换等接口")
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 列表查询（志愿者/管理员通用）
     */
    @Operation(summary = "查询商品列表", description = "分页查询积分商品列表，支持关键词和状态筛选")
    @GetMapping("/list")
    public Result<Page<Product>> getList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status
    ) {
        return Result.success(productService.getProductList(keyword, status, pageNum, pageSize));
    }

    /**
     * 新增商品
     */
    @Operation(summary = "新增商品", description = "管理员新增积分兑换商品")
    @PostMapping("/add")
    public Result<String> add(@RequestBody Product product) {
        return Result.success(productService.addProduct(product));
    }

    /**
     * 更新商品
     */
    @Operation(summary = "更新商品", description = "修改商品信息")
    @PutMapping("/update")
    public Result<String> update(@RequestBody Product product) {
        return Result.success(productService.updateProduct(product));
    }

    /**
     * 删除商品
     */
    @Operation(summary = "删除商品", description = "删除指定的积分商品")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        return Result.success(productService.deleteProduct(id));
    }

    /**
     * 获取商品详情
     */
    @Operation(summary = "获取商品详情", description = "根据ID获取商品详细信息")
    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Long id) {
        return Result.success(productService.getProductById(id));
    }

    /**
     * 商品兑换
     */
    @Operation(summary = "商品兑换", description = "志愿者使用积分兑换商品")
    @PostMapping("/exchange")
    public Result<String> exchange(@RequestBody ProductExchangeRequest req) {
        boolean success = productService.exchangeProduct(
                req.getVolunteerId(),
                req.getProductId(),
                req.getQuantity(),
                req.getReceiverName(),
                req.getReceiverPhone(),
                req.getReceiverAddress()
        );
        return success ? Result.success("兑换成功！") : Result.error("兑换失败");
    }
}
