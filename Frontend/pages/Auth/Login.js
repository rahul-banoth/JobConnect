// src/pages/Auth/Login.js
import React, { useState, useContext } from "react";
import { useNavigate } from "react-router-dom";
import { AuthContext } from "../../context/AuthContext";
import "./Login.css";

export default function Login() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const { login } = useContext(AuthContext);
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    // normalize email
    const cleanEmail = (email || "").trim().toLowerCase();

    if (!cleanEmail) {
      setError("Please enter a valid email.");
      return;
    }

    try {
      const response = await fetch("http://localhost:8090/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email: cleanEmail, password }),
      });

      if (response.ok) {
        const data = await response.json();
        // store login context (your AuthContext should store token / user)
        login({ name: data.name, role: data.role, email: cleanEmail }, data.token);

        // role-based redirect
        if (data.role === "JOBSEEKER") navigate("/jobseeker/dashboard");
        else if (data.role === "EMPLOYER") navigate("/employee/dashboard");
        else if (data.role === "ADMIN") navigate("/admin/dashboard");
        else navigate("/");
        return;
      }

      // If login failed (e.g., 401), check account status endpoint
      // Note: do not call admin-only endpoints; use public /auth/status
      const statusRes = await fetch(`http://localhost:8090/auth/status?email=${encodeURIComponent(cleanEmail)}`);
      if (statusRes.ok) {
        const statusObj = await statusRes.json();

        if (statusObj.found) {
          const st = (statusObj.status || "").toUpperCase();
          if (st === "PENDING") {
            setError("⏳ Your account is waiting for admin approval. Please check back in 48 hours.");
            return;
          } else if (st === "REJECTED") {
            // show rejection reason if present
            setError(`❌ Your account was rejected. Reason: ${statusObj.reason || "Not specified"}`);
            return;
          } else if (st === "APPROVED") {
            // approved but login failed -> wrong password
            setError("Invalid credentials. Please check your email/password.");
            return;
          } else {
            // any other status
            setError("Invalid credentials.");
            return;
          }
        } else {
          // account not found
          setError("Invalid credentials.");
          return;
        }
      } else {
        // status endpoint didn't respond ok, fallback message
        setError("Invalid credentials");
        return;
      }
    } catch (err) {
      console.error("Login error:", err);
      setError("Network error: Could not reach server. Please try again.");
    }
  };

  return (
    <div className="login-page">
      <div className="login-header">
        <h1>Welcome to JobConnect</h1>
        <p>Discover your dream job or hire top talent with JobConnect!</p>
      </div>

      <div className="login-card">
        <h2>Login</h2>
        <form onSubmit={handleSubmit} className="login-form">
          <input
            type="email"
            placeholder="Email"
            value={email}
            required
            onChange={(e) => setEmail(e.target.value)}
          />

          <div className="password-container">
            <input
              type={showPassword ? "text" : "password"}
              placeholder="Password"
              value={password}
              required
              onChange={(e) => setPassword(e.target.value)}
            />
            <span
              className="toggle-password"
              onClick={() => setShowPassword(!showPassword)}
            >
              {showPassword ? "🙈" : "👁️"}
            </span>
          </div>

          <button type="submit" className="login-btn">Login</button>
          {error && <p className="error-msg">{error}</p>}
        </form>

        <p className="register-text">
          Don’t have an account?{" "}
          <span onClick={() => navigate("/register")}>Register here</span>
        </p>
      </div>

      <footer className="login-footer">
        Contact Us: support@jobconnect.com | +91 9876543210
      </footer>
    </div>
  );
}
