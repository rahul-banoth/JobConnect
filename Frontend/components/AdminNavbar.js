import React, { useContext } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import { AuthContext } from "../context/AuthContext";
import "./AdminNavbar.css";

export default function AdminNavbar() {
  const { logout } = useContext(AuthContext);
  const navigate = useNavigate();
  const location = useLocation();

  const handleLogout = () => {
    logout();
    navigate("/");
  };

  return (
    <nav className="admin-navbar">
      <div className="admin-navbar-logo">JobConnect Admin</div>

      <div className="admin-navbar-links">
        <Link
          to="/admin/dashboard"
          className={`admin-link ${location.pathname === "/admin/dashboard" ? "active" : ""}`}
        >
          Home
        </Link>

        <Link
          to="/admin/pending-employers"
          className={`admin-link ${location.pathname === "/admin/pending-employers" ? "active" : ""}`}
        >
          Pending Employers
        </Link>

        <Link
          to="/admin/approved-employers"
          className={`admin-link ${location.pathname === "/admin/approved-employers" ? "active" : ""}`}
        >
          Approved Employers
        </Link>

        <Link
          to="/admin/hired-candidates"
          className={`admin-link ${location.pathname === "/admin/hired-candidates" ? "active" : ""}`}
        >
          Hired Candidates
        </Link>

        <span className="admin-logout" onClick={handleLogout}>
          Logout
        </span>
      </div>
    </nav>
  );
}
