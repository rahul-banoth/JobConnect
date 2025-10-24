import React, { useContext } from "react";
import Navbar from "./Navbar";
import EmployeeNavbar from "./EmployeeNavbar";
import JobSeekerNavbar from "./JobSeekerNavbar";
import { AuthContext } from "../context/AuthContext";

export default function RoleBasedNavbar() {
  const { user } = useContext(AuthContext);

  if (!user) return <Navbar />; // Default for not logged-in users
  if (user.role === "JOBSEEKER") return <JobSeekerNavbar />;
  if (user.role === "EMPLOYER") return <EmployeeNavbar />;

  return <Navbar />;
}
