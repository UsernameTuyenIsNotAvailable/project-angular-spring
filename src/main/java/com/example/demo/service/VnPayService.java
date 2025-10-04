package com.example.demo.service;

import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class VnPayService {

    // Thay bằng config thật từ VNPAY
    private static final String vnp_PayUrl = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
    private static final String vnp_TmnCode = "DEMO_TMN_CODE";      // merchant code
    private static final String vnp_HashSecret = "DEMO_HASH_SECRET"; // secret key (Hmac SHA512)
    private static final String vnp_ReturnUrl = "http://localhost:8080/api/payment/vnpay/return";

    /**
     * Tạo URL thanh toán VNPAY (redirect)
     * amount: số tiền VND (ví dụ 100000)
     */
    public String createPaymentUrl(String orderId, long amount, String orderInfo, String bankCode) throws Exception {
        Map<String, String> vnpParams = new HashMap<>();

        long amountInVnd = amount * 100; // VNPAY expects amount in smallest unit (cents) -> often amount * 100
        String createDate = new java.text.SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

        vnpParams.put("vnp_Version", "2.1.0");
        vnpParams.put("vnp_Command", "pay");
        vnpParams.put("vnp_TmnCode", vnp_TmnCode);
        vnpParams.put("vnp_Amount", String.valueOf(amountInVnd));
        vnpParams.put("vnp_CurrCode", "VND");
        vnpParams.put("vnp_TxnRef", orderId);
        vnpParams.put("vnp_OrderInfo", orderInfo != null ? orderInfo : ("Thanh toan cho ma " + orderId));
        vnpParams.put("vnp_OrderType", "other");
        vnpParams.put("vnp_Locale", "vn");
        vnpParams.put("vnp_ReturnUrl", vnp_ReturnUrl);
        vnpParams.put("vnp_IpAddr", "127.0.0.1");
        vnpParams.put("vnp_CreateDate", createDate);
        if (bankCode != null && !bankCode.isEmpty()) vnpParams.put("vnp_BankCode", bankCode);

        // build data string sorted by key
        List<String> fieldNames = new ArrayList<>(vnpParams.keySet());
        Collections.sort(fieldNames);
        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        for (String fieldName : fieldNames) {
            String value = vnpParams.get(fieldName);
            if (value == null || value.length() == 0) continue;
            // build hash string
            if (hashData.length() > 0) {
                hashData.append('&');
                query.append('&');
            }
            hashData.append(fieldName).append('=').append(URLEncoder.encode(value, StandardCharsets.US_ASCII.toString()));
            query.append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII.toString()))
                    .append('=')
                    .append(URLEncoder.encode(value, StandardCharsets.US_ASCII.toString()));
        }

        // sign HMAC SHA512
        String secureHash = hmacSHA512(vnp_HashSecret, hashData.toString());
        query.append("&vnp_SecureHash=").append(secureHash);

        // final URL
        return vnp_PayUrl + "?" + query.toString();
    }

    private String hmacSHA512(String key, String data) throws Exception {
        Mac sha512_HMAC = Mac.getInstance("HmacSHA512");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
        sha512_HMAC.init(secretKey);
        byte[] macData = sha512_HMAC.doFinal(data.getBytes(StandardCharsets.UTF_8));

        StringBuilder sb = new StringBuilder(2 * macData.length);
        for (byte b : macData) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }
}
