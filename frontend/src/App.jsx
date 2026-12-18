import { useState, useEffect } from "react";
import {
  ShoppingCart, Search, Heart, Star, Anchor,
  ArrowRight, ShieldCheck, Headphones, Gift,
  Plus, Minus, Trash2
} from "lucide-react";
import "./App.css";

const productDetails = {
  1: { category: "Electronics", emoji: "💻", rating: 4.9 },
  2: { category: "Electronics", emoji: "📱", rating: 4.8 },
  3: { category: "Accessories", emoji: "🎧", rating: 4.7 }
};

function App() {
  const [cart, setCart] = useState([]);
  const [search, setSearch] = useState("");
  const [favorites, setFavorites] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [ordering, setOrdering] = useState(false);
  const [orderMessage, setOrderMessage] = useState("");
  const [orderResults, setOrderResults] = useState([]);

  useEffect(() => {
    fetch("/api/products")
      .then(response => {
        if (!response.ok) throw new Error("Unable to load products");
        return response.json();
      })
      .then(data => {
        setProducts(data.map(product => ({
          ...product,
          ...productDetails[product.id],
          emoji: productDetails[product.id]?.emoji || "📦",
          category: productDetails[product.id]?.category || "Products",
          rating: productDetails[product.id]?.rating || 4.5
        })));
      })
      .catch(() => setError("Could not load products. Please try again."))
      .finally(() => setLoading(false));
  }, []);

  const filtered = products.filter(product =>
    product.name.toLowerCase().includes(search.toLowerCase())
  );

  const addToCart = product => {
    setCart(old => {
      const existing = old.find(item => item.id === product.id);
      if (existing) {
        return old.map(item =>
          item.id === product.id
            ? { ...item, quantity: item.quantity + 1 }
            : item
        );
      }
      return [...old, { ...product, quantity: 1 }];
    });
    setOrderMessage("");
  };

  const changeQuantity = (id, amount) => {
    setCart(old =>
      old.map(item =>
        item.id === id
          ? { ...item, quantity: item.quantity + amount }
          : item
      ).filter(item => item.quantity > 0)
    );
  };

  const removeFromCart = id => {
    setCart(old => old.filter(item => item.id !== id));
  };

  const cartTotal = cart.reduce(
    (total, item) => total + Number(item.price) * item.quantity, 0
  );

  const toggleFavorite = id => {
    setFavorites(old =>
      old.includes(id) ? old.filter(x => x !== id) : [...old, id]
    );
  };

  const placeOrder = async () => {
    if (!cart.length || ordering) return;

    setOrdering(true);
    setOrderMessage("Processing your order...");
    setOrderResults([]);

    const results = [];

    try {
      for (const item of cart) {
        const response = await fetch("/api/orders", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            customerId: 1,
            productId: item.id,
            quantity: item.quantity
          })
        });

        const data = await response.json();

        if (!response.ok) {
          throw new Error(data.detail || data.message || data.error || "Order failed");
        }

        results.push(data);
        setOrderResults([...results]);
      }

      setCart([]);
      setOrderMessage("Your order has been placed successfully!");
    } catch (err) {
      setOrderMessage(
        results.length
          ? "Some orders were placed, but another order failed. Please check the results below."
          : "Order failed: " + err.message
      );
    } finally {
      setOrdering(false);
    }
  };

  return (
    <div className="app">
      <nav className="navbar">
        <a className="logo" href="#">
          <span className="skull">☠</span>
          <span>Grand Line<br/><b>Market</b></span>
        </a>

        <div className="nav-links">
          <a href="#">Home</a>
          <a href="#products">Shop</a>
          <a href="#products">Categories</a>
          <a href="#about">About</a>
        </div>

        <button className="cart-button" onClick={() =>
          document.getElementById("cart")?.scrollIntoView({ behavior: "smooth" })
        }>
          <ShoppingCart size={19}/>
          Cart <span className="cart-count">
            {cart.reduce((sum, item) => sum + item.quantity, 0)}
          </span>
        </button>
      </nav>

      <header className="hero">
        <div className="hero-content">
          <div className="eyebrow">⚓ SHOP · EXPLORE · DREAM ⚓</div>
          <h1>Grand Line<br/><span>Market</span></h1>
          <p>Set sail for amazing deals on anime merchandise and more!</p>
          <a href="#products" className="hero-button">
            <ShoppingCart size={19}/> Start Shopping <ArrowRight size={18}/>
          </a>
          <div className="hero-note">⚓ Your One Piece Journey Begins Here!</div>
        </div>

        <div className="hero-art">
          <div className="hero-sun"></div>
          <div className="hero-compass">🧭</div>
          <div className="luffy-art">
            <div className="straw-hat">👒</div>
            <div className="luffy-face">😁</div>
            <div className="luffy-body">🟥</div>
            <div className="luffy-label">MONKEY D. LUFFY</div>
          </div>
          <div className="pirate-ship">⛵</div>
          <div className="hero-island">🏝️</div>
          <div className="hero-waves">🌊 🌊 🌊</div>
        </div>
      </header>

      <section className="features">
        <div><Anchor/><p><b>Free Shipping</b><small>On orders over ₹999</small></p></div>
        <div><ShieldCheck/><p><b>Secure Payment</b><small>Safe checkout experience</small></p></div>
        <div><Headphones/><p><b>24/7 Support</b><small>We're here to help</small></p></div>
        <div><Gift/><p><b>Happy Customers</b><small>Join our crew!</small></p></div>
      </section>

      <main id="products" className="products-section">
        <div className="section-heading">
          <div>
            <span className="section-label">⚓ THE TREASURE COLLECTION ⚓</span>
            <h2>Our Treasure Collection</h2>
            <p>Discover our available products.</p>
          </div>
          <div className="search-box">
            <Search size={18}/>
            <input
              value={search}
              onChange={e => setSearch(e.target.value)}
              placeholder="Search products..."
            />
          </div>
        </div>

        <div className="shop-layout">
          <div className="product-grid">
            {loading && <p>Loading treasures...</p>}
            {error && <p>{error}</p>}

            {filtered.map(product => (
              <article className="product-card" key={product.id}>
                <div className="product-art">
                  <span className="product-emoji">{product.emoji}</span>
                  <button
                    className={`heart ${favorites.includes(product.id) ? "liked" : ""}`}
                    onClick={() => toggleFavorite(product.id)}
                  >
                    <Heart size={19} fill={favorites.includes(product.id) ? "currentColor" : "none"}/>
                  </button>
                </div>
                <div className="product-info">
                  <small>{product.category}</small>
                  <h3>{product.name}</h3>
                  <div className="rating">
                    <Star size={14} fill="currentColor"/> {product.rating}
                  </div>
                  <div className="product-bottom">
                    <b>₹{Number(product.price).toLocaleString("en-IN")}</b>
                    <button onClick={() => addToCart(product)}>
                      <ShoppingCart size={14}/> Add to Cart
                    </button>
                  </div>
                </div>
              </article>
            ))}
            {!loading && !error && filtered.length === 0 &&
              <p>No treasures found. Try another search!</p>}
          </div>

          <aside className="adventure-card">
            <span>THE GRAND ADVENTURE</span>
            <h2>Adventure<br/>Awaits!</h2>
            <div className="adventure-skull">☠️</div>
            <p>Join the crew. Find your treasure.</p>
            <a href="#products">Explore More →</a>
          </aside>
        </div>

        <section id="cart" className="cart-panel">
          <span className="section-label">⚓ YOUR SHOPPING BAG ⚓</span>
          <h2>Shopping Cart ({cart.length} products)</h2>

          {cart.length === 0 && <p>Your cart is empty. Add some treasures!</p>}

          {cart.map(item => (
            <div className="cart-row" key={item.id}>
              <span>{item.emoji} {item.name}</span>
              <span>₹{Number(item.price).toLocaleString("en-IN")}</span>
              <div className="cart-quantity">
                <button onClick={() => changeQuantity(item.id, -1)}><Minus size={14}/></button>
                <b>{item.quantity}</b>
                <button onClick={() => changeQuantity(item.id, 1)}><Plus size={14}/></button>
              </div>
              <button onClick={() => removeFromCart(item.id)}><Trash2 size={17}/></button>
              <b>₹{(Number(item.price) * item.quantity).toLocaleString("en-IN")}</b>
            </div>
          ))}

          <h3>Grand Total: ₹{cartTotal.toLocaleString("en-IN")}</h3>

          <button
            className="checkout-btn"
            disabled={!cart.length || ordering}
            onClick={placeOrder}
          >
            {ordering ? "Processing..." : "Place Order"}
          </button>

          {orderMessage && <p className="order-message">{orderMessage}</p>}

          {orderResults.map(order => (
            <div className="order-result" key={order.orderId}>
              <b>Order #{order.orderId}</b>
              <p>Product: {order.product}</p>
              <p>Customer: {order.customerName}</p>
              <p>Total: ₹{Number(order.totalPrice).toLocaleString("en-IN")}</p>
              <p>Payment: {order.paymentStatus}</p>
              <p>Order Status: {order.status}</p>
              <p>Notification: {order.notificationStatus || "Not confirmed"}</p>
            </div>
          ))}
        </section>
      </main>

      <section id="about" className="adventure">
        <span>⚓ THE SPIRIT OF EXPLORATION ⚓</span>
        <h2>Dream Big. Shop Grand Line.</h2>
        <p>Every treasure has a story. Start your adventure with us!</p>
      </section>

      <footer>
        <div className="logo">☠ Grand Line <b>Market</b></div>
        <p>© 2026 Grand Line Market. All adventures welcome.</p>
      </footer>
    </div>
  );
}

export default App;
