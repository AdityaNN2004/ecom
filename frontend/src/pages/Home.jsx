import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import axiosClient from "../api/axiosClient";
import ProductCard from "../components/ProductCard";
import { getUserRole } from "../utils/auth";
import { toast } from "react-toastify";

export default function Home() {
  const navigate = useNavigate();
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const [searchTerm, setSearchTerm] = useState("");
  const [category, setCategory] = useState("");

  const role = getUserRole();

  useEffect(() => {
    const delayDebounceFn = setTimeout(() => {
      const fetchProducts = async () => {
        setLoading(true);
        try {
          const response = await axiosClient.get("/products", {
            params: {
              keyword: searchTerm || null,
              category: category || null,
              page: page,
              size: 8,
            },
          });

          const activeProducts = response.data.content.filter(
            (p) => p.isActive !== false && p.active !== false,
          );

          setProducts(activeProducts);
          setTotalPages(response.data.totalPages);
          setError("");
        } catch (err) {
          console.error(err);
          setError("Failed to load products.");
        } finally {
          setLoading(false);
        }
      };

      fetchProducts();
    }, 300);

    return () => clearTimeout(delayDebounceFn);
  }, [searchTerm, category, page]);

  const handleLogout = () => {
    localStorage.removeItem("token");
    window.location.href = "/login";
  };

  // ONLY ONE handleAddToCart function now
  const handleAddToCart = async (productId) => {
    try {
      await axiosClient.post("/cart", { productId, quantity: 1 });
      toast.success("Item added to cart!");
    } catch (err) {
      toast.error("Failed to add to cart.");
    }
  };

  const handleSearchChange = (e) => {
    setSearchTerm(e.target.value);
    setPage(0);
  };

  const handleCategoryChange = (e) => {
    setCategory(e.target.value);
    setPage(0);
  };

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

            <div className="flex items-center space-x-4">
              {role === "ADMIN" && (
                <button
                  onClick={() => navigate("/admin")}
                  className="text-white bg-gray-800 px-4 py-2 rounded font-bold hover:bg-gray-900"
                >
                  Admin Dashboard
                </button>
              )}
              <button
                onClick={() => navigate("/profile")}
                className="text-gray-600 hover:text-blue-600 font-medium"
              >
                Profile
              </button>
              <button
                onClick={() => navigate("/orders")}
                className="text-gray-600 hover:text-blue-600 font-medium"
              >
                My Orders
              </button>
              <button
                onClick={() => navigate("/cart")}
                className="text-gray-600 hover:text-blue-600 font-medium"
              >
                Cart
              </button>
              <button
                onClick={handleLogout}
                className="bg-red-50 text-red-600 px-4 py-2 rounded-md font-medium hover:bg-red-100 transition"
              >
                Logout
              </button>
            </div>
          </div>
        </div>
      </nav>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="flex flex-col md:flex-row justify-between items-center mb-6">
          <h2 className="text-2xl font-bold text-gray-800">
            Featured Products
          </h2>

          <div className="flex flex-col sm:flex-row gap-3 w-full md:w-auto mt-4 md:mt-0">
            <input
              type="text"
              placeholder="Search products..."
              value={searchTerm}
              onChange={handleSearchChange}
              className="p-2 border border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500 w-full sm:w-64"
            />
            <select
              value={category}
              onChange={handleCategoryChange}
              className="p-2 border border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500 w-full sm:w-48 bg-white"
            >
              <option value="">All Categories</option>
              <option value="ELECTRONICS">Electronics</option>
              <option value="CLOTHING">Clothing</option>
              <option value="BOOKS">Books</option>
              <option value="HOME_GARDEN">Home & Garden</option>
            </select>
          </div>
        </div>

        {loading && (
          <p className="text-center text-gray-500 text-lg py-10">
            Loading products...
          </p>
        )}
        {error && <p className="text-center text-red-500">{error}</p>}

        {!loading && !error && products.length === 0 && (
          <div className="text-center py-20 bg-white rounded-lg shadow-sm">
            <h3 className="text-xl font-medium text-gray-500">
              No products found.
            </h3>
            <p className="text-gray-400 mt-2">
              Try adjusting your search or category filter.
            </p>
          </div>
        )}

        <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
          {products.map((product) => (
            <ProductCard
              key={product.id}
              product={product}
              onAddToCart={handleAddToCart}
            />
          ))}
        </div>

        {!loading && totalPages > 1 && (
          <div className="flex justify-center items-center mt-12 space-x-4">
            <button
              disabled={page === 0}
              onClick={() => setPage(page - 1)}
              className="bg-white border border-gray-300 text-gray-700 px-4 py-2 rounded-md shadow-sm hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed transition"
            >
              Previous
            </button>
            <span className="font-medium text-gray-700">
              Page {page + 1} of {totalPages}
            </span>
            <button
              disabled={page >= totalPages - 1}
              onClick={() => setPage(page + 1)}
              className="bg-white border border-gray-300 text-gray-700 px-4 py-2 rounded-md shadow-sm hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed transition"
            >
              Next
            </button>
          </div>
        )}
      </main>
    </div>
  );
}
