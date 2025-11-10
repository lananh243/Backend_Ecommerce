package com.ra.project.mapper;

import com.ra.project.dto.response.ProductResponse;
import com.ra.project.entity.Product;

import java.util.Arrays;
import java.util.stream.Collectors;

public class ProductMapper {
    public static ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .productId(product.getProductId())
                .productName(product.getProductName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .imageUrl(product.getImageUrl())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .categoryName(product.getCategory() != null ? product.getCategory().getCategoryName() : null)
                .colors(product.getColors() != null
                        ? product.getColors().stream()
                        .flatMap(c -> Arrays.stream(c.getColorName().split(",")))
                        .map(String::trim)
                        .collect(Collectors.toList())
                        : null)
                .sizes(product.getSizes() != null
                        ? product.getSizes().stream()
                        .flatMap(s -> Arrays.stream(s.getSizeName().split(",")))
                        .map(String::trim)
                        .collect(Collectors.toList())
                        : null)
                .build();
    }
}
