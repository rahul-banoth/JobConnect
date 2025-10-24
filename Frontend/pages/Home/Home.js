import React from "react";
import { Link } from "react-router-dom";
import "./Home.css";

export default function Home() {
  return (
    <div className="home-portal">
      {/* Header / Navbar */}
      <header className="home-header">
        <div className="logo">JobConnect</div>
        <nav className="nav-links">
          <button onClick={() => window.scrollTo({ top: 0, behavior: "smooth" })}>Home</button>
          <button onClick={() => document.getElementById("about")?.scrollIntoView({ behavior: "smooth" })}>About</button>
          <button onClick={() => document.getElementById("terms")?.scrollIntoView({ behavior: "smooth" })}>Terms & Conditions</button>
          <button onClick={() => document.getElementById("contact")?.scrollIntoView({ behavior: "smooth" })}>Contact</button>
        </nav>
      </header>

      {/* Hero Section */}
      <section className="hero">
        <div className="hero-content">
        <h1>JobConnect</h1>
          <h3>Find Your Dream Job</h3>
          <p>Connect. Apply. Grow. Your next big career move starts with JobConnect.</p>
         
          <div className="hero-buttons">
            <Link to="/login"><button>Login</button></Link>
            <Link to="/register"><button>Register</button></Link>
          </div>
        </div>
      </section>

      {/* Feature / Info Section */}
      <section className="features">
        <div className="feature">
          <h2>Easy Job Search</h2>
          <p>Search jobs by role, skills, company, or location in seconds.</p>
        </div>
        <div className="feature">
          <h2>Connect With Employers</h2>
          <p>Build your profile and get noticed by top recruiters.</p>
        </div>
        <div className="feature">
          <h2>Boost Your Career</h2>
          <p>Get recommendations, apply to jobs, and track your applications.</p>
        </div>
      </section>

      {/* Footer */}
      <footer className="portal-footer">
        <section id="about">
          <h3>About JobConnect</h3>
          <p>JobConnect is a modern job portal connecting job seekers and employers. Simplify your job search and hiring experience.</p>
        </section>
        <section id="terms">
  <h3>Terms & Conditions</h3>
  <p>
    Provide accurate information. Misuse of the portal may lead to account suspension. JobConnect does not guarantee employment. 
    For employer accounts, after registration, we review the information within 48 hours. If the credentials are valid and approved by the admin, access will be granted. If rejected, the employer will be notified with the reason.
  </p>
</section>

        <section id="contact">
          <h3>Contact Us</h3>
          <p>Email: <a href="mailto:support@jobconnect.com">support@jobconnect.com</a> | Phone: +91-9876543210</p>
        </section>
        <p className="copyright">© {new Date().getFullYear()} JobConnect. All rights reserved.</p>
      </footer>
    </div>
  );
}
