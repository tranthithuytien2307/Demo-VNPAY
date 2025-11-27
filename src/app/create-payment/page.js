"use client";

import { useState } from "react";

export default function CreatePaymentPage() {
  const [loading, setLoading] = useState(false);

  const handlePay = async () => {
    setLoading(true);
    try {
      const orderId = "TEST" + Date.now();
      const amount = 10000;

      const res = await fetch(
        `http://localhost:8080/api/v1/vnpay/create?amount=${encodeURIComponent(
          amount
        )}&orderId=${encodeURIComponent(orderId)}`
      );

      const data = await res.json();

      if (data.paymentUrl) {
        window.location.href = data.paymentUrl;
      } else {
        alert("Không nhận được paymentUrl");
      }
    } catch (err) {
      console.error(err);
      alert("Lỗi tạo thanh toán");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="p-8 min-h-screen bg-gray-50 flex flex-col items-center">
      <h2 className="text-2xl font-bold text-blue-600 mb-4">
        Tạo thanh toán VNPay (Sandbox)
      </h2>
      <p className="text-gray-700 mb-6">Số tiền: 10.000 VND</p>

      <button
        onClick={handlePay}
        disabled={loading}
        className="px-6 py-2 bg-blue-600 text-white rounded font-semibold hover:bg-blue-700 transition disabled:opacity-50"
      >
        {loading ? "Đang tạo..." : "Thanh toán VNPay"}
      </button>

      <p className="mt-6 text-gray-500 text-center max-w-md">
        Sau khi thanh toán xong VNPay sẽ redirect về returnUrl.
      </p>
    </div>
  );
}
