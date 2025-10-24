import React, { useState, useContext } from "react";
import { AuthContext } from "../../context/AuthContext";
import "./Applications.css";

export default function Applications() {
  const { token } = useContext(AuthContext);
  const [jobId, setJobId] = useState("");
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [updateData, setUpdateData] = useState({ applicationId: "", status: "", remarks: "" });
  const [currentPage, setCurrentPage] = useState(0);
  const itemsPerPage = 10;

  const fetchApplications = async () => {
    if (!jobId) return;
    setLoading(true);
    setError("");
    setApplications([]);
    try {
      const response = await fetch(`http://localhost:8090/employee/job-applications/${jobId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });

      const contentType = response.headers.get("content-type");
      let data;
      if (contentType && contentType.includes("application/json")) {
        data = await response.json();
      } else {
        const text = await response.text();
        if (text.toLowerCase().includes("no application")) {
          data = [];
        } else {
          throw new Error("Unexpected response format");
        }
      }

      if (!response.ok) throw new Error("Failed to fetch applications");
      setApplications(Array.isArray(data) ? data : []);
      setCurrentPage(0);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleUpdate = async (e) => {
    e.preventDefault();
    if (!updateData.applicationId || !updateData.status)
      return alert("Application ID and status required");

    try {
      const body = new URLSearchParams();
      // ✅ Normalize status value before sending
      body.append("status", updateData.status.trim().toUpperCase().replace(" ", "_"));
      body.append("remarks", updateData.remarks);

      const response = await fetch(
        `http://localhost:8090/employee/update-application-status/${updateData.applicationId}`,
        {
          method: "PUT",
          headers: {
            "Authorization": `Bearer ${token}`,
            "Content-Type": "application/x-www-form-urlencoded",
          },
          body: body.toString(),
        }
      );

      if (!response.ok) throw new Error("Failed to update application");

      const respText = await response.text();
      alert(respText || "Application updated successfully");

      fetchApplications();
      setUpdateData({ applicationId: "", status: "", remarks: "" });
    } catch (err) {
      alert(err.message);
    }
  };

  const startIndex = currentPage * itemsPerPage;
  const currentItems = applications.slice(startIndex, startIndex + itemsPerPage);
  const totalPages = Math.max(1, Math.ceil(applications.length / itemsPerPage));

  const handlePrev = () => {
    setCurrentPage(prev => (prev > 0 ? prev - 1 : totalPages - 1));
  };

  const handleNext = () => {
    setCurrentPage(prev => (prev < totalPages - 1 ? prev + 1 : 0));
  };

  return (
    <div className="applications-page">
      <h2>View Applications</h2>

      <div className="fetch-update-section">
        <div className="fetch-section">
          <input
            type="number"
            placeholder="Enter Job ID"
            value={jobId}
            onChange={(e) => setJobId(e.target.value)}
          />
          <button onClick={fetchApplications}>Get Applications</button>
        </div>

        <div className="update-section">
          <h3>Update Application Status</h3>
          <form onSubmit={handleUpdate}>
            <input
              type="number"
              placeholder="Application ID"
              value={updateData.applicationId}
              onChange={(e) =>
                setUpdateData({ ...updateData, applicationId: e.target.value })
              }
              required
            />
            <select
              value={updateData.status}
              onChange={(e) => setUpdateData({ ...updateData, status: e.target.value })}
              required
            >
              <option value="">Select Status</option>
              <option value="SHORTLISTED">SHORTLISTED</option>
              <option value="INTERVIEW">INTERVIEW</option>
              <option value="HIRED">HIRED</option>
              <option value="NOT_SHORTLISTED">NOT_SHORTLISTED</option>
            </select>
            <input
              type="text"
              placeholder="Remarks (optional)"
              value={updateData.remarks}
              onChange={(e) =>
                setUpdateData({ ...updateData, remarks: e.target.value })
              }
            />
            <button type="submit">Update</button>
          </form>
        </div>
      </div>

      {loading && <p className="loading-text">Loading applications...</p>}
      {error && <p className="error-text">{error}</p>}
      {!loading && applications.length === 0 && !error && (
        <p className="no-applications">No applications found for this job.</p>
      )}

      <div className="applications-list">
        {currentItems.map((app) => (
          <div key={app.id} className="application-card">
            <p><strong>Application ID:</strong> {app.id}</p>
            <p><strong>Name:</strong> {app.firstName} {app.lastName}</p>
            <p><strong>Email:</strong> {app.email}</p>
            <p><strong>Phone:</strong> {app.phoneNumber}</p>
            <p><strong>Experience:</strong> {app.experience}</p>
            <p><strong>Skills:</strong> {app.skills}</p>
            <p><strong>Applied At:</strong> {new Date(app.appliedAt).toLocaleString()}</p>
            <p><strong>Status:</strong> {app.status}</p>
            <p><strong>Remarks:</strong> {app.remarks || "N/A"}</p>
            <p>
              <strong>Resume:</strong>{" "}
              <a href={app.resumeLink} target="_blank" rel="noreferrer">View Resume</a> ({app.resumeLink})
            </p>
          </div>
        ))}
      </div>

      {applications.length > 0 && (
        <div className="pagination">
          <button onClick={handlePrev}>Prev</button>
          <span>Page {currentPage + 1} of {totalPages}</span>
          <button onClick={handleNext}>Next</button>
        </div>
      )}
    </div>
  );
}
