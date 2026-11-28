package com.aegispay.core.order;

import com.aegispay.core.auth.User;
import com.aegispay.core.order.dto.CreateOrderRequest;
import com.aegispay.core.order.dto.OrderResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Create and track merchant payment orders")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(
            summary = "Create a new payment order",
            description = "Locks the order amount (in lowest currency unit, e.g. paise) and currency before payment initiation."
    )
    public ResponseEntity<OrderResponse> createOrder(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(user.getId(), request));
    }

    @GetMapping("/{orderId}")
    @Operation(
            summary = "Get order by ID",
            description = "Fetches a single order belonging to the authenticated merchant."
    )
    public ResponseEntity<OrderResponse> getOrder(
            @AuthenticationPrincipal User user,
            @PathVariable UUID orderId
    ) {
        return ResponseEntity.ok(orderService.getOrder(user.getId(), orderId));
    }

    @GetMapping
    @Operation(
            summary = "List merchant orders",
            description = "Returns a paginated list of orders for the authenticated merchant, sorted newest first."
    )
    public ResponseEntity<Page<OrderResponse>> listOrders(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(orderService.listOrders(user.getId(), page, size));
    }
}