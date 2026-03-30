package com.nidhichandna.orderservice.dto;

public record OrderDTO(Long userId, String product, Integer quantity, Double price) {}
