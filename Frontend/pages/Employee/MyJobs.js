import React, { useEffect, useState, useContext } from "react";
import { AuthContext } from "../../context/AuthContext";
import { useNavigate } from "react-router-dom";
import "./MyJobs.css";

export default function MyJobs() {
  const { token } = useContext(AuthContext);
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const navigate = useNavigate();

  useEffect(() => {
    const fetchJobs = async () => {
      try {
        const response = await fetch("http://localhost:8090/employee/my-jobs", {
          headers: { Authorization: `Bearer ${token}` },
        });
        if (!response.ok) throw new Error("Failed to fetch jobs");
        const data = await response.json();
        setJobs(data);
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };

    fetchJobs();
  }, [token]);

  const handleViewApplications = (jobId) => {
    navigate(`/employee/applications/${jobId}`);
  };

  return (
    <div className="myjobs-container">
      <h2 className="myjobs-title">My Posted Jobs</h2>

      {loading && <p className="loading-text">Loading jobs...</p>}
      {error && <p className="error-text">{error}</p>}
      {!loading && jobs.length === 0 && <p className="no-jobs">No jobs posted yet.</p>}

      <div className="jobs-list">
        {jobs.map((job) => (
          <div key={job.id} className="job-card">
            <div className="job-header">
              <h3>{job.title}</h3>
              <span className={`status-badge ${job.status.toLowerCase()}`}>
                {job.status}
              </span>
            </div>
            <p><strong>Job ID:</strong> {job.id}</p>
            <p><strong>Company:</strong> {job.companyName}</p>
            <p><strong>Location:</strong> {job.location}</p>
            <p><strong>Salary:</strong> {job.salary}</p>
            <p><strong>Skills:</strong> {job.skills}</p>
            <p><strong>Vacancies:</strong> {job.vacancies}</p>
            <p><strong>Hired:</strong> {job.hiredCount}</p>

            
          </div>
        ))}
      </div>
    </div>
  );
}
