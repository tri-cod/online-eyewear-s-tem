package com.eyewear.module.cart.service.impl;

import com.eyewear.common.constant.VariantStatus;
import com.eyewear.common.exception.AppException;
import com.eyewear.common.exception.ResourceNotFoundException;
import com.eyewear.module.cart.dto.AddItemToCartRequest;
import com.eyewear.module.cart.dto.CartResponse;
import com.eyewear.module.cart.entity.Cart;
import com.eyewear.module.cart.entity.CartItem;
import com.eyewear.module.cart.repository.CartItemRepository;
import com.eyewear.module.cart.repository.CartRepository;
import com.eyewear.module.cart.service.CartService;
import com.eyewear.module.lens.entity.Lens;
import com.eyewear.module.lens.repository.LensRepository;
import com.eyewear.module.prescription.entity.Prescription;
import com.eyewear.module.prescription.repository.PrescriptionRepository;
import com.eyewear.module.product.entity.ProductImage;
import com.eyewear.module.product.entity.ProductVariant;
import com.eyewear.module.product.repository.ProductVariantRepository;
import com.eyewear.module.user.entity.User;
import com.eyewear.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductVariantRepository productVariantRepository;
    private final LensRepository lensRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public CartResponse getCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return toResponse(cart);
    }

    @Override
    @Transactional
    public Long addItem(Long userId, AddItemToCartRequest request) {
        Cart cart = getOrCreateCart(userId);

        ProductVariant variant = productVariantRepository.findById(request.getProductVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("ProductVariant", "id", request.getProductVariantId()));

        if (variant.getStatus() == VariantStatus.INACTIVE) {
            throw new AppException("Product variant is not available", HttpStatus.BAD_REQUEST);
        }

        if (variant.getStockQuantity() < request.getQuantity()
                && request.getOrderType().name().equals("IN_STOCK")) {
            throw new AppException("Insufficient stock", HttpStatus.BAD_REQUEST);
        }

        Lens lens = null;
        if (request.getLensId() != null) {
            lens = lensRepository.findById(request.getLensId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lens", "id", request.getLensId()));
        }

        Prescription prescription = null;
        if (request.getPrescriptionId() != null) {
            prescription = prescriptionRepository.findByIdAndUserId(request.getPrescriptionId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Prescription", "id", request.getPrescriptionId()));
        }

        BigDecimal unitPrice = (variant.getSalePrice() != null && variant.getSalePrice().compareTo(BigDecimal.ZERO) > 0)
                ? variant.getSalePrice()
                : variant.getBasePrice();

        if (lens != null) {
            unitPrice = unitPrice.add(lens.getBasePrice());
        }

        CartItem item = CartItem.builder()
                .cart(cart)
                .productVariant(variant)
                .lens(lens)
                .prescription(prescription)
                .quantity(request.getQuantity())
                .unitPrice(unitPrice)
                .orderType(request.getOrderType())
                .build();

        cart.getItems().add(item);
        cartRepository.save(cart);
        return item.getId();
    }

    @Override
    @Transactional
    public CartResponse updateItemQuantity(Long userId, Long itemId, int quantity) {
        CartItem item = cartItemRepository.findByIdAndCartUserId(itemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));

        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }

        Cart cart = cartRepository.findByUserId(userId).orElseThrow();
        return toResponse(cart);
    }

    @Override
    @Transactional
    public void removeItem(Long userId, Long itemId) {
        CartItem item = cartItemRepository.findByIdAndCartUserId(itemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));
        cartItemRepository.delete(item);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId).orElse(null);
        if (cart != null) {
            cart.getItems().clear();
            cartRepository.save(cart);
        }
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
            return cartRepository.save(Cart.builder().user(user).build());
        });
    }

    private CartResponse toResponse(Cart cart) {
        List<CartResponse.CartItemResponse> itemResponses = cart.getItems().stream()
                .map(this::toItemResponse)
                .toList();

        return CartResponse.builder()
                .id(cart.getId())
                .items(itemResponses)
                .totalItems(cart.getTotalItems())
                .totalAmount(cart.getTotalAmount())
                .build();
    }

    private CartResponse.CartItemResponse toItemResponse(CartItem item) {
        String thumbnailUrl = item.getProductVariant().getProduct().getImages().stream()
                .filter(ProductImage::isThumbnail)
                .findFirst()
                .map(ProductImage::getImageUrl)
                .orElse(null);

        return CartResponse.CartItemResponse.builder()
                .id(item.getId())
                .productVariantId(item.getProductVariant().getId())
                .productName(item.getProductVariant().getProduct().getName())
                .variantColor(item.getProductVariant().getColor())
                .variantSize(item.getProductVariant().getSize())
                .thumbnailUrl(thumbnailUrl)
                .lensId(item.getLens() != null ? item.getLens().getId() : null)
                .lensName(item.getLens() != null ? item.getLens().getName() : null)
                .prescriptionId(item.getPrescription() != null ? item.getPrescription().getId() : null)
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .totalPrice(item.getTotalPrice())
                .orderType(item.getOrderType().name())
                .build();
    }
}

