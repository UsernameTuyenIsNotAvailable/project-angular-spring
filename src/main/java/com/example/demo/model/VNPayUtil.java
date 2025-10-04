package com.example.demo.model;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Map;
import java.util.stream.Collectors;
import java.net.URLEncoder;

public class VNPayUtil {
    public static String hmacSHA512(String key, String data) throws Exception {
        Mac hmac = Mac.getInstance("HmacSHA512");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA512");
        hmac.init(secretKey);
        byte[] hash = hmac.doFinal(data.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static String createVnpUrl(Map<String, String> vnpParams, String secretKey, String vnpUrl) throws Exception {
        String queryString = vnpParams.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    try { return e.getKey() + "=" + URLEncoder.encode(e.getValue(), "UTF-8"); }
                    catch(Exception ex) { return ""; }
                })
                .collect(Collectors.joining("&"));

        String hash = hmacSHA512(secretKey, queryString);
        return vnpUrl + "?" + queryString + "&vnp_SecureHash=" + hash;
    }
}
