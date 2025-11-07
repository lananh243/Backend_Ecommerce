package com.ra.project.service.impl;

import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.ProductResponse;
import com.ra.project.entity.Product;
import com.ra.project.entity.User;
import com.ra.project.entity.WishList;
import com.ra.project.entity.WishListItem;
import com.ra.project.mapper.ProductMapper;
import com.ra.project.repository.ProductRepository;
import com.ra.project.repository.UserRepository;
import com.ra.project.repository.WishListItemRepository;
import com.ra.project.repository.WishListRepository;
import com.ra.project.service.WishListService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishListServiceImpl implements WishListService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WishListRepository wishListRepository;

    @Autowired
    private WishListItemRepository wishListItemRepository;

    @Override
    public BaseResponse<String> addToWishList(String email, Long productId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với email: " + email));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + productId));

        WishList wishList = wishListRepository.findByUser(user)
                .orElseGet(() -> {
                    WishList newWishList = WishList.builder()
                            .user(user)
                            .createdAt(LocalDateTime.now())
                            .build();
                    return wishListRepository.save(newWishList);
                });

        boolean exists = wishListItemRepository.findByWishListAndProduct(wishList, product).isPresent();
        if (exists) {
            return BaseResponse.error(400, "Sản phẩm đã có trong danh sách yêu thích", "Conflict");
        }

        WishListItem item = WishListItem.builder()
                .wishList(wishList)
                .product(product)
                .addedAt(LocalDateTime.now())
                .build();

        wishListItemRepository.save(item);
        return BaseResponse.success(200, "Đã thêm sản phẩm vào danh sách yêu thích", null);
    }

    @Override
    public BaseResponse<String> removeFromWishList(String email, Long productId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với email: " + email));

        WishList wishList = wishListRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Người dùng chưa có danh sách yêu thích"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + productId));

        WishListItem item = wishListItemRepository.findByWishListAndProduct(wishList, product)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại trong danh sách yêu thích"));

        wishListItemRepository.delete(item);
        return BaseResponse.success(200, "Đã xóa sản phẩm khỏi danh sách yêu thích", null);
    }

    @Override
    public BaseResponse<List<ProductResponse>> getWishList(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với email: " + email));

        WishList wishList = wishListRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Người dùng chưa có danh sách yêu thích"));

        List<ProductResponse> products = wishListItemRepository.findByWishList(wishList)
                .stream()
                .map(item -> ProductMapper.toResponse(item.getProduct()))
                .collect(Collectors.toList());

        return BaseResponse.success(200, "Danh sách sản phẩm yêu thích", products);
    }
}
