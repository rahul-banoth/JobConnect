import React from "react";
import "./Dashboard.css";

export default function Dashboard() {
  return (
    <div className="admin-dashboard">
      <div className="dashboard-header">
        <h1>Welcome Admin to JobConnect Portal</h1>
        <p>
          Efficiently manage Employers, track Hired Candidates, and analyze Job Seeker activities to ensure a smooth hiring process.
        </p>
      </div>

      <div className="dashboard-cards">
        <div className="dashboard-card">
          <h2>Employers</h2>
          <p>Approve new employers, monitor pending requests, and manage registered companies.</p>
        </div>

        <div className="dashboard-card">
          <h2>Hired Candidates</h2>
          <p>Keep track of all hired candidates and view detailed job placement history.</p>
        </div>

        <div className="dashboard-card">
          <h2>Job Seekers</h2>
          <p>Analyze job seeker activity, applications, and provide insights for better placements.</p>
        </div>
      </div>
    </div>
  );
}
