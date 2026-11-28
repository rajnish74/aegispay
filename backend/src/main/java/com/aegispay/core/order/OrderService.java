package com.aegispay.core.order;

import com.aegispay.core.merchant.Merchant;
import com.aegispay.core.merchant.MerchantRepository;
import com.aegispay.core.order.dto.CreateOrderRequest;
import com.aegispay.core.order.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final MerchantRepository merchantRepository;
    private final OrderMapper orderMapper;

    @Transactional
    public OrderResponse createOrder(UUID userId, CreateOrderRequest request) {
        Merchant merchant = getMerchantOrThrow(userId);

        String currency = (request.currency() == null || request.currency().isBlank())
                ? "INR"
                : request.currency().trim().toUpperCase();

        Order order = Order.builder()
                .merchant(merchant)
                .amount(request.amount())
                .currency(currency)
                .receipt(request.receipt().trim())
                .status(OrderStatus.CREATED)
                .notes(request.notes() != null ? request.notes().trim() : null)
                .build();

        Order saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID userId, UUID orderId) {
        Merchant merchant = getMerchantOrThrow(userId);

        Order order = orderRepository.findByIdAndMerchantId(orderId, merchant.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> listOrders(UUID userId, int page, int size) {
        Merchant merchant = getMerchantOrThrow(userId);
        int safeSize = Math.min(Math.max(size, 1), 100);
        var pageable = PageRequest.of(Math.max(page, 0), safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        return orderRepository.findByMerchantId(merchant.getId(), pageable)
                .map(orderMapper::toResponse);
    }

    private Merchant getMerchantOrThrow(UUID userId) {
        return merchantRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Merchant onboarding required before managing orders"
                ));
    }
}