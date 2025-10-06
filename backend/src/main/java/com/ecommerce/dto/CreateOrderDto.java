package com.ecommerce.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class CreateOrderDto {

    @NotEmpty
    @Valid
    private List<OrderItemDto> orderItems;

    private String shippingAddress;

    private String notes;

    // Constructors
    public CreateOrderDto() {}

    public CreateOrderDto(List<OrderItemDto> orderItems) {
        this.orderItems = orderItems;
    }

    // Getters and Setters
    public List<OrderItemDto> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItemDto> orderItems) {
        this.orderItems = orderItems;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
