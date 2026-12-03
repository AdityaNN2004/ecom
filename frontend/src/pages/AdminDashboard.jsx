import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import axiosClient from "../api/axiosClient";
import { getUserRole } from "../utils/auth";
import { toast } from "react-toastify"; // <-- Added import

export default function AdminDashboard() {
  const navigate = useNavigate();
  const role = getUserRole();

  const [product, setProduct] = useState({
    name: "",
    description: "",
    price: "",
    stocks: "",
    category: "ELECTRONICS",
    imageUrl: "",
    isActive: true,
  });

  const [orders, setOrders] = useState([]);
  const [ordersLoading, setOrdersLoading] = useState(true);

  const fetchOrders = async () => {
    try {
      const response = await axiosClient.get("/orders/admin/all");
      setOrders(response.data);
    } catch (err) {
      console.error("Failed to fetch admin orders", err);
    } finally {
      setOrdersLoading(false);
    }
  };

  useEffect(() => {
    const loadAdminData = async () => {
      if (role === "ADMIN") {
        await fetchOrders();
      }
    };

    loadAdminData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [role]);

  if (role !== "ADMIN") {
    return (
      <div className="text-center mt-20 text-red-500 text-xl font-bold">
        Access Denied. Admins Only.
        <button
          onClick={() => navigate("/")}
          className="block mx-auto mt-4 text-blue-500 underline"
        >
          Go back to store
        </button>
      </div>
    );
  }

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post("/products", {
        ...product,
        price: parseFloat(product.price),
        stocks: parseInt(product.stocks),
      });
      toast.success("Product added successfully!"); // <-- Replaced message
      setProduct({
        name: "",
        description: "",
        price: "",
        stocks: "",
        category: "ELECTRONICS",
        imageUrl: "",
        isActive: true,
      });
    } catch (err) {
      toast.error("Failed to add product."); // <-- Replaced message
    }
  };

  const handleStatusChange = async (orderId, newStatus) => {
    try {
      await axiosClient.put(`/orders/${orderId}/status`, { status: newStatus });
      toast.success(`Order #${orderId} updated to ${newStatus}`); // <-- Added success toast
      fetchOrders();
    } catch (err) {
      toast.error("Failed to update status"); // <-- Replaced alert
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 p-8">
      <div className="max-w-6xl mx-auto space-y-6">
        <div className="flex justify-between items-center bg-white p-4 rounded-lg shadow-sm">
          <h2 className="text-2xl font-bold text-gray-800">Admin Dashboard</h2>
          <button
            onClick={() => navigate("/")}
            className="text-blue-600 hover:underline"
          >
            Back to Store
          </button>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="bg-white p-6 rounded-lg shadow-md h-fit">
            <h3 className="text-xl font-bold mb-4">Add New Product</h3>
            <form onSubmit={handleSubmit} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700">
                  Product Name
                </label>
                <input
                  type="text"
                  required
                  value={product.name}
                  onChange={(e) =>
                    setProduct({ ...product, name: e.target.value })
                  }
                  className="mt-1 w-full p-2 border rounded"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">
                  Description
                </label>
                <textarea
                  required
                  value={product.description}
                  onChange={(e) =>
                    setProduct({ ...product, description: e.target.value })
                  }
                  className="mt-1 w-full p-2 border rounded"
                  rows="2"
                ></textarea>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700">
                    Price (₹)
                  </label>
                  <input
                    type="number"
                    step="0.01"
                    required
                    value={product.price}
                    onChange={(e) =>
                      setProduct({ ...product, price: e.target.value })
                    }
                    className="mt-1 w-full p-2 border rounded"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700">
                    Stock
                  </label>
                  <input
                    type="number"
                    required
                    value={product.stocks}
                    onChange={(e) =>
                      setProduct({ ...product, stocks: e.target.value })
                    }
                    className="mt-1 w-full p-2 border rounded"
                  />
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">
                  Category
                </label>
                <select
                  value={product.category}
                  onChange={(e) =>
                    setProduct({ ...product, category: e.target.value })
                  }
                  className="mt-1 w-full p-2 border rounded"
                >
                  <option value="ELECTRONICS">Electronics</option>
                  <option value="CLOTHING">Clothing</option>
                  <option value="BOOKS">Books</option>
                  <option value="HOME_GARDEN">Home & Garden</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">
                  Image URL
                </label>
                <input
                  type="url"
                  value={product.imageUrl}
                  onChange={(e) =>
                    setProduct({ ...product, imageUrl: e.target.value })
                  }
                  className="mt-1 w-full p-2 border rounded"
                  placeholder="https://example.com/image.jpg"
                />
              </div>
              <button
                type="submit"
                className="w-full bg-blue-600 text-white py-2 rounded hover:bg-blue-700 font-bold"
              >
                Add Product
              </button>
            </form>
          </div>

          <div className="bg-white p-6 rounded-lg shadow-md">
            <h3 className="text-xl font-bold mb-4">Store Orders</h3>

            {ordersLoading ? (
              <p className="text-gray-500">Loading orders...</p>
            ) : orders.length === 0 ? (
              <p className="text-gray-500">No orders have been placed yet.</p>
            ) : (
              <div className="space-y-4 max-h-[700px] overflow-y-auto pr-2">
                {orders.map((order) => (
                  <div
                    key={order.id}
                    className="border border-gray-200 p-4 rounded-lg"
                  >
                    <div className="flex justify-between items-start mb-2">
                      <div>
                        <p className="font-bold text-gray-800">
                          Order #{order.id}
                        </p>
                        <p className="text-sm text-gray-500">
                          {new Date(order.createdAt).toLocaleDateString()}
                        </p>
                        <p className="text-sm font-semibold mt-1">
                          Total: ₹{order.totalAmount}
                        </p>
                      </div>

                      <select
                        value={order.status}
                        onChange={(e) =>
                          handleStatusChange(order.id, e.target.value)
                        }
                        className="p-2 border rounded text-sm font-bold bg-gray-50 cursor-pointer"
                      >
                        <option value="PENDING">PENDING</option>
                        <option value="CONFIRMED">CONFIRMED</option>
                        <option value="SHIPPED">SHIPPED</option>
                        <option value="DELIVERED">DELIVERED</option>
                        <option value="CANCELLED">CANCELLED</option>
                      </select>
                    </div>

                    <div className="text-sm text-gray-600 mt-2 bg-gray-50 p-2 rounded">
                      {order.orderItems.map((item) => (
                        <div
                          key={item.id}
                          className="flex justify-between py-1 border-b border-gray-100 last:border-0"
                        >
                          <span>
                            {item.quantity}x {item.name}
                          </span>
                          <span>₹{item.subTotal}</span>
                        </div>
                      ))}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
