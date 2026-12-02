export default function ProductCard({ product, onAddToCart }) {
  return (
    <div className="bg-white rounded-lg shadow-md hover:shadow-xl transition-shadow duration-300 overflow-hidden flex flex-col">
      <div className="h-48 bg-gray-200 flex items-center justify-center">
        {/* Fallback image if product.imageUrl is missing */}
        <img
          src={
            product.imageUrl ||
            "https://via.placeholder.com/300x200?text=No+Image"
          }
          alt={product.name}
          className="w-full h-full object-cover"
        />
      </div>

      <div className="p-4 flex flex-col grow">
        <h3 className="text-lg font-bold text-gray-800 truncate">
          {product.name}
        </h3>
        <p className="text-sm text-gray-500 mb-4 line-clamp-2">
          {product.description}
        </p>

        <div className="mt-auto flex justify-between items-center">
          <span className="text-xl font-bold text-blue-600">
            ₹{product.price}
          </span>
          <button
            onClick={() => onAddToCart(product.id)}
            className="bg-blue-600 text-white px-3 py-1.5 rounded text-sm hover:bg-blue-700 transition"
          >
            Add to Cart
          </button>
        </div>
      </div>
    </div>
  );
}
