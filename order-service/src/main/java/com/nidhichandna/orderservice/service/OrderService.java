package com.nidhichandna.orderservice.service;


import com.nidhichandna.orderservice.client.UserServiceClient;
import com.nidhichandna.orderservice.dto.OrderDTO;
import com.nidhichandna.orderservice.exception.OrderNotFoundException;
import com.nidhichandna.orderservice.model.Order;
import com.nidhichandna.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserServiceClient userServiceClient;

    public OrderService(OrderRepository orderRepository, UserServiceClient userServiceClient) {
        this.orderRepository = orderRepository;
        this.userServiceClient = userServiceClient;
    }

    public Order createOrder(OrderDTO orderDTO) {
        userServiceClient.validateUserExists(orderDTO.userId());
        Order order = new Order(orderDTO.userId(), orderDTO.product(), orderDTO.quantity(), orderDTO.price());
        return orderRepository.save(order);
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    public Order updateOrder(Long orderId, OrderDTO orderDTO) {
        Order order = getOrderById(orderId);
        order.setUserId(orderDTO.userId());
        order.setProduct(orderDTO.product());
        order.setQuantity(orderDTO.quantity());
        order.setPrice(orderDTO.price());
        return orderRepository.save(order);
    }

    public void deleteOrder(Long orderId) {
        Order order = getOrderById(orderId);
        orderRepository.delete(order);
    }
}
