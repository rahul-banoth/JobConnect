import React, { useState } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom";
import "./EmployeeRegisterForm.css";

export default function EmployeeRegisterForm() {
  const [form, setForm] = useState({
    name: "",
    companyName: "",
    email: "",
    password: "",
  });
  const [err, setErr] = useState(null);
  const [showPassword, setShowPassword] = useState(false);
  const navigate = useNavigate();

  const onChange = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setErr(null);
    try {
      await axios.post("http://localhost:8090/auth/register", { ...form, role: "EMPLOYER" });
      navigate("/login");
    } catch (error) {
      setErr(error.response?.data || error.message);
    }
  };

  return (
    <div className="employee-register-page">
      <div className="animated-bg"></div>

      <div className="employee-register-container">
        <div className="employee-header">
          <h2>Employer Registration</h2>
          <p>Join JobConnect to post jobs and hire top talent for your company.</p>
        </div>

        <form onSubmit={submit} className="employee-register-form">
          <input
            required
            placeholder="Your Name"
            value={form.name}
            onChange={onChange("name")}
          />
          <input
            required
            placeholder="Company Name"
            value={form.companyName}
            onChange={onChange("companyName")}
          />
          <input
            required
            type="email"
            placeholder="Email"
            value={form.email}
            onChange={onChange("email")}
          />

          <div className="password-container">
            <input
              required
              type={showPassword ? "text" : "password"}
              placeholder="Password"
              value={form.password}
              onChange={onChange("password")}
            />
            <span
              className="toggle-password"
              onClick={() => setShowPassword(!showPassword)}
            >
              {showPassword ? "🙈" : "👁️"}
            </span>
          </div>

          <div className="form-buttons">
            <button type="button" onClick={() => navigate("/login")} className="back-btn">
              Back to Login
            </button>
            <button type="submit" className="submit-btn">
              Register
            </button>
          </div>

          {err && <div className="error-message">{String(err)}</div>}
        </form>
      </div>
    </div>
  );
}
