"use client";

import { useEffect, useState, startTransition } from "react";

export default function ReturnPage() {
  const [result, setResult] = useState(null);

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const obj = {};
    params.forEach((v, k) => {
      obj[k] = v;
    });

    // Fix cảnh báo React 19
    startTransition(() => {
      setResult(obj);
    });
  }, []);

  return (
    <div className="p-8 min-h-screen bg-gray-50 flex flex-col items-center">
      <h2 className="text-2xl font-bold text-green-600 mb-4">
        Kết quả thanh toán
      </h2>

      <pre className="bg-white p-4 rounded shadow max-w-md w-full mb-4">
        {JSON.stringify(result, null, 2)}
      </pre>

      <p className="mt-2 text-gray-500 text-center max-w-md">
        Backend nên validate chữ ký ở endpoint{" "}
        <code className="bg-gray-200 px-1 rounded">/api/v1/vnpay/return</code>.
      </p>
    </div>
  );
}
