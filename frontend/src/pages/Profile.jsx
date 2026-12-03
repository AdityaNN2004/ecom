import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import axiosClient from "../api/axiosClient";
import { toast } from "react-toastify"; // <-- Added import

export default function Profile() {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [addresses, setAddresses] = useState([]);
  const [loading, setLoading] = useState(true);

  const [showForm, setShowForm] = useState(false);
  const [newAddress, setNewAddress] = useState({
    houseNo: "",
    street: "",
    city: "",
    state: "",
    country: "",
    zipcode: "",
    label: "Home",
    isDefault: false,
  });

  const fetchData = async () => {
    try {
      const [userRes, addressRes] = await Promise.all([
        axiosClient.get("/users/me"),
        axiosClient.get("/addresses"),
      ]);
      setUser(userRes.data);
      setAddresses(addressRes.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const load = async () => await fetchData();
    load();
  }, []);

  const handleAddAddress = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post("/addresses", newAddress);
      toast.success("Address added successfully!"); // <-- Added success toast
      setShowForm(false);
      setNewAddress({
        houseNo: "",
        street: "",
        city: "",
        state: "",
        country: "",
        zipcode: "",
        label: "Home",
        isDefault: false,
      });
      setLoading(true);
      fetchData();
    } catch (err) {
      toast.error("Failed to add address. Check zipcode format."); // <-- Replaced alert
    }
  };

  const handleDeleteAddress = async (id) => {
    if (!window.confirm("Are you sure you want to delete this address?"))
      return;
    try {
      await axiosClient.delete(`/addresses/${id}`);
      toast.success("Address deleted successfully."); // <-- Added success toast
      setLoading(true);
      fetchData();
    } catch (err) {
      toast.error("Failed to delete address"); // <-- Replaced alert
    }
  };

  const handleSetDefault = async (id) => {
    try {
      await axiosClient.put(`/addresses/${id}/default`);
      toast.success("Default address updated."); // <-- Added success toast
      setLoading(true);
      fetchData();
    } catch (err) {
      toast.error("Failed to set default address"); // <-- Replaced alert
    }
  };

  if (loading)
    return (
      <div className="text-center mt-20 text-xl font-semibold">
        Loading profile...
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

      <main className="max-w-4xl mx-auto px-4 py-8 space-y-8">
        <div className="bg-white p-6 rounded-lg shadow-md border-t-4 border-blue-600">
          <h2 className="text-2xl font-bold text-gray-800 mb-4">My Profile</h2>
          <div className="grid grid-cols-2 gap-4 text-gray-700">
            <p>
              <span className="font-semibold">Name:</span> {user?.firstName}{" "}
              {user?.lastName}
            </p>
            <p>
              <span className="font-semibold">Email:</span> {user?.email}
            </p>
            <p>
              <span className="font-semibold">Phone:</span>{" "}
              {user?.phoneNo || "Not provided"}
            </p>
          </div>
        </div>

        <div className="bg-white p-6 rounded-lg shadow-md">
          <div className="flex justify-between items-center mb-4">
            <h2 className="text-2xl font-bold text-gray-800">My Addresses</h2>
            <button
              onClick={() => setShowForm(!showForm)}
              className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700"
            >
              {showForm ? "Cancel" : "+ Add Address"}
            </button>
          </div>

          {showForm && (
            <form
              onSubmit={handleAddAddress}
              className="mb-6 bg-gray-50 p-4 rounded border border-gray-200 space-y-3"
            >
              <div className="grid grid-cols-2 gap-3">
                <input
                  type="text"
                  placeholder="House No"
                  required
                  className="p-2 border rounded"
                  onChange={(e) =>
                    setNewAddress({ ...newAddress, houseNo: e.target.value })
                  }
                />
                <input
                  type="text"
                  placeholder="Street"
                  required
                  className="p-2 border rounded"
                  onChange={(e) =>
                    setNewAddress({ ...newAddress, street: e.target.value })
                  }
                />
                <input
                  type="text"
                  placeholder="City"
                  required
                  className="p-2 border rounded"
                  onChange={(e) =>
                    setNewAddress({ ...newAddress, city: e.target.value })
                  }
                />
                <input
                  type="text"
                  placeholder="State"
                  required
                  className="p-2 border rounded"
                  onChange={(e) =>
                    setNewAddress({ ...newAddress, state: e.target.value })
                  }
                />
                <input
                  type="text"
                  placeholder="Country"
                  required
                  className="p-2 border rounded"
                  onChange={(e) =>
                    setNewAddress({ ...newAddress, country: e.target.value })
                  }
                />
                <input
                  type="text"
                  placeholder="Zipcode (6 digits)"
                  required
                  className="p-2 border rounded"
                  onChange={(e) =>
                    setNewAddress({ ...newAddress, zipcode: e.target.value })
                  }
                />
              </div>
              <div className="flex items-center space-x-2">
                <input
                  type="checkbox"
                  checked={newAddress.isDefault}
                  onChange={(e) =>
                    setNewAddress({
                      ...newAddress,
                      isDefault: e.target.checked,
                    })
                  }
                />
                <label className="text-sm text-gray-600">
                  Set as default address
                </label>
              </div>
              <button
                type="submit"
                className="bg-green-600 text-white px-4 py-2 rounded font-bold hover:bg-green-700"
              >
                Save Address
              </button>
            </form>
          )}

          {addresses.length === 0 ? (
            <p className="text-gray-500">No addresses saved yet.</p>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {addresses.map((addr) => (
                <div
                  key={addr.id}
                  className={`p-4 border rounded-lg relative ${addr.isDefault ? "border-blue-500 bg-blue-50" : "border-gray-200"}`}
                >
                  {addr.isDefault && (
                    <span className="absolute top-2 right-2 bg-blue-600 text-white text-xs px-2 py-1 rounded">
                      Default
                    </span>
                  )}
                  <p className="font-bold text-gray-800">{addr.label}</p>
                  <p className="text-gray-600">
                    {addr.houseNo}, {addr.street}
                  </p>
                  <p className="text-gray-600">
                    {addr.city}, {addr.state} {addr.zipcode}
                  </p>
                  <p className="text-gray-600">{addr.country}</p>

                  <div className="mt-3 flex space-x-3 text-sm font-medium">
                    {!addr.isDefault && (
                      <button
                        onClick={() => handleSetDefault(addr.id)}
                        className="text-blue-600 hover:underline"
                      >
                        Set as Default
                      </button>
                    )}
                    <button
                      onClick={() => handleDeleteAddress(addr.id)}
                      className="text-red-500 hover:underline"
                    >
                      Delete
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </main>
    </div>
  );
}
