package com.ecommerce.controller;

import com.ecommerce.dto.CreateOrderDto;
import com.ecommerce.dto.OrderDto;
import com.ecommerce.dto.OrderItemDto;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<OrderDto> createOrder(@Valid @RequestBody CreateOrderDto createOrderDto) {
        try {
            Long userId = getCurrentUserId();
            Order order = orderService.createOrder(userId, createOrderDto);
            OrderDto orderDto = convertToOrderDto(order);
            return ResponseEntity.status(HttpStatus.CREATED).body(orderDto);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("User not found")) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<OrderDto>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        List<Order> orders = orderService.findAll();
        Page<OrderDto> orderDtos = convertToOrderDtoPage(orders, pageable);
        return ResponseEntity.ok(orderDtos);
    }

    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<Page<OrderDto>> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Long userId = getCurrentUserId();
        Page<Order> orders = orderService.getUserOrderHistory(userId, pageable);
        Page<OrderDto> orderDtos = orders.map(this::convertToOrderDto);
        return ResponseEntity.ok(orderDtos);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Long id) {
        Optional<Order> order = orderService.findById(id);
        if (order.isPresent()) {
            // Check if user can access this order
            Long currentUserId = getCurrentUserId();
            if (!order.get().getUser().getId().equals(currentUserId) && !isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            OrderDto orderDto = convertToOrderDto(order.get());
            return ResponseEntity.ok(orderDto);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderDto>> getOrdersByStatus(@PathVariable OrderStatus status) {
        List<Order> orders = orderService.findByStatus(status);
        List<OrderDto> orderDtos = orders.stream()
                .map(this::convertToOrderDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(orderDtos);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderDto> updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        try {
            Order order = orderService.updateOrderStatus(id, status);
            OrderDto orderDto = convertToOrderDto(order);
            return ResponseEntity.ok(orderDto);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<OrderDto> updateOrder(@PathVariable Long id, @Valid @RequestBody CreateOrderDto updateDto) {
        try {
            // Check if user can update this order
            Optional<Order> existingOrder = orderService.findById(id);
            if (existingOrder.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Long currentUserId = getCurrentUserId();
            if (!existingOrder.get().getUser().getId().equals(currentUserId) && !isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            Order order = orderService.updateOrder(id, updateDto);
            OrderDto orderDto = convertToOrderDto(order);
            return ResponseEntity.ok(orderDto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long id) {
        try {
            // Check if user can cancel this order
            Optional<Order> existingOrder = orderService.findById(id);
            if (existingOrder.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Long currentUserId = getCurrentUserId();
            if (!existingOrder.get().getUser().getId().equals(currentUserId) && !isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            orderService.cancelOrder(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        try {
            orderService.deleteOrder(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Helper methods
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }

    private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
    }

    private OrderDto convertToOrderDto(Order order) {
        OrderDto orderDto = new OrderDto();
        orderDto.setId(order.getId());
        orderDto.setUserId(order.getUser().getId());
        orderDto.setUsername(order.getUser().getUsername());
        orderDto.setStatus(order.getStatus());
        orderDto.setTotalAmount(order.getTotalAmount());
        orderDto.setShippingAddress(order.getShippingAddress());
        orderDto.setNotes(order.getNotes());
        orderDto.setCreatedAt(order.getCreatedAt());
        orderDto.setUpdatedAt(order.getUpdatedAt());

        // Safely handle orderItems to avoid UnsupportedOperationException
        List<OrderItemDto> orderItemDtos = new ArrayList<>();
        if (order.getOrderItems() != null) {
            try {
                orderItemDtos = order.getOrderItems().stream()
                        .map(this::convertToOrderItemDto)
                        .collect(Collectors.toList());
            } catch (UnsupportedOperationException e) {
                // Handle immutable collections gracefully
                orderItemDtos = new ArrayList<>();
            }
        }
        orderDto.setOrderItems(orderItemDtos);

        return orderDto;
    }

    private OrderItemDto convertToOrderItemDto(com.ecommerce.entity.OrderItem orderItem) {
        OrderItemDto orderItemDto = new OrderItemDto();
        orderItemDto.setId(orderItem.getId());
        orderItemDto.setProductId(orderItem.getProduct().getId());
        orderItemDto.setProductName(orderItem.getProduct().getName());
        orderItemDto.setQuantity(orderItem.getQuantity());
        orderItemDto.setUnitPrice(orderItem.getUnitPrice());
        orderItemDto.setSubtotal(orderItem.getSubtotal());
        return orderItemDto;
    }

    private Page<OrderDto> convertToOrderDtoPage(List<Order> orders, Pageable pageable) {
        List<OrderDto> orderDtos = orders.stream()
                .map(this::convertToOrderDto)
                .collect(Collectors.toList());
        
        // Simple pagination implementation
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), orderDtos.size());
        List<OrderDto> pageContent = orderDtos.subList(start, end);
        
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, orderDtos.size());
    }
}
