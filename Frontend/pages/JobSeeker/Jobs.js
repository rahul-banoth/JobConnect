import React, { useState, useEffect, useContext } from "react";
import { AuthContext } from "../../context/AuthContext";

export default function Jobs() {
  const { user } = useContext(AuthContext);
  const [jobs, setJobs] = useState([]);
  const [appliedJobs, setAppliedJobs] = useState([]);
  const [filters, setFilters] = useState({
    title: "",
    location: "",
    companyName: "",
    skills: "",
  });
  const [currentPage, setCurrentPage] = useState(1);
  const [selectedJob, setSelectedJob] = useState(null);
  const jobsPerPage = 8;
  const token = localStorage.getItem("token");

  // Fetch open jobs
  const fetchJobs = async () => {
    try {
      const res = await fetch("http://localhost:8090/jobseeker/jobs", {
        headers: { Authorization: `Bearer ${token}` },
      });
      const data = await res.json();
      const openJobs = data.filter(job => job.status.toLowerCase() === "open");
      setJobs(openJobs);
      setCurrentPage(1);
    } catch (err) {
      console.error(err);
    }
  };

  // Fetch applied jobs
  const fetchAppliedJobs = async () => {
    try {
      const res = await fetch("http://localhost:8090/jobseeker/my-applications", {
        headers: { Authorization: `Bearer ${token}` },
      });
      const data = await res.json();
      setAppliedJobs(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => {
    fetchJobs();
    fetchAppliedJobs();
  }, [user?.id]);

  // Search handler
  const handleSearch = (e) => {
    e.preventDefault();
    fetchJobs().then(() => {
      setJobs(prevJobs =>
        prevJobs.filter(job => {
          const matchTitle = filters.title ? job.title.toLowerCase().includes(filters.title.toLowerCase()) : true;
          const matchCompany = filters.companyName ? job.companyName.toLowerCase().includes(filters.companyName.toLowerCase()) : true;
          const matchLocation = filters.location ? job.location.toLowerCase().includes(filters.location.toLowerCase()) : true;
          const matchSkills = filters.skills ? job.skills.toLowerCase().includes(filters.skills.toLowerCase()) : true;
          return matchTitle && matchCompany && matchLocation && matchSkills;
        })
      );
      setCurrentPage(1);
    });
  };

  // Check if already applied
  const isAlreadyApplied = (job) => {
    return appliedJobs.some(applied => {
      if (applied.jobId && applied.jobId === job.id) return true;
      if (
        applied.role &&
        applied.role.toLowerCase() === job.title.toLowerCase() &&
        applied.companyName.toLowerCase() === job.companyName.toLowerCase()
      ) return true;
      return false;
    });
  };

  const handleApplyClick = (job) => {
    if (isAlreadyApplied(job)) return;
    setSelectedJob(job);
  };

  const handleSubmitApplication = async (e) => {
    e.preventDefault();
    const form = e.target;
    const payload = {
      firstName: form.name.value,
      email: form.email.value,
      phoneNumber: form.phone.value,
      experience: form.experience.value,
      skills: form.skills.value,
      resumePath: form.resume.value,
    };
    try {
      const res = await fetch(`http://localhost:8090/jobseeker/apply/${selectedJob.id}`, {
        method: "POST",
        headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
        body: JSON.stringify(payload),
      });
      if (res.ok) {
        alert("Application submitted!");
        // Immediately mark as applied
        setAppliedJobs(prev => [...prev, { jobId: selectedJob.id, status: "APPLIED" }]);
        setSelectedJob(null);
      } else {
        alert("Failed to submit application!");
      }
    } catch (err) {
      console.error(err);
    }
  };

  const totalPages = Math.ceil(jobs.length / jobsPerPage);
  const currentJobs = jobs.slice((currentPage - 1) * jobsPerPage, currentPage * jobsPerPage);

  return (
    <div style={{ maxWidth: 900, margin: "40px auto" }}>
      <h2 style={{ textAlign: "center", marginBottom: 20 }}>Available Jobs</h2>

      {/* Search form */}
      <form onSubmit={handleSearch} style={{ display:"flex", flexWrap:"wrap", gap:10, justifyContent:"center", marginBottom:20 }}>
        <input type="text" placeholder="Job Title / Role" value={filters.title} onChange={e => setFilters({...filters, title: e.target.value})} style={{ padding:8, borderRadius:6, border:"1px solid #ccc" }} />
        <input type="text" placeholder="Company Name" value={filters.companyName} onChange={e => setFilters({...filters, companyName: e.target.value})} style={{ padding:8, borderRadius:6, border:"1px solid #ccc" }} />
        <input type="text" placeholder="Location" value={filters.location} onChange={e => setFilters({...filters, location: e.target.value})} style={{ padding:8, borderRadius:6, border:"1px solid #ccc" }} />
        <input type="text" placeholder="Skills" value={filters.skills} onChange={e => setFilters({...filters, skills: e.target.value})} style={{ padding:8, borderRadius:6, border:"1px solid #ccc" }} />
        <button type="submit" style={{ background:"#2563eb", color:"white", padding:"8px 16px", border:"none", borderRadius:6, cursor:"pointer" }}>Search</button>
      </form>

      {/* Jobs list */}
      <div>
        {currentJobs.map(job => {
          const alreadyApplied = isAlreadyApplied(job);
          return (
            <div key={job.id} style={{ border:"1px solid #e5e7eb", borderRadius:8, padding:16, marginBottom:16, background:"#fff" }}>
              <h3>{job.title}</h3>
              <p><b>Company:</b> {job.companyName}</p>
              <p><b>Location:</b> {job.location}</p>
              <p><b>Skills:</b> {job.skills}</p>
              <p><b>Salary:</b> {job.salary}</p>
              <p style={{ color:"#6b7280" }}>{job.description}</p>
              <button
                onClick={() => handleApplyClick(job)}
                disabled={alreadyApplied}
                style={{ marginTop:10, background: alreadyApplied ? "#9ca3af" : "#22c55e", color:"white", border:"none", padding:"8px 16px", borderRadius:6, cursor: alreadyApplied ? "not-allowed" : "pointer" }}
              >
                {alreadyApplied ? "Already Applied" : "Apply"}
              </button>
            </div>
          );
        })}
      </div>


<div style={{ textAlign: "center", marginTop: 20, display: "flex", justifyContent: "center", gap: 15 }}>
  <button
    onClick={() => setCurrentPage(p => p - 1)}
    style={{
      padding: "6px 12px",
      borderRadius: 6,
      border: "1px solid #ccc",
      cursor: "pointer",
    }}
  >
    Prev
  </button>
  <span>Page {currentPage} of {totalPages}</span>
  <button
    onClick={() => setCurrentPage(p => p + 1)}
    style={{
      padding: "6px 12px",
      borderRadius: 6,
      border: "1px solid #ccc",
      cursor: "pointer",
    }}
  >
    Next
  </button>
</div>


      {totalPages > 1 && (
        <div style={{ textAlign:"center", marginTop:20 }}>
          <button onClick={() => setCurrentPage(p => Math.max(p - 1, 1))}>Prev</button>
          <span> Page {currentPage} of {totalPages} </span>
          <button onClick={() => setCurrentPage(p => Math.min(p + 1, totalPages))}>Next</button>
        </div>
      )}

      {/* Apply form popup */}
      {selectedJob && (
        <div style={{ position:"fixed", top:0, left:0, width:"100%", height:"100%", background:"rgba(0,0,0,0.6)", display:"flex", justifyContent:"center", alignItems:"center", zIndex:999 }}>
          <form onSubmit={handleSubmitApplication} style={{ background:"white", padding:30, borderRadius:10, width:400 }}>
            <h3>Apply for {selectedJob.title}</h3>
            <input name="name" placeholder="Full Name" required style={{ width:"100%", marginBottom:10, padding:8 }} />
            <input name="email" placeholder="Email" required style={{ width:"100%", marginBottom:10, padding:8 }} />
            <input name="phone" placeholder="Phone Number" required style={{ width:"100%", marginBottom:10, padding:8 }} />
            <input name="experience" placeholder="Experience" required style={{ width:"100%", marginBottom:10, padding:8 }} />
            <input name="skills" placeholder="Skills" required style={{ width:"100%", marginBottom:10, padding:8 }} />
            <input name="resume" placeholder="Resume Drive Link" required style={{ width:"100%", marginBottom:10, padding:8 }} />

            <button type="submit" style={{ background:"#2563eb", color:"white", padding:"8px 16px", border:"none", borderRadius:6, cursor:"pointer", marginRight:10 }}>Submit</button>
            <button type="button" onClick={() => setSelectedJob(null)} style={{ background:"#9ca3af", color:"white", padding:"8px 16px", border:"none", borderRadius:6, cursor:"pointer" }}>Cancel</button>
          </form>
        </div>
      )}
    </div>
  );
  
}
