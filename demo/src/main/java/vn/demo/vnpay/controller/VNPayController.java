package vn.demo.vnpay.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.demo.vnpay.util.VnpayUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/api/v1/vnpay")
public class VNPayController {

    @Value("${vnpay.tmnCode}")
    private String tmnCode;

    @Value("${vnpay.hashSecret}")
    private String hashSecret;

    @Value("${vnpay.payUrl}")
    private String payUrl;

    @Value("${vnpay.returnUrl}")
    private String returnUrl;

    // Create VNPAY payment URL and return to FE
    @GetMapping("/create")
    public ResponseEntity<Map<String, String>> createPayment(@RequestParam long amount,
                                                             @RequestParam String orderId) throws Exception {

        // amount in VNPAY smallest unit = VND * 100
        String vnp_Amount = String.valueOf(amount * 100);
        String vnp_TxnRef = orderId;
        String vnp_OrderInfo = "Thanh toan don hang " + orderId;
        String vnp_CreateDate = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String vnp_IpAddr = "127.0.0.1";

        Map<String, String> params = new HashMap<>();
        params.put("vnp_Version", "2.1.0");
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", tmnCode);
        params.put("vnp_Amount", vnp_Amount);
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", vnp_TxnRef);
        params.put("vnp_OrderInfo", vnp_OrderInfo);
        params.put("vnp_OrderType", "other");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", returnUrl);
        params.put("vnp_IpAddr", vnp_IpAddr);
        params.put("vnp_CreateDate", vnp_CreateDate);
        // optional: expire time
        // params.put("vnp_ExpireDate", ...);

        // sort keys
        List<String> fieldNames = new ArrayList<>(params.keySet());
        Collections.sort(fieldNames);

        // build query string and hash data
        String queryString = VnpayUtils.buildQueryString(params, fieldNames);
        String hashData = VnpayUtils.buildHashData(params, fieldNames);

        // signature
        String secureHash = VnpayUtils.hmacSHA512(hashSecret, hashData);

        String paymentUrl = payUrl + "?" + queryString + "&vnp_SecureHash=" + secureHash;

        Map<String, String> resp = new HashMap<>();
        resp.put("paymentUrl", paymentUrl);
        resp.put("txnRef", vnp_TxnRef);
        return ResponseEntity.ok(resp);
    }

    // VNPAY return URL (frontend redirect will land here or you can use a frontend route; we validate here)
    @GetMapping("/return")
    public ResponseEntity<Map<String, Object>> paymentReturn(HttpServletRequest request) {
        Map<String, String[]> paramMap = request.getParameterMap();
        Map<String, String> fields = new HashMap<>();
        for (Map.Entry<String, String[]> e : paramMap.entrySet()) {
            if (e.getValue().length > 0) {
                fields.put(e.getKey(), e.getValue()[0]);
            }
        }

        String vnp_SecureHash = fields.get("vnp_SecureHash");
        // remove secure hash to calculate
        fields.remove("vnp_SecureHash");
        fields.remove("vnp_SecureHashType");

        List<String> keys = new ArrayList<>(fields.keySet());
        Collections.sort(keys);

        // build data for check
        String hashData = VnpayUtils.buildHashData(fields, keys);
        String checkHash = VnpayUtils.hmacSHA512(hashSecret, hashData);

        Map<String, Object> result = new HashMap<>();
        if (!checkHash.equalsIgnoreCase(vnp_SecureHash)) {
            result.put("status", "INVALID_CHECKSUM");
            result.put("details", fields);
            return ResponseEntity.badRequest().body(result);
        }

        String responseCode = fields.get("vnp_ResponseCode");
        String txnRef = fields.get("vnp_TxnRef");

        // TODO: update your order DB by txnRef based on vnp_ResponseCode
        if ("00".equals(responseCode)) {
            result.put("status", "SUCCESS");
        } else {
            result.put("status", "FAILED");
        }
        result.put("responseCode", responseCode);
        result.put("txnRef", txnRef);
        result.put("details", fields);

        return ResponseEntity.ok(result);
    }
}
