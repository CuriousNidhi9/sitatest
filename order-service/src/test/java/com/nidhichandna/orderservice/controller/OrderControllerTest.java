package com.nidhichandna.orderservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nidhichandna.orderservice.dto.OrderDTO;
import com.nidhichandna.orderservice.exception.OrderNotFoundException;
import com.nidhichandna.orderservice.exception.UserNotFoundException;
import com.nidhichandna.orderservice.model.Order;
import com.nidhichandna.orderservice.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    private Order order;
    private OrderDTO orderDTO;

    @BeforeEach
    public void setUp() {
        orderDTO = new OrderDTO(1L, "Laptop", 2,999.99);
        order = new Order(1L, "Laptop", 2,999.99);
        order.setId(1L);
    }

    @Test
    void createOrder_shouldReturn201() throws Exception {
        when(orderService.createOrder(any(OrderDTO.class))).thenReturn(order);

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.product").value("Laptop"))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.price").value(999.99));
    }

    @Test
    void createOrder_shouldReturn404_whenUserNotFound() throws Exception {
        when(orderService.createOrder(any(OrderDTO.class)))
                .thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User with id " + 99 + " not found"));
    }

    @Test
    void getOrderById_shouldReturn200() throws Exception {
        when(orderService.getOrderById(1L)).thenReturn(order);

        mockMvc.perform(get("/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.product").value("Laptop"));
    }

    @Test
    void getOrderById_shouldReturn404_whenNotFound() throws Exception {
        when(orderService.getOrderById(99L)).thenThrow(new OrderNotFoundException(99L));

        mockMvc.perform(get("/orders/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Order with id " + 99 + " not found"));
    }

    @Test
    void updateOrder_shouldReturn200() throws Exception {
        when(orderService.updateOrder(eq(1L), any(OrderDTO.class))).thenReturn(order);

        mockMvc.perform(put("/orders/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void updateOrder_shouldReturn404_whenNotFound() throws Exception {
        when(orderService.updateOrder(eq(99L), any(OrderDTO.class)))
                .thenThrow(new OrderNotFoundException(99L));

        mockMvc.perform(put("/orders/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteOrder_shouldReturn204() throws Exception {
        doNothing().when(orderService).deleteOrder(1L);

        mockMvc.perform(delete("/orders/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteOrder_shouldReturn404_whenNotFound() throws Exception {
        doThrow(new OrderNotFoundException(99L)).when(orderService).deleteOrder(99L);

        mockMvc.perform(delete("/orders/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getOrderById_shouldReturn500_onUnexpectedError() throws Exception {
        when(orderService.getOrderById(1L)).thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/orders/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Unexpected error"));
    }
}
