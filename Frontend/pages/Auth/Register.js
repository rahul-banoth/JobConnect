import React, { useState } from "react";
import JobSeekerRegisterForm from "./JobSeekerRegisterForm";
import EmployeeRegisterForm from "./EmployeeRegisterForm";
import "./Register.css"; // Import CSS

export default function Register() {
  const [role, setRole] = useState(null); // "JOBSEEKER" or "EMPLOYER"

  return (
    <div className="register-page">
      <div className="register-header">
        <h1>Join JobConnect</h1>
        <h3>Create your account and start your career journey or hire top talent!</h3>
      </div>

      <div className="register-card">
        <h2>Register</h2>

        {!role && (
          <div className="role-buttons">
            <button className="role-btn" onClick={() => setRole("JOBSEEKER")}>
              I'm a JobSeeker
            </button>
            <button className="role-btn" onClick={() => setRole("EMPLOYER")}>
              I'm an Employer
            </button>
          </div>
        )}

        <div className="register-form-container">
          {role === "JOBSEEKER" && <JobSeekerRegisterForm />}
          {role === "EMPLOYER" && <EmployeeRegisterForm />}
        </div>
      </div>
    </div>
  );
}
