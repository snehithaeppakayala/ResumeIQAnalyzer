import { useState } from "react";
import { useAuth } from "../context/AuthContext";
import PerformanceChart from "../components/PerformanceChart";

const Dashboard = () => {
    const { user, logout } = useAuth();

    // ✅ Mock Stats State (Backend-ready structure)
    const [stats] = useState({
        latestScore: 88,
        resumesUploaded: 6,
        improvement: 18,
    });

    // ✅ Mock Resume History State
    const [resumeHistory] = useState([
        { id: 1, name: "Resume_Jan.pdf", score: 65, date: "2025-01-12" },
        { id: 2, name: "Resume_Feb.pdf", score: 72, date: "2025-02-18" },
        { id: 3, name: "Resume_Mar.pdf", score: 88, date: "2025-03-10" },
    ]);

    return (
        <div className="min-h-screen bg-gray-100">
            {/* Top Bar */}
            <div className="bg-white shadow-sm p-4 flex justify-between items-center">
                <h1 className="text-2xl font-bold text-gray-800">
                    ResumeIQ Dashboard
                </h1>
                <div>
          <span className="mr-4 text-gray-600">
            {user?.username}
          </span>
                    <button
                        onClick={logout}
                        className="bg-red-500 text-white px-4 py-1 rounded hover:bg-red-600"
                    >
                        Logout
                    </button>
                </div>
            </div>

            <div className="p-8 space-y-8">
                {/* Welcome Section */}
                <div>
                    <h2 className="text-3xl font-semibold">
                        Welcome back, {user?.username} 👋
                    </h2>
                    <p className="text-gray-600">
                        Track your resume performance and improve your ATS score.
                    </p>
                </div>

                {/* Stats Cards */}
                <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                    <div className="bg-white p-6 rounded-xl shadow-md">
                        <h3 className="text-gray-500">Latest Score</h3>
                        <p className="text-3xl font-bold text-blue-600">
                            {stats.latestScore}%
                        </p>
                    </div>

                    <div className="bg-white p-6 rounded-xl shadow-md">
                        <h3 className="text-gray-500">Resumes Uploaded</h3>
                        <p className="text-3xl font-bold text-green-600">
                            {stats.resumesUploaded}
                        </p>
                    </div>

                    <div className="bg-white p-6 rounded-xl shadow-md">
                        <h3 className="text-gray-500">Improvement</h3>
                        <p className="text-3xl font-bold text-purple-600">
                            +{stats.improvement}%
                        </p>
                    </div>
                </div>

                {/* Performance Chart */}
                <PerformanceChart />

                {/* Resume Upload Section */}
                <div className="bg-white p-6 rounded-xl shadow-md">
                    <h2 className="text-xl font-semibold mb-4">
                        Upload New Resume
                    </h2>

                    <input
                        type="file"
                        className="mb-4 block"
                    />

                    <button className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">
                        Analyze Resume
                    </button>
                </div>

                {/* Resume History Table */}
                <div className="bg-white p-6 rounded-xl shadow-md">
                    <h2 className="text-xl font-semibold mb-4">
                        Resume History
                    </h2>

                    <table className="w-full text-left">
                        <thead>
                        <tr className="border-b">
                            <th className="py-2">File Name</th>
                            <th className="py-2">Score</th>
                            <th className="py-2">Date</th>
                        </tr>
                        </thead>
                        <tbody>
                        {resumeHistory.map((resume) => (
                            <tr
                                key={resume.id}
                                className="border-b hover:bg-gray-50"
                            >
                                <td className="py-2">{resume.name}</td>
                                <td className="py-2 font-semibold text-blue-600">
                                    {resume.score}%
                                </td>
                                <td className="py-2 text-gray-600">
                                    {resume.date}
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    );
};

export default Dashboard;