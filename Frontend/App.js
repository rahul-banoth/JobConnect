import React, { useContext } from "react";
import { Routes, Route, Navigate, useLocation } from "react-router-dom";

import Home from "./pages/Home/Home";
import Login from "./pages/Auth/Login";
import Register from "./pages/Auth/Register";

import JobSeekerNavbar from "./components/JobSeekerNavbar";
import EmployeeNavbar from "./components/EmployeeNavbar";
import AdminNavbar from "./components/AdminNavbar"; // Add Admin Navbar

import { AuthContext } from "./context/AuthContext";

// JobSeeker pages
import JobSeekerDashboard from "./pages/JobSeeker/Dashboard";
import JobSeekerJobs from "./pages/JobSeeker/Jobs";
import JobSeekerApplications from "./pages/JobSeeker/MyApplications";
import JobSeekerProfile from "./pages/JobSeeker/Profile";

// Employee pages
import EmployeeDashboard from "./pages/Employee/Dashboard";
import PostJob from "./pages/Employee/PostJob";
import MyJobs from "./pages/Employee/MyJobs";
import EmployeeApplications from "./pages/Employee/Applications";
import HiredCandidates from "./pages/Employee/HiredCandidates";

// Admin pages
import AdminDashboard from "./pages/Admin/Dashboard";
import PendingEmployers from "./pages/Admin/PendingEmployers";
import ApprovedEmployers from "./pages/Admin/ApprovedEmployers";
import AdminHiredCandidates from "./pages/Admin/HiredCandidates";

export default function App() {
  const { user } = useContext(AuthContext);
  const location = useLocation();

  const hideNavbarRoutes = ["/", "/login", "/register"];

  return (
    <div className="app-root">
      {!hideNavbarRoutes.includes(location.pathname) && user && (
        <>
          {user.role === "JOBSEEKER" && <JobSeekerNavbar />}
          {user.role === "EMPLOYER" && <EmployeeNavbar />}
          {user.role === "ADMIN" && <AdminNavbar />} {/* Admin navbar */}
        </>
      )}

      <main style={{ padding: "20px", minHeight: "calc(100vh - 140px)" }}>
        <Routes>
          {/* Public routes */}
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          {/* JobSeeker routes */}
          <Route path="/jobseeker/dashboard" element={<JobSeekerDashboard />} />
          <Route path="/jobseeker/jobs" element={<JobSeekerJobs />} />
          <Route path="/jobseeker/applications" element={<JobSeekerApplications />} />
          <Route path="/jobseeker/profile" element={<JobSeekerProfile />} />

          {/* Employee routes */}
          <Route path="/employee/dashboard" element={<EmployeeDashboard />} />
          <Route path="/employee/post-job" element={<PostJob />} />
          <Route path="/employee/my-jobs" element={<MyJobs />} />
          <Route path="/employee/applications" element={<EmployeeApplications />} />
          <Route path="/employee/hired-candidates" element={<HiredCandidates />} />

          {/* Admin routes */}
          <Route path="/admin/dashboard" element={<AdminDashboard />} />
          <Route path="/admin/pending-employers" element={<PendingEmployers />} />
          <Route path="/admin/approved-employers" element={<ApprovedEmployers />} />
          <Route path="/admin/hired-candidates" element={<AdminHiredCandidates />} />

          {/* Fallback */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  );
}
