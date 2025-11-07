package com.ra.project.repository;

import com.ra.project.entity.Product;
import com.ra.project.entity.WishList;
import com.ra.project.entity.WishListItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishListItemRepository extends JpaRepository<WishListItem, Long> {
    Optional<WishListItem> findByWishListAndProduct(WishList wishList, Product product);
    List<WishListItem> findByWishList(WishList wishList);
}
