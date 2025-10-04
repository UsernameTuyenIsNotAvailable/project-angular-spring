package com.example.demo.controller;

import com.example.demo.DTO.OrderDto;
import com.example.demo.DTO.ProductDto;
import com.example.demo.model.Order;
import com.example.demo.model.Product;
import com.example.demo.model.VNPayUtil;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/vn-pay")
public class VNPayController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    // cấu hình VNPay
    private String vnp_TmnCode = "7VJ11HKS";
    private String vnp_HashSecret = "YOUR_HASH_SECRET";
    private String vnp_Url = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
    private String vnp_ReturnUrl = "http://localhost:4200/payment-success";

    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderDto> getOrderWithPrice(@PathVariable Long id) {
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) return null;

        Order order = orderOpt.get();

        Optional<Product> productOpt = productRepository.findById(order.getProduct().getId());
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            order.getProduct().setPrice(product.getPrice());
            order.getProduct().setName(product.getName());
        }

        return ResponseEntity.ok(OrderDto.builder()
                .id(order.getId())
                        .product(ProductDto.builder()
                                .price(order.getProduct().getPrice())
                                .name(order.getProduct().getName())
                                .build())
                .build());
    }

    @GetMapping("/pay")
    public Map<String, String> payVNPay(@RequestParam Long orderId) throws Exception {
        Map<String, String> result = new HashMap<>();

        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            result.put("error", "Không tìm thấy đơn hàng");
            return result;
        }

        Order order = orderOpt.get();

        Optional<Product> productOpt = productRepository.findById(order.getProduct().getId());
        if (productOpt.isEmpty()) {
            result.put("error", "Không tìm thấy sản phẩm");
            return result;
        }

        Product product = productOpt.get();
        order.getProduct().setPrice(product.getPrice());

        // tính tổng tiền = price * quantity
        int amount = (int) (order.getProduct().getPrice() * order.getQuantity() * 100); // VNPay nhân 100

        Map<String, String> vnpParams = new HashMap<>();
        vnpParams.put("vnp_Version", "2.1.0");
        vnpParams.put("vnp_TmnCode", vnp_TmnCode);
        vnpParams.put("vnp_Amount", String.valueOf(amount));
        vnpParams.put("vnp_Command", "pay");
        vnpParams.put("vnp_CreateDate", new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()));
        vnpParams.put("vnp_CurrCode", "VND");
        vnpParams.put("vnp_IpAddr", "127.0.0.1");
        vnpParams.put("vnp_Locale", "vn");
        vnpParams.put("vnp_OrderInfo", "Thanh toán đơn hàng #" + orderId);
        vnpParams.put("vnp_OrderType", "other");
        vnpParams.put("vnp_ReturnUrl", vnp_ReturnUrl);
        vnpParams.put("vnp_TxnRef", String.valueOf(orderId));

        String paymentUrl = VNPayUtil.createVnpUrl(vnpParams, vnp_HashSecret, vnp_Url);
        result.put("paymentUrl", paymentUrl);
        result.put("orderId", String.valueOf(orderId));
        result.put("amount", String.valueOf(amount / 100)); // gửi tiền gốc cho frontend

        return result;
    }
}
