import React, { useContext } from "react";
import { AuthContext } from "../../context/AuthContext";

export default function Dashboard() {
  const { user } = useContext(AuthContext);

  return (
    <div
      style={{
        maxWidth: 900,
        margin: "60px auto",
        textAlign: "center",
        padding: "40px 20px",
        background: "linear-gradient(180deg, #f0f9ff 0%, #ffffff 100%)",
        borderRadius: "16px",
        boxShadow: "0 4px 12px rgba(0, 0, 0, 0.1)",
      }}
    >
      {/* Welcome Title */}
      <h1
        style={{
          fontSize: "2.5rem",
          fontWeight: "700",
          color: "#1e3a8a",
          marginBottom: "10px",
        }}
      >
        Welcome {user?.name || "JobSeeker"} to JobConnect
      </h1>

      {/* Subtitle */}
      <p
        style={{
          fontSize: "1.25rem",
          color: "#374151",
          marginBottom: "30px",
          fontWeight: "500",
        }}
      >
        Find your dream job and boost your career!
      </p>

      {/* Motivational Message */}
      <div
        style={{
          marginTop: 24,
          background: "#ffffff",
          borderRadius: "12px",
          padding: "30px 20px",
          border: "1px solid #e5e7eb",
          boxShadow: "0 2px 6px rgba(0, 0, 0, 0.05)",
        }}
      >
        <p
          style={{
            color: "#4b5563",
            lineHeight: 1.8,
            fontSize: "1.05rem",
          }}
        >
          🌟 JobConnect connects passionate job seekers like you with top
          companies worldwide. Keep your skills sharp, stay confident, and
          remember — every great career starts with a single opportunity.
          <br />
          <br />
          🚀 Explore hundreds of new openings daily and take one step closer to
          your dream job today. Whether you’re a fresher or an experienced
          professional, the perfect opportunity is just a click away!
        </p>
      </div>

      {/* Footer Section */}
      <footer
        style={{
          marginTop: 50,
          borderTop: "2px solid #dbeafe",
          paddingTop: 25,
          background: "#f8fafc",
          borderRadius: "0 0 16px 16px",
        }}
      >
        <h3
          style={{
            fontSize: "1.3rem",
            fontWeight: 600,
            color: "#1e3a8a",
            marginBottom: "8px",
          }}
        >
          Contact Us
        </h3>
        <p style={{ color: "#374151", margin: 0 }}>📧 support@jobconnect.com</p>
        <p style={{ color: "#374151", margin: "4px 0" }}>📞 +91 98765 43210</p>
        <p style={{ color: "#6b7280", marginTop: "8px" }}>
          We’re here to help you 24/7 with your career journey.
        </p>
      </footer>
    </div>
  );
}
