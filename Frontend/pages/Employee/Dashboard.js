import React, { useContext } from "react";
import { AuthContext } from "../../context/AuthContext";
import "./Dashboard.css";

export default function Dashboard() {
  const { user } = useContext(AuthContext);

  return (
    <div className="employer-dashboard">
      <div className="welcome-section">
        <h1>Welcome {user?.name} 👋</h1>
        <h2>to <span className="highlight">JobConnect Employer Portal</span></h2>
        <p className="intro-text">
          Empower your hiring journey — post job openings, track candidates, and build your dream team efficiently!
        </p>
      </div>

      <div className="motivation-section">
        <p>
          💡 <strong>“Great companies are built by great teams.”</strong>  
          <br />
          Find the right talent, nurture growth, and shape the future of innovation with JobConnect.
        </p>
      </div>

      <footer className="contact-section">
        <h3>Contact Us</h3>
        <p>Email: <a href="mailto:support@jobconnect.com">support@jobconnect.com</a></p>
        <p>Phone: +91 98765 43210</p>
        <p>Address: JobConnect HQ, Hyderabad, India</p>
      </footer>
    </div>
  );
}
