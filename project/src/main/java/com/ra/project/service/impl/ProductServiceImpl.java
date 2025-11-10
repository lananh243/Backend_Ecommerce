package com.ra.project.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.ra.project.dto.request.ProductRequest;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.ProductResponse;
import com.ra.project.entity.*;
import com.ra.project.mapper.ProductMapper;
import com.ra.project.repository.*;
import com.ra.project.service.ProductService;
import jakarta.persistence.Id;
import lombok.RequiredArgsConstructor;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private Cloudinary cloudinary;

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    @Autowired
    private ColorRepository colorRepository;

    @Autowired
    private SizeRepository sizeRepository;

    @Override
    public BaseResponse<List<ProductResponse>> getAllProducts() {
        List<ProductResponse> products = productRepository.findAll()
                .stream().map(ProductMapper::toResponse).collect(Collectors.toList());

        return BaseResponse.success(200, "Danh sách sản phẩm", products);
    }

    @Override
    public BaseResponse<ProductResponse> getProductDetail(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: "+ productId));

        return BaseResponse.success(200, "Chi tiết sản phẩm", ProductMapper.toResponse(product));
    }

    @Override
    public BaseResponse<?> createProduct(ProductRequest request) {
        Product product = new Product();

        // Gán thông tin cơ bản
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        // Gán danh mục (nếu có)
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + request.getCategoryId()));
        product.setCategory(category);

        // Upload ảnh
        MultipartFile image = request.getImage();
        if (image != null && !image.isEmpty()) {
            try {
                Map uploadResult = cloudinary.uploader().upload(image.getBytes(),
                        ObjectUtils.asMap("folder", "product_images"));
                product.setImageUrl(uploadResult.get("secure_url").toString());
            } catch (IOException e) {
                e.printStackTrace();
                return BaseResponse.error(500, "Upload ảnh thất bại", "Internal Server Error");
            }
        }

        productRepository.save(product);

        // Lưu danh sách màu
        List<Color> colorList = new ArrayList<>();
        if (request.getColors() != null && !request.getColors().isEmpty()) {
            colorList = request.getColors().stream()
                    .map(color -> Color.builder()
                            .colorName(color.trim())
                            .product(product)
                            .build())
                    .collect(Collectors.toList());
            colorRepository.saveAll(colorList);
        }

        // Lưu danh sách size
        List<Size> sizeList = new ArrayList<>();
        if (request.getSizes() != null && !request.getSizes().isEmpty()) {
            sizeList = request.getSizes().stream()
                    .map(size -> Size.builder()
                            .sizeName(size.trim())
                            .product(product)
                            .build())
                    .collect(Collectors.toList());
            sizeRepository.saveAll(sizeList);
        }

        product.setColors(colorList);
        product.setSizes(sizeList);

        return BaseResponse.success(201, "Thêm sản phẩm thành công", ProductMapper.toResponse(product));
    }

    @Override
    public BaseResponse<List<ProductResponse>> searchProduct(String keyword) {
        List<ProductResponse> products = productRepository.findByProductNameContainingIgnoreCase(keyword)
                .stream().map(ProductMapper::toResponse).collect(Collectors.toList());

        SearchHistory history = SearchHistory.builder()
                .keyword(keyword)
                .searchedAt(LocalDateTime.now())
                .build();

        searchHistoryRepository.save(history);

        return BaseResponse.success(200, "Kết quả tìm kiếm", products);
    }
}
