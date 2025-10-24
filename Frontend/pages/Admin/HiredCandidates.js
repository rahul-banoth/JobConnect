import React, { useEffect, useState, useContext } from "react";
import { AuthContext } from "../../context/AuthContext";
import "./HiredCandidates.css";

export default function HiredCandidates() {
  const { user } = useContext(AuthContext);
  const [candidates, setCandidates] = useState([]);

  // Pagination state
  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 8; // Adjust items per page if needed

  useEffect(() => {
    const fetchHired = async () => {
      try {
        const token = user?.token || localStorage.getItem("token");
        if (!token) {
          console.error("No token found. Admin might not be logged in.");
          setCandidates([]);
          return;
        }

        const response = await fetch("http://localhost:8090/admin/hired", {
          headers: { 
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json"
          }
        });

        if (!response.ok) {
          console.error("Failed to fetch hired candidates:", response.statusText);
          setCandidates([]);
          return;
        }

        const data = await response.json();
        // Sort candidates so latest hired appears first
        const sortedCandidates = (data.details || []).sort((a, b) => {
          // If backend doesn't return a createdAt, fallback to original order
          return new Date(b.createdAt || Date.now()) - new Date(a.createdAt || Date.now());
        });
        setCandidates(sortedCandidates);
      } catch (err) {
        console.error(err);
        setCandidates([]);
      }
    };

    fetchHired();
  }, [user]);

  if (!candidates.length) return <p>No hired candidates found.</p>;

  // Pagination calculations
  const totalPages = Math.ceil(candidates.length / itemsPerPage);
  const startIndex = (currentPage - 1) * itemsPerPage;
  const currentCandidates = candidates.slice(startIndex, startIndex + itemsPerPage);

  const handlePrev = () => {
    setCurrentPage(prev => (prev === 1 ? totalPages : prev - 1));
  };

  const handleNext = () => {
    setCurrentPage(prev => (prev === totalPages ? 1 : prev + 1));
  };

  return (
    <div className="hired-candidates-page">
      <h2>Hired Candidates</h2>
      <table style={{ width: "100%", borderCollapse: "collapse", marginTop: 16 }}>
        <thead>
          <tr style={{ borderBottom: "2px solid #ccc" }}>
            <th style={{ padding: 8, textAlign: "left" }}>Company</th>
            <th style={{ padding: 8, textAlign: "left" }}>JobSeeker</th>
            <th style={{ padding: 8, textAlign: "left" }}>Title</th>
            <th style={{ padding: 8, textAlign: "left" }}>Salary</th>
          </tr>
        </thead>
        <tbody>
          {currentCandidates.map((cand, idx) => (
            <tr key={idx} style={{ borderBottom: "1px solid #eee" }}>
              <td style={{ padding: 8 }}>{cand.companyName}</td>
              <td style={{ padding: 8 }}>{cand.jobseekerName}</td>
              <td style={{ padding: 8 }}>{cand.title}</td>
              <td style={{ padding: 8 }}>{cand.salary}</td>
            </tr>
          ))}
        </tbody>
      </table>

      {/* Pagination Controls */}
      <div className="pagination" style={{ marginTop: 16, textAlign: "center" }}>
        <button onClick={handlePrev} style={{ marginRight: 8 }}>Prev</button>
        <span> Page {currentPage} of {totalPages} </span>
        <button onClick={handleNext} style={{ marginLeft: 8 }}>Next</button>
      </div>
    </div>
  );
}
