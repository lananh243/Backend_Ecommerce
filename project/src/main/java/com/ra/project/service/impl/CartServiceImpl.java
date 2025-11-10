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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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

        // Lấy giỏ hàng hoặc tạo mới
        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> cartRepository.save(
                        Cart.builder()
                                .user(user)
                                .createdAt(LocalDateTime.now())
                                .build()
                ));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        int quantityToAdd = request.getQuantity() != null ? request.getQuantity() : 1;

        // Kiểm tra tồn kho
        if (product.getStockQuantity() < quantityToAdd) {
            throw new RuntimeException("Số lượng sản phẩm trong kho không đủ");
        }

        CartItem item = cartItemRepository.findByCartAndProductAndColorAndSize(cart, product, request.getColor(), request.getSize())
                .map(existingItem -> {
                    // Nếu đã có sản phẩm, cộng quantity
                    int currentQty = existingItem.getQuantity() != null ? existingItem.getQuantity() : 0;
                    if (product.getStockQuantity() < currentQty + quantityToAdd) {
                        throw new RuntimeException("Số lượng sản phẩm trong kho không đủ");
                    }
                    existingItem.setQuantity(currentQty + quantityToAdd);
                    return existingItem;
                })
                .orElseGet(() -> {
                    // Nếu chưa có sản phẩm, tạo mới
                    return CartItem.builder()
                            .cart(cart)
                            .product(product)
                            .quantity(quantityToAdd)
                            .price(product.getPrice())
                            .color(request.getColor())
                            .size(request.getSize())
                            .build();
                });
        // Trừ tồn kho
        product.setStockQuantity(product.getStockQuantity() - quantityToAdd);
        productRepository.save(product);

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

    @Transactional
    public BaseResponse<String> clearCart(Long userId) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty()) {
            return BaseResponse.error(404, "Người dùng không tồn tại", "Bad Request");
        }

        User user = optionalUser.get();

        Optional<Cart> optionalCart = cartRepository.findByUser(user);
        if (optionalCart.isEmpty()) {
            return BaseResponse.error(404, "Giỏ hàng không tồn tại", "Bad Request");
        }

        Cart cart = optionalCart.get();

        // Xóa tất cả item trong cart
        cartItemRepository.deleteByCart(cart);

        return BaseResponse.success(200, "Đã xóa toàn bộ sản phẩm khỏi giỏ hàng", "OK");
    }
}
