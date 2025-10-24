import React from "react";
import { NavLink, useNavigate } from "react-router-dom";
import "./JobSeekerNavbar.css";

export default function JobSeekerNavbar() {
  const navigate = useNavigate();

  const handleLogout = () => {
    // Clear user session
    localStorage.removeItem("user");
    localStorage.removeItem("token");

    // Redirect to main home page
    navigate("/");
  };

  return (
    <nav className="jobseeker-navbar">
      <div className="navbar-logo">
        <NavLink to="/jobseeker/dashboard">JobConnect</NavLink>
      </div>

      <div className="navbar-links">
        <NavLink to="/jobseeker/dashboard">Home</NavLink>
        <NavLink to="/jobseeker/jobs">Jobs</NavLink>
        <NavLink to="/jobseeker/applications">My Applications</NavLink>
        <NavLink to="/jobseeker/profile"></NavLink>
      </div>

      <button className="logout-btn" onClick={handleLogout}>
        Logout
      </button>
    </nav>
  );
}
