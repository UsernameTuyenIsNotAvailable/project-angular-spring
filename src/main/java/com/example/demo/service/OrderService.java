package com.example.demo.service;

import com.example.demo.DTO.OrderDto;
import com.example.demo.model.Order;

import java.util.List;

/**
 * Service interface for managing orders.
 * OrderDto now contains the shipping address.
 */
public interface OrderService {



    /**
     * Lấy tất cả đơn hàng
     * @return danh sách OrderDto
     */
    List<OrderDto> getAllOrders();

    /**
     * Lấy đơn hàng theo id
     * @param id id của đơn hàng
     * @return OrderDto
     */
    OrderDto getOrderById(Long id);

    /**
     * Tạo đơn hàng mới
     * @param orderDTO dữ liệu đơn hàng, bao gồm customerId, productId, quantity, orderDate, address
     * @return OrderDto đã lưu
     */
    OrderDto createOrder(OrderDto orderDTO);

    /**
     * Cập nhật đơn hàng
     * @param id id của đơn hàng
     * @param orderDTO dữ liệu cập nhật, bao gồm customerId, productId, quantity, orderDate, address
     * @return OrderDto đã cập nhật
     */
    OrderDto updateOrder(Long id, OrderDto orderDTO);

    /**
     * Xóa đơn hàng
     * @param id id của đơn hàng
     */
    void deleteOrder(Long id);


    Order getOrderWithPrice(Long id);
}

