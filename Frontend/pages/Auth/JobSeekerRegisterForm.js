import React, { useState } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom";
import "./JobSeekerRegisterForm.css"; // Import CSS

export default function JobSeekerRegisterForm() {
  const [form, setForm] = useState({
    name: "",
    email: "",
    password: ""
  });
  const [err, setErr] = useState(null);
  const [showPassword, setShowPassword] = useState(false);
  const navigate = useNavigate();

  const onChange = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setErr(null);
    try {
      await axios.post("http://localhost:8090/auth/register", { ...form, role: "JOBSEEKER" });
      navigate("/login");
    } catch (error) {
      setErr(error.response?.data || error.message);
    }
  };

  return (
    <div className="jobseeker-form-container">
      <h3 className="form-title">JobSeeker Registration</h3>
      <p className="form-subtitle">Join JobConnect to find your dream job!</p>

      <form onSubmit={submit} className="jobseeker-form">
        <input required placeholder="Full name" value={form.name} onChange={onChange("name")} />
        <input required placeholder="Email" value={form.email} onChange={onChange("email")} />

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
          <button type="submit" className="register-btn">Register</button>
          <button type="button" className="login-btn" onClick={() => navigate("/login")}>
            Back to Login
          </button>
        </div>

        {err && <div className="error-message">{String(err)}</div>}
      </form>
    </div>
  );
}
