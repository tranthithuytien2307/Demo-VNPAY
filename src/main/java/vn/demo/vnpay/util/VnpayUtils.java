package vn.demo.vnpay.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class VnpayUtils {

    public static String hmacSHA512(String key, String data) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            hmac.init(secretKey);
            byte[] bytes = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString().toUpperCase(); // VNPay often expects uppercase hex
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Build query string with URL encoding (UTF-8)
    public static String buildQueryString(Map<String, String> params, List<String> keysSorted) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (String k : keysSorted) {
            String v = params.get(k);
            if (v == null || v.isEmpty()) continue;
            if (!first) sb.append("&");
            sb.append(URLEncoder.encode(k, StandardCharsets.UTF_8));
            sb.append("=");
            sb.append(URLEncoder.encode(v, StandardCharsets.UTF_8));
            first = false;
        }
        return sb.toString();
    }

    // Build hash data (concatenate key=value without URL encoding) for signature (some VNPay guides use encoded or unencoded devs differ)
    // Here we follow common approach: key=encodedValue&... for hash data using encoded values (keeps consistent with query).
    public static String buildHashData(Map<String, String> params, List<String> keysSorted) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (String k : keysSorted) {
            String v = params.get(k);
            if (v == null || v.isEmpty()) continue;
            if (!first) sb.append("&");
            sb.append(k).append("=").append(URLEncoder.encode(v, StandardCharsets.UTF_8));
            first = false;
        }
        return sb.toString();
    }
}
