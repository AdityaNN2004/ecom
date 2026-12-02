import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import axiosClient from "../api/axiosClient";

export default function Cart() {
  const [cartItems, setCartItems] = useState([]);
  const [addresses, setAddresses] = useState([]);
  const [selectedAddressId, setSelectedAddressId] = useState("");
  const [loading, setLoading] = useState(true);
  const [placingOrder, setPlacingOrder] = useState(false);
  
  // State for the Simulated Payment Modal
  const [showPaymentModal, setShowPaymentModal] = useState(false);

  const navigate = useNavigate();

  const fetchData = async () => {
    try {
      const [cartRes, addressRes] = await Promise.all([
        axiosClient.get("/cart"),
        axiosClient.get("/addresses"),
      ]);

      setCartItems(cartRes.data);
      setAddresses(addressRes.data);

      const defaultAddr = addressRes.data.find((a) => a.isDefault);
      if (defaultAddr) {
        setSelectedAddressId(defaultAddr.id);
      } else if (addressRes.data.length > 0) {
        setSelectedAddressId(addressRes.data[0].id);
      }
    } catch (err) {
      console.error("Failed to fetch data", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const loadInitialData = async () => {
      await fetchData();
    };
    loadInitialData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleRemove = async (productId) => {
    try {
      await axiosClient.delete(`/cart/items/${productId}`);
      setLoading(true);
      fetchData();
    } catch (err) {
      alert("Failed to remove item");
      console.error("Error: ", err);
    }
  };

  // This function is called when the user clicks "Pay" in the mock modal
  const handlePlaceOrder = async () => {
    setPlacingOrder(true);
    try {
      await axiosClient.post("/orders", { addressId: selectedAddressId });
      alert("Payment Successful! Order placed.");
      navigate("/orders");
    } catch (err) {
      alert("Failed to place order. Check your stock.");
      console.error(err);
    } finally {
      setPlacingOrder(false);
      setShowPaymentModal(false);
    }
  };

  const calculateTotal = () => {
    return cartItems.reduce((total, item) => total + item.lineTotal, 0);
  };

  if (loading)
    return (
      <div className="text-center mt-20 text-xl font-semibold text-gray-600">
        Loading...
      </div>
    );

  return (
    <div className="min-h-screen bg-gray-50">
      <nav className="bg-white shadow-sm sticky top-0 z-10">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16 items-center">
            <h1
              className="text-2xl font-bold text-gray-900 tracking-tight cursor-pointer"
              onClick={() => navigate("/")}
            >
              E-Commerce Store
            </h1>
            <button
              onClick={() => navigate("/")}
              className="text-blue-600 font-medium hover:underline"
            >
              Continue Shopping
            </button>
          </div>
        </div>
      </nav>

      <main className="max-w-4xl mx-auto px-4 py-8">
        <h2 className="text-2xl font-bold text-gray-800 mb-6">
          Your Shopping Cart
        </h2>

        {cartItems.length === 0 ? (
          <div className="bg-white p-8 rounded-lg shadow text-center">
            <p className="text-gray-500 text-lg">Your cart is empty.</p>
          </div>
        ) : (
          <div className="bg-white rounded-lg shadow overflow-hidden">
            <ul className="divide-y divide-gray-200">
              {cartItems.map((item) => (
                <li
                  key={item.productId}
                  className="p-4 flex items-center justify-between"
                >
                  <div className="flex items-center space-x-4">
                    <img
                      src={item.imageUrl || "https://via.placeholder.com/100"}
                      alt={item.productName}
                      className="w-16 h-16 object-cover rounded"
                    />
                    <div>
                      <h3 className="text-lg font-medium text-gray-900">
                        {item.productName}
                      </h3>
                      <p className="text-gray-500">Qty: {item.quantity}</p>
                    </div>
                  </div>
                  <div className="flex items-center space-x-6">
                    <span className="text-lg font-bold text-gray-900">
                      ₹{item.lineTotal.toFixed(2)}
                    </span>
                    <button
                      onClick={() => handleRemove(item.productId)}
                      className="text-red-500 hover:text-red-700 text-sm font-medium"
                    >
                      Remove
                    </button>
                  </div>
                </li>
              ))}
            </ul>

            {/* Checkout Section */}
            <div className="bg-gray-50 p-6 border-t border-gray-200">
              <div className="flex justify-between items-center mb-6">
                <span className="text-xl font-bold text-gray-800">Total:</span>
                <span className="text-3xl font-bold text-blue-600">
                  ₹{calculateTotal().toFixed(2)}
                </span>
              </div>

              <div className="mb-6">
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Select Shipping Address
                </label>
                {addresses.length === 0 ? (
                  <p className="text-red-500 text-sm">
                    No addresses found. Please add an address first.
                  </p>
                ) : (
                  <select
                    value={selectedAddressId}
                    onChange={(e) => setSelectedAddressId(e.target.value)}
                    className="w-full p-3 border border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
                  >
                    {addresses.map((addr) => (
                      <option key={addr.id} value={addr.id}>
                        {addr.houseNo}, {addr.street}, {addr.city}{" "}
                        {addr.isDefault ? "(Default)" : ""}
                      </option>
                    ))}
                  </select>
                )}
              </div>

              <button
                onClick={() => {
                  if (!selectedAddressId) return alert("Select an address first.");
                  setShowPaymentModal(true);
                }}
                disabled={
                  placingOrder ||
                  cartItems.length === 0 ||
                  addresses.length === 0
                }
                className="w-full bg-blue-600 text-white py-3 px-4 rounded-md font-bold text-lg hover:bg-blue-700 transition disabled:bg-gray-400"
              >
                Proceed to Payment
              </button>
            </div>
          </div>
        )}
      </main>

      {/* SIMULATED PAYMENT MODAL */}
      {showPaymentModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white p-8 rounded-lg shadow-xl w-full max-w-md">
            <div className="flex justify-between items-center mb-6">
              <h3 className="text-2xl font-bold text-gray-800">Checkout</h3>
              <button
                onClick={() => setShowPaymentModal(false)}
                className="text-gray-500 hover:text-red-500 text-xl font-bold"
              >
                &times;
              </button>
            </div>

            <div className="mb-4">
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Card Number
              </label>
              <input
                type="text"
                placeholder="4242 4242 4242 4242"
                className="w-full p-3 border rounded focus:ring-blue-500 focus:border-blue-500"
              />
            </div>

            <div className="grid grid-cols-2 gap-4 mb-6">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Expiry
                </label>
                <input
                  type="text"
                  placeholder="MM/YY"
                  className="w-full p-3 border rounded focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  CVC
                </label>
                <input
                  type="text"
                  placeholder="123"
                  className="w-full p-3 border rounded focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
            </div>

            <div className="bg-blue-50 p-4 rounded mb-6 flex justify-between items-center">
              <span className="text-gray-700 font-medium">Amount to Pay:</span>
              <span className="text-xl font-bold text-blue-700">
                ₹{calculateTotal().toFixed(2)}
              </span>
            </div>

            <button
              onClick={handlePlaceOrder}
              disabled={placingOrder}
              className="w-full bg-green-600 text-white py-3 rounded-md font-bold text-lg hover:bg-green-700 transition flex justify-center items-center"
            >
              {placingOrder
                ? "Processing Payment..."
                : `Pay ₹${calculateTotal().toFixed(2)}`}
            </button>
            <p className="text-center text-xs text-gray-400 mt-4">
              This is a simulated payment gateway for demonstration purposes.
            </p>
          </div>
        </div>
      )}
    </div>
  );
}