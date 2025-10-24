import React from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";

export default function Navbar() {
  const navigate = useNavigate();
  const location = useLocation(); // to track current active path

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    navigate("/"); // Redirect to main home page
  };

  return (
    <nav
      style={{
        display: "flex",
        justifyContent: "space-between",
        alignItems: "center",
        padding: "12px 20px",
        borderBottom: "1px solid #e5e7eb",
        background: "#ffffff",
        boxShadow: "0 2px 4px rgba(0,0,0,0.05)",
        position: "sticky",
        top: 0,
        zIndex: 1000,
        flexWrap: "wrap",
      }}
    >
      {/* Logo */}
      <div style={{ fontWeight: 700, fontSize: 24 }}>
        <Link
          to="/jobseeker/dashboard"
          style={{ textDecoration: "none", color: "#111827" }}
        >
          JobConnect
        </Link>
      </div>

      {/* Nav Links */}
      <div
        style={{
          display: "flex",
          gap: "24px",
          justifyContent: "center",
          flexGrow: 1,
          marginTop: "8px",
        }}
      >
        {[
          { name: "Home", path: "/jobseeker/dashboard" },
          { name: "Jobs", path: "/jobseeker/jobs" },
          { name: "My Applications", path: "/jobseeker/applications" },
          { name: "", path: "/jobseeker/profile" },
        ].map((link) => {
          const isActive = location.pathname === link.path; // check active link
          return (
            <Link
              key={link.name}
              to={link.path}
              style={{
                textDecoration: "none",
                color: isActive ? "#fff" : "#2563eb",
                backgroundColor: isActive ? "#2563eb" : "transparent",
                padding: "6px 12px",
                borderRadius: "6px",
                fontWeight: 500,
                fontSize: 16,
                transition: "all 0.2s ease",
              }}
              onMouseEnter={(e) => {
                if (!isActive) {
                  e.target.style.color = "#1d4ed8";
                  e.target.style.transform = "scale(1.05)";
                }
              }}
              onMouseLeave={(e) => {
                if (!isActive) {
                  e.target.style.color = "#2563eb";
                  e.target.style.transform = "scale(1)";
                }
              }}
            >
              {link.name}
            </Link>
          );
        })}
      </div>

      {/* Logout */}
      <div style={{ marginTop: "8px" }}>
        <button
          onClick={handleLogout}
          style={{
            background: "#ef4444",
            color: "#fff",
            border: "none",
            padding: "8px 16px",
            borderRadius: 6,
            cursor: "pointer",
            fontWeight: 500,
            transition: "background 0.2s, transform 0.2s",
          }}
          onMouseEnter={(e) => {
            e.target.style.background = "#dc2626";
            e.target.style.transform = "scale(1.05)";
          }}
          onMouseLeave={(e) => {
            e.target.style.background = "#ef4444";
            e.target.style.transform = "scale(1)";
          }}
        >
          Logout
        </button>
      </div>
    </nav>
  );
}
