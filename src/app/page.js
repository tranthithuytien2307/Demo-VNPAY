export default function Home() {
  return (
    <main className="p-8 min-h-screen bg-gray-50 flex flex-col items-center">
      <h1 className="text-3xl font-bold text-blue-600 mb-4">VNPay Demo</h1>
      <p className="text-gray-700 mb-6 text-center max-w-md">
        Demo tích hợp VNPay sandbox. Bạn có thể tạo đơn thanh toán thử và
        redirect qua VNPay.
      </p>

      <a href="/create-payment">
        <button className="px-6 py-2 bg-blue-600 text-white rounded font-semibold hover:bg-blue-700 transition disabled:opacity-50">
          Tạo thanh toán
        </button>
      </a>

      <p className="mt-6 text-gray-500 text-center max-w-md">
        Lưu ý: backend đang chạy ở{" "}
        <code className="bg-gray-200 px-1 rounded">http://localhost:8080</code>
      </p>
    </main>
  );
}
