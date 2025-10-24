import React, { useEffect, useState, useContext } from "react";
import { AuthContext } from "../../context/AuthContext";
import "./PendingEmployers.css";

export default function PendingEmployers() {
  const { user } = useContext(AuthContext);
  const [pendingEmployers, setPendingEmployers] = useState([]);
  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 25; // Show 25 per page

  // Fetch pending employers
  useEffect(() => {
    const fetchPendingEmployers = async () => {
      try {
        const token = user?.token || localStorage.getItem("token");
        if (!token) {
          console.error("No token found.");
          return;
        }

        const response = await fetch("http://localhost:8090/admin/pending-employers", {
          headers: { Authorization: `Bearer ${token}` },
        });

        if (!response.ok) {
          console.error("Failed to fetch pending employers:", response.statusText);
          return;
        }

        const data = await response.json();

        // Sort latest pending first
        const sortedData = (data || []).sort(
          (a, b) => new Date(b.createdAt) - new Date(a.createdAt)
        );

        setPendingEmployers(sortedData);
      } catch (err) {
        console.error(err);
      }
    };

    fetchPendingEmployers();
  }, [user]);

  // Approve employer
  const handleApprove = async (id) => {
    try {
      const token = user?.token || localStorage.getItem("token");
      const response = await fetch(`http://localhost:8090/admin/approve/${id}`, {
        method: "POST",
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.ok) {
        alert("Employer approved successfully!");
        setPendingEmployers((prev) => prev.filter((emp) => emp.id !== id));
      } else {
        console.error("Failed to approve employer");
      }
    } catch (err) {
      console.error(err);
    }
  };

  // Reject employer (without reason)
  const handleReject = async (id) => {
    if (!window.confirm("Are you sure you want to reject this employer?")) return;

    try {
      const token = user?.token || localStorage.getItem("token");
      const response = await fetch(`http://localhost:8090/admin/reject/${id}`, {
        method: "POST",
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.ok) {
        alert("Employer rejected successfully!");
        setPendingEmployers((prev) => prev.filter((emp) => emp.id !== id));
      } else {
        console.error("Failed to reject employer");
      }
    } catch (err) {
      console.error(err);
    }
  };

  if (!pendingEmployers.length) {
    return <p>No pending employers found.</p>;
  }

  // Pagination logic
  const totalPages = Math.ceil(pendingEmployers.length / itemsPerPage);
  const startIndex = (currentPage - 1) * itemsPerPage;
  const currentEmployers = pendingEmployers.slice(startIndex, startIndex + itemsPerPage);

  const handlePrev = () => {
    setCurrentPage((prev) => (prev === 1 ? totalPages : prev - 1));
  };

  const handleNext = () => {
    setCurrentPage((prev) => (prev === totalPages ? 1 : prev + 1));
  };

  return (
    <div className="pending-employers-page">
      <h2>Pending Employers</h2>

      <table className="pending-table">
        <thead>
          <tr>
            <th>Emp ID</th>
            <th>Name</th>
            <th>Email</th>
            <th>Company</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {currentEmployers.map((emp) => (
            <tr key={emp.id}>
              <td>{emp.id}</td>
              <td>{emp.name}</td>
              <td>{emp.email}</td>
              <td>{emp.companyName}</td>
              <td>{emp.status}</td>
              <td>
                <button className="approve-btn" onClick={() => handleApprove(emp.id)}>
                  Approve
                </button>
                <button className="reject-btn" onClick={() => handleReject(emp.id)}>
                  Reject
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {/* ✅ Pagination Controls */}
      <div className="pagination">
        <button onClick={handlePrev}>Prev</button>
        <span> Page {currentPage} of {totalPages} </span>
        <button onClick={handleNext}>Next</button>
      </div>
    </div>
  );
}
