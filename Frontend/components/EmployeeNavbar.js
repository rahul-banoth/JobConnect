import React from "react";
import { NavLink, useNavigate } from "react-router-dom";
import "./EmployeeNavbar.css";

export default function EmployeeNavbar() {
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem("authToken");
    localStorage.removeItem("user");
    navigate("/");
  };

  return (
    <nav className="employee-navbar">
      {/* Logo */}
      <div className="navbar-logo">
        <NavLink
          to="/employee/dashboard"
          className={({ isActive }) => (isActive ? "active" : "")}
        >
          JobConnect
        </NavLink>
      </div>

      {/* Navigation Links */}
      <div className="navbar-links">
        <NavLink
          to="/employee/dashboard"
          className={({ isActive }) => (isActive ? "active" : "")}
        >
          Home
        </NavLink>
        <NavLink
          to="/employee/post-job"
          className={({ isActive }) => (isActive ? "active" : "")}
        >
          Post Job
        </NavLink>
        <NavLink
          to="/employee/my-jobs"
          className={({ isActive }) => (isActive ? "active" : "")}
        >
          My Jobs
        </NavLink>
        <NavLink
          to="/employee/applications"
          className={({ isActive }) => (isActive ? "active" : "")}
        >
          Applications
        </NavLink>
        <NavLink
          to="/employee/hired-candidates"
          className={({ isActive }) => (isActive ? "active" : "")}
        >
          Hired Candidates
        </NavLink>
      </div>

      {/* Logout Button */}
      <button className="logout-btn" onClick={handleLogout}>
        Logout
      </button>
    </nav>
  );
}
