import React, { useState, useContext } from "react";
import { AuthContext } from "../../context/AuthContext";
import "./PostJob.css";

export default function PostJob() {
  const { token } = useContext(AuthContext);
  const [formData, setFormData] = useState({
    title: "",
    description: "",
    location: "",
    salary: "",
    skills: "",
    vacancies: "",
  });
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");

    try {
      const response = await fetch("http://localhost:8090/employee/post-job", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify(formData),
      });

      if (!response.ok) throw new Error("Failed to post job");

      setSuccess("🎉 Job posted successfully!");
      setFormData({
        title: "",
        description: "",
        location: "",
        salary: "",
        skills: "",
        vacancies: "",
      });
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="postjob-form-container">
      <h2 className="form-title">Post a New Job</h2>
      <p className="form-subtitle">
        Share new opportunities and help professionals grow with JobConnect.
      </p>

      <form onSubmit={handleSubmit} className="postjob-form">
        <input
          type="text"
          name="title"
          placeholder="Job Title"
          value={formData.title}
          onChange={handleChange}
          required
        />
        <textarea
          name="description"
          placeholder="Job Description"
          rows="3"
          value={formData.description}
          onChange={handleChange}
          required
        />
        <input
          type="text"
          name="location"
          placeholder="Location"
          value={formData.location}
          onChange={handleChange}
          required
        />
        <input
          type="text"
          name="salary"
          placeholder="Salary (e.g., 8 LPA)"
          value={formData.salary}
          onChange={handleChange}
          required
        />
        <input
          type="text"
          name="skills"
          placeholder="Required Skills (comma-separated)"
          value={formData.skills}
          onChange={handleChange}
          required
        />
        <input
          type="number"
          name="vacancies"
          placeholder="Number of Vacancies"
          value={formData.vacancies}
          onChange={handleChange}
          required
        />

        <div className="form-buttons">
          <button type="submit" className="post-btn">
            Post Job
          </button>
        </div>

        {error && <p className="error-message">{error}</p>}
        {success && <p className="success-message">{success}</p>}
      </form>
    </div>
  );
}
