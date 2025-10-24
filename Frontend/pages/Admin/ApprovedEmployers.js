import React, { useEffect, useState, useContext } from "react";
import { AuthContext } from "../../context/AuthContext";
import "./ApprovedEmployers.css";

export default function ApprovedEmployers() {
  const [employers, setEmployers] = useState([]);
  const { user } = useContext(AuthContext);

  // Pagination state
  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 8;

  useEffect(() => {
    const fetchApprovedEmployers = async () => {
      try {
        const token = user?.token || localStorage.getItem("token");
        if (!token) {
          console.error("No token found. Admin might not be logged in.");
          setEmployers([]);
          return;
        }

        const response = await fetch(
          "http://localhost:8090/admin/approved-employers",
          {
            headers: {
              Authorization: `Bearer ${token}`,
              "Content-Type": "application/json",
            },
          }
        );

        if (!response.ok) {
          console.error("Failed to fetch:", response.statusText);
          setEmployers([]);
          return;
        }

        const data = await response.json();
        // Latest approved first
        setEmployers(
          (data.approvedEmployers || []).sort(
            (a, b) => new Date(b.createdAt) - new Date(a.createdAt)
          )
        );
      } catch (err) {
        console.error(err);
        setEmployers([]);
      }
    };

    fetchApprovedEmployers();
  }, [user]);

  if (!employers.length) return <p>No approved employers found.</p>;

  const totalPages = Math.ceil(employers.length / itemsPerPage);
  const startIndex = (currentPage - 1) * itemsPerPage;
  const currentEmployers = employers.slice(
    startIndex,
    startIndex + itemsPerPage
  );

  const handlePrev = () => {
    setCurrentPage(prev => (prev === 1 ? totalPages : prev - 1));
  };

  const handleNext = () => {
    setCurrentPage(prev => (prev === totalPages ? 1 : prev + 1));
  };

  return (
    <div className="approved-employers-page">
      <h2>Approved Employers</h2>
      <div className="employer-cards">
        {currentEmployers.map(emp => (
          <div key={emp.id} className="employer-card">
            <h3>{emp.name}</h3>
            <p><strong>Company Name:</strong> {emp.companyName}</p>
            <p><strong>Email:</strong> {emp.email}</p>
            <p><strong>Status:</strong> {emp.status}</p>
            <p><strong>Created At:</strong> {new Date(emp.createdAt).toLocaleDateString()}</p>
          </div>
        ))}
      </div>

      {/* Pagination Controls */}
      <div className="pagination">
        <button onClick={handlePrev}>Prev</button>
        <span>Page {currentPage} of {totalPages}</span>
        <button onClick={handleNext}>Next</button>
      </div>
    </div>
  );
}
