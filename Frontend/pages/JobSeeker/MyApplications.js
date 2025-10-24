import React, { useState, useEffect, useContext } from "react";
import { AuthContext } from "../../context/AuthContext";

export default function MyApplications() {
  const { user } = useContext(AuthContext);
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [currentPage, setCurrentPage] = useState(1);
  const applicationsPerPage = 8;

  const token = localStorage.getItem("token");

  const fetchApplications = async () => {
    if (!user || !token) return;
    setLoading(true);
    try {
      const response = await fetch(
        "http://localhost:8090/jobseeker/my-applications",
        {
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
          },
        }
      );

      if (!response.ok) throw new Error("Failed to fetch applications");

      const data = await response.json();
      setApplications(data.reverse()); // latest first
    } catch (error) {
      console.error("Error fetching applications:", error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchApplications();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user]);

  // ---------------- Pagination calculation ----------------
  const indexOfLastApp = currentPage * applicationsPerPage;
  const indexOfFirstApp = indexOfLastApp - applicationsPerPage;
  const currentApplications = applications.slice(
    indexOfFirstApp,
    indexOfLastApp
  );
  const totalPages = Math.ceil(applications.length / applicationsPerPage) || 1;

  if (loading) return <p style={{ textAlign: "center" }}>Loading...</p>;

  if (applications.length === 0)
    return <p style={{ textAlign: "center" }}>No applications found.</p>;

  return (
    <div style={{ maxWidth: 900, margin: "40px auto" }}>
      <h2 style={{ textAlign: "center", marginBottom: 20 }}>My Applications</h2>

      {/* Applications List */}
      {currentApplications.map((app, idx) => (
        <div
          key={idx}
          style={{
            border: "1px solid #e5e7eb",
            borderRadius: 8,
            padding: 16,
            marginBottom: 16,
            background: "#fff",
          }}
        >
          <p>
            <b>Role:</b> {app.role}
          </p>
          <p>
            <b>Company:</b> {app.companyName}
          </p>
          <p>
            <b>Location:</b> {app.location}
          </p>
          <p>
            <b>Status:</b>{" "}
            <span style={{ textTransform: "capitalize" }}>{app.status}</span>
          </p>
          <p>
            <b>Remarks:</b> {app.remarks || "N/A"}
          </p>
        </div>
      ))}

      {/* Pagination: always show */}
      <div
        style={{
          textAlign: "center",
          marginTop: 20,
          display: "flex",
          justifyContent: "center",
          gap: 10,
        }}
      >
        <button
          onClick={() =>
            setCurrentPage((prev) => (prev > 1 ? prev - 1 : prev))
          }
          style={{ padding: "6px 12px" }}
        >
          Prev
        </button>

        <span style={{ padding: "6px 12px" }}>
          Page {currentPage} of {totalPages}
        </span>

        <button
          onClick={() =>
            setCurrentPage((prev) =>
              prev < totalPages ? prev + 1 : prev
            )
          }
          style={{ padding: "6px 12px" }}
        >
          Next
        </button>
      </div>
    </div>
  );
}
