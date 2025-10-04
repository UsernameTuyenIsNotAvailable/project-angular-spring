package com.example.demo.service;

import com.example.demo.DTO.OrderDto;
import com.example.demo.model.Customer;
import com.example.demo.model.Order;
import com.example.demo.model.Product;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAllWithCustomerAndProduct().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public OrderDto getOrderById(Long id) {
        return orderRepository.findById(id).map(this::convertToDTO).orElse(null);
    }

    @Override
    public OrderDto createOrder(OrderDto orderDTO) {
        Order order = new Order();
        Customer customer = customerRepository.findById(orderDTO.getCustomerId()).orElse(null);
        Product product = productRepository.findById(orderDTO.getProductId()).orElse(null);
        if (customer == null || product == null) return null;

        order.setCustomer(customer);
        order.setProduct(product);
        order.setQuantity(orderDTO.getQuantity());
        order.setOrderDate(orderDTO.getOrderDate() != null ? orderDTO.getOrderDate() : LocalDate.now());
        order.setAddress(orderDTO.getAddress()); // <-- Thêm address

        Order savedOrder = orderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    @Override
    public OrderDto updateOrder(Long id, OrderDto orderDTO) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) return null;

        Customer customer = customerRepository.findById(orderDTO.getCustomerId()).orElse(null);
        Product product = productRepository.findById(orderDTO.getProductId()).orElse(null);
        if (customer != null) order.setCustomer(customer);
        if (product != null) order.setProduct(product);

        order.setQuantity(orderDTO.getQuantity());
        order.setOrderDate(orderDTO.getOrderDate() != null ? orderDTO.getOrderDate() : LocalDate.now());
        order.setAddress(orderDTO.getAddress()); // <-- Thêm address

        return convertToDTO(orderRepository.save(order));
    }

    @Override
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    private OrderDto convertToDTO(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setCustomerId(order.getCustomer().getId());
        dto.setProductId(order.getProduct().getId());
        dto.setCustomerName(order.getCustomer().getName());
        dto.setProductName(order.getProduct().getName());
        dto.setQuantity(order.getQuantity());
        dto.setOrderDate(order.getOrderDate());
        dto.setAddress(order.getAddress()); // <-- Trả về address
        return dto;
    }

    @Override
    public Order getOrderWithPrice(Long id) {
        // Lấy đơn hàng
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return null;
        }

        Order order = orderOpt.get();

        // Lấy sản phẩm theo productId của đơn hàng
        Optional<Product> productOpt = productRepository.findById(order.getProduct().getId());
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            order.getProduct().setName(product.getName());
            order.getProduct().setPrice(product.getPrice()); // giả sử price là Double trong Product
        }

        return order;
    }
}
