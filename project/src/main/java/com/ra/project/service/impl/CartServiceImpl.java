package com.ra.project.service.impl;

import com.ra.project.dto.request.CartItemRequest;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.CartItemResponse;
import com.ra.project.entity.Cart;
import com.ra.project.entity.CartItem;
import com.ra.project.entity.Product;
import com.ra.project.entity.User;
import com.ra.project.mapper.CartMapper;
import com.ra.project.repository.CartItemRepository;
import com.ra.project.repository.CartRepository;
import com.ra.project.repository.ProductRepository;
import com.ra.project.repository.UserRepository;
import com.ra.project.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;
    @Override
    public BaseResponse<List<CartItemResponse>> addToCart(Long userId, CartItemRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        // Lấy giỏ hàng hoặc tạo mới nếu chưa có
        Cart cart = cartRepository.findByUser(user).orElseGet(() -> {
            Cart newCart = Cart.builder()
                    .user(user)
                    .createdAt(LocalDateTime.now())
                    .build();
            return cartRepository.save(newCart);
        });

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        CartItem item = CartItem.builder()
                .cart(cart)
                .product(product)
                .quantity(request.getQuantity())
                .price(product.getPrice())
                .build();

        cartItemRepository.save(item);

        return getCart(userId);
    }

    @Override
    public BaseResponse<List<CartItemResponse>> getCart(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Giỏ hàng trống"));

        List<CartItemResponse> items = cart.getCartItems()
                .stream()
                .map(CartMapper::toResponse)
                .collect(Collectors.toList());

        return BaseResponse.success(200, "Danh sách sản phẩm trong giỏ hàng", items);
    }

    @Override
    public BaseResponse<List<CartItemResponse>> updateQuantity(Long cartItemId, Integer quantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm trong giỏ hàng"));

        item.setQuantity(quantity);
        cartItemRepository.save(item);

        Long userId = item.getCart().getUser().getUserId();
        return getCart(userId);
    }

    @Override
    public BaseResponse<String> removeCartItem(Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
        return BaseResponse.success(200, "Xóa sản phẩm khỏi giỏ hàng thành công", "OK");
    }

    @Override
    public BaseResponse<String> clearCart(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Giỏ hàng không tồn tại"));
        cart.getCartItems().clear();
        cartRepository.save(cart);

        return BaseResponse.success(200, "Đã xóa toàn bộ sản phẩm khỏi giỏ hàng", "OK");
    }
}
