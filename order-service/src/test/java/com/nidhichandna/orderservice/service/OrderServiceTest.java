package com.nidhichandna.orderservice.service;

import com.nidhichandna.orderservice.client.UserServiceClient;
import com.nidhichandna.orderservice.dto.OrderDTO;
import com.nidhichandna.orderservice.exception.OrderNotFoundException;
import com.nidhichandna.orderservice.exception.UserNotFoundException;
import com.nidhichandna.orderservice.model.Order;
import com.nidhichandna.orderservice.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserServiceClient userServiceClient;

    @InjectMocks
    private OrderService orderService;

    private Order order;
    private OrderDTO orderDTO;

    @BeforeEach
    void setUp() {
        orderDTO = new OrderDTO(1L, "Laptop", 2, 999.99);
        order = new Order(1L, "Laptop", 2, 999.99);
        order.setId(1L);
    }

    @Test
    void createOrder_shouldValidateUserAndSave() {
        doNothing().when(userServiceClient).validateUserExists(1L);
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        Order result = orderService.createOrder(orderDTO);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getProduct()).isEqualTo("Laptop");
        assertThat(result.getQuantity()).isEqualTo(2);
        assertThat(result.getPrice()).isEqualTo(999.99);
        verify(userServiceClient).validateUserExists(1L);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void createOrder_shouldThrow_whenNotFound() {
        doThrow(new UserNotFoundException(99L))
                .when(userServiceClient).validateUserExists(99L);

        OrderDTO dtoWithBadUser = new OrderDTO(99L, "Laptop", 1, 500.0);

        assertThatThrownBy(() -> orderService.createOrder(dtoWithBadUser))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found with id: 99");

    }

    @Test
    void getOrderById_shouldThrow_whenNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(99L))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("Order not found with id: 99");
    }

    @Test
    void updateOrder_shouldUpdateAndReturnOrder() {
        OrderDTO updatedDTO = new OrderDTO(1L, "Phone", 3, 599.99);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        Order result = orderService.updateOrder(1L, updatedDTO);

        assertThat(result.getProduct()).isEqualTo("Phone");
        assertThat(result.getQuantity()).isEqualTo(3);
        assertThat(result.getPrice()).isEqualTo(599.99);
        verify(orderRepository).save(order);
    }

    @Test
    void updateOrder_shouldThrow_whenNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateOrder(99L, orderDTO))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void deleteOrder_shouldDelete_whenExists() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.deleteOrder(1L);

        verify(orderRepository).delete(order);
    }

    @Test
    void deleteOrder_shouldThrow_whenNotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.deleteOrder(99L))
                .isInstanceOf(OrderNotFoundException.class);
    }
}
