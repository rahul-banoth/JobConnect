import React, { useState, useContext } from "react";
import { AuthContext } from "../../context/AuthContext";
import "./HiredCandidates.css";

export default function HiredCandidates() {
  const { token } = useContext(AuthContext);
  const [jobId, setJobId] = useState("");
  const [candidates, setCandidates] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const fetchHiredCandidates = async () => {
    if (!jobId) return;
    setLoading(true);
    setError("");
    setCandidates([]);

    try {
      const response = await fetch(`http://localhost:8090/employee/hired-candidates/${jobId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (!response.ok) throw new Error("Failed to fetch hired candidates");

      const data = await response.json();
      setCandidates(data.details || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="hired-container">
      <h2>Hired Candidates</h2>

      <div className="hired-inputs">
        <input
          type="number"
          placeholder="Enter Job ID"
          value={jobId}
          onChange={(e) => setJobId(e.target.value)}
        />
        <button onClick={fetchHiredCandidates}>Get Hired Candidates</button>
      </div>

      {loading && <p className="message">Loading hired candidates...</p>}
      {error && <p className="error-message">{error}</p>}
      {!loading && candidates.length === 0 && !error && (
        <p className="message">No hired candidates found for this job.</p>
      )}

{candidates.map((cand, index) => (
  <div key={index} className="candidate-card">
    <p><strong>Job Title:</strong> {cand.jobTitle}</p>
    <p><strong>Company:</strong> {cand.companyName}</p>
    <p><strong>Candidate Name:</strong> {cand.jobseekerName}</p>
    <p><strong>Email:</strong> {cand.email}</p>
    <p><strong>Salary:</strong> {cand.salary}</p>
    <p><strong>Applied At:</strong> {new Date(cand.appliedAt).toLocaleString()}</p>
    <p><strong>Remarks:</strong> {cand.remarks || "N/A"}</p>
    <p>
      <strong>Resume:</strong>{" "}
      <a href={cand.resumeLink} target="_blank" rel="noreferrer">
        View Resume
      </a>{" "}
      ({cand.resumeLink})
    </p>
  </div>
))}

    
    </div>
  );
}
