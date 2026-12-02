import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import axiosClient from "../api/axiosClient";

export default function Orders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  const fetchOrders = async () => {
    try {
      const response = await axiosClient.get("/orders");
      const sorted = response.data.sort(
        (a, b) => new Date(b.createdAt) - new Date(a.createdAt),
      );
      setOrders(sorted);
    } catch (err) {
      console.error("Failed to fetch orders", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const loadInitialOrders = async () => {
      await fetchOrders();
    };

    loadInitialOrders();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);
  const handleCancelOrder = async (orderId) => {
    if (
      !window.confirm(
        "Are you sure you want to cancel this order? This will refund the stock.",
      )
    )
      return;
    try {
      await axiosClient.put(`/orders/${orderId}/cancel`);
      alert("Order cancelled successfully!");
      fetchOrders(); // Refresh list
    } catch (err) {
      alert(err.response?.data?.detail || "Failed to cancel order");
    }
  };

  if (loading)
    return (
      <div className="text-center mt-20 text-xl font-semibold">
        Loading orders...
      </div>
    );

  return (
    <div className="min-h-screen bg-gray-50">
      <nav className="bg-white shadow-sm sticky top-0 z-10">
        <div className="max-w-4xl mx-auto px-4 h-16 flex items-center justify-between">
          <h1
            className="text-2xl font-bold text-gray-900 cursor-pointer"
            onClick={() => navigate("/")}
          >
            E-Commerce Store
          </h1>
          <button
            onClick={() => navigate("/")}
            className="text-blue-600 font-medium hover:underline"
          >
            Back to Store
          </button>
        </div>
      </nav>

      <main className="max-w-4xl mx-auto px-4 py-8">
        <h2 className="text-2xl font-bold text-gray-800 mb-6">
          Your Order History
        </h2>

        {orders.length === 0 ? (
          <div className="bg-white p-8 rounded-lg shadow text-center">
            <p className="text-gray-500 text-lg">
              You haven't placed any orders yet.
            </p>
          </div>
        ) : (
          <div className="space-y-6">
            {orders.map((order) => (
              <div
                key={order.id}
                className="bg-white rounded-lg shadow overflow-hidden border border-gray-200"
              >
                {/* Order Header */}
                <div className="bg-gray-50 p-4 border-b border-gray-200 flex justify-between items-center">
                  <div>
                    <p className="text-sm text-gray-500">Order #{order.id}</p>
                    <p className="text-sm text-gray-500">
                      {new Date(order.createdAt).toLocaleDateString()}
                    </p>
                  </div>
                  <div className="text-right">
                    <span
                      className={`px-3 py-1 rounded-full text-xs font-bold ${
                        order.status === "CONFIRMED"
                          ? "bg-blue-100 text-blue-800"
                          : order.status === "SHIPPED"
                            ? "bg-yellow-100 text-yellow-800"
                            : order.status === "CANCELLED"
                              ? "bg-red-100 text-red-800"
                              : "bg-green-100 text-green-800"
                      }`}
                    >
                      {order.status}
                    </span>
                    <p className="text-lg font-bold text-gray-900 mt-1">
                      ₹{order.totalAmount.toFixed(2)}
                    </p>

                    {/* SHOW CANCEL BUTTON ONLY IF CONFIRMED OR PENDING */}
                    {(order.status === "CONFIRMED" ||
                      order.status === "PENDING") && (
                      <button
                        onClick={() => handleCancelOrder(order.id)}
                        className="text-sm text-red-600 hover:underline mt-2 block ml-auto"
                      >
                        Cancel Order
                      </button>
                    )}
                  </div>
                </div>

                {/* Order Items */}
                <ul className="divide-y divide-gray-100">
                  {order.orderItems.map((item) => (
                    <li
                      key={item.id}
                      className="p-4 flex items-center justify-between"
                    >
                      <div className="flex items-center space-x-4">
                        <img
                          src={
                            item.imageUrl || "https://via.placeholder.com/50"
                          }
                          alt={item.name}
                          className="w-12 h-12 rounded object-cover"
                        />
                        <div>
                          <p className="font-medium text-gray-800">
                            {item.name}
                          </p>
                          <p className="text-sm text-gray-500">
                            Qty: {item.quantity}
                          </p>
                        </div>
                      </div>
                      <p className="font-medium text-gray-800">
                        ₹{item.subTotal.toFixed(2)}
                      </p>
                    </li>
                  ))}
                </ul>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}
