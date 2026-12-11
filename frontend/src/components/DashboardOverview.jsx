import React, { useEffect, useState } from 'react';
import {
  BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer,
  LineChart, Line, CartesianGrid, Legend
} from 'recharts';
import { Brain, CheckCircle2, Target, TrendingUp, Zap } from 'lucide-react';
import { apiRequest } from '../api';

const TARGET_ROLES = [
  'Software Engineer',
  'Backend Engineer',
  'Full-Stack Developer',
  'Frontend Engineer',
  'Data Scientist / ML Engineer',
  'DevOps / Cloud Engineer',
  'Product Manager',
];

export default function DashboardOverview({ user, onUserUpdate }) {
  const [overview, setOverview] = useState(null);
  const [comparison, setComparison] = useState(null);
  const [savingRole, setSavingRole] = useState(false);

  const loadDashboard = () => {
    Promise.all([
      apiRequest('/dashboard/overview'),
      apiRequest('/dashboard/comparison'),
    ]).then(([ov, comp]) => {
      setOverview(ov);
      setComparison(comp);
    }).catch(() => {});
  };

  useEffect(() => {
    loadDashboard();
  }, []);

  const handleRoleChange = async (e) => {
    const newRole = e.target.value;
    setSavingRole(true);
    try {
      const updated = await apiRequest('/auth/target-role', {
        method: 'PATCH',
        body: JSON.stringify({ targetRole: newRole }),
      });
      if (onUserUpdate) onUserUpdate(updated);
      loadDashboard();
    } finally {
      setSavingRole(false);
    }
  };

  if (!overview || !comparison) {
    return <div className="text-slate-500 text-sm">Loading analytics...</div>;
  }

  const cards = [
    { label: 'Roadmap Progress', value: `${overview.roadmapCompletionPercent}%`, sub: `${overview.roadmapCompleted}/${overview.roadmapTotal} tasks`, icon: CheckCircle2, color: 'text-emerald-600' },
    { label: 'Avg Assessment', value: `${overview.averageAssessmentScore}%`, sub: `${overview.assessmentsCount} completed`, icon: Target, color: 'text-cyan-600' },
    { label: 'Mock Interview', value: `${overview.averageInterviewScore}/100`, sub: `${overview.interviewsCount} sessions`, icon: TrendingUp, color: 'text-indigo-600' },
    { label: 'Active Memories', value: overview.activeMemoriesCount, sub: `Pace: ${overview.preferredPace}`, icon: Brain, color: 'text-amber-600' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">Welcome back, {user.fullName}</h2>
          <div className="flex flex-wrap items-center gap-2 mt-1 text-sm text-slate-500">
            <span>Target Role:</span>
            <select
              value={user.targetRole}
              disabled={savingRole}
              onChange={handleRoleChange}
              className="px-2.5 py-1 rounded-lg bg-white border border-slate-300 text-indigo-700 font-medium text-xs focus:outline-none focus:border-indigo-500"
            >
              {TARGET_ROLES.map((role) => (
                <option key={role} value={role}>{role}</option>
              ))}
            </select>
            <span className="text-slate-400">({user.targetCompanies})</span>
          </div>
        </div>
        <div className="px-3 py-1.5 rounded-full bg-indigo-50 border border-indigo-200 text-indigo-700 text-xs font-medium flex items-center gap-1.5">
          <Zap className="w-3.5 h-3.5" /> Adaptive Pace: {overview.preferredPace}
        </div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {cards.map((c) => {
          const Icon = c.icon;
          return (
            <div key={c.label} className="bg-white border border-slate-200 rounded-2xl p-5 shadow-sm">
              <div className="flex items-center justify-between mb-3">
                <span className="text-xs font-medium text-slate-500">{c.label}</span>
                <Icon className={`w-4 h-4 ${c.color}`} />
              </div>
              <div className="text-2xl font-bold text-slate-900">{c.value}</div>
              <div className="text-xs text-slate-500 mt-1">{c.sub}</div>
            </div>
          );
        })}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white border border-slate-200 rounded-2xl p-5 shadow-sm">
          <h3 className="text-sm font-semibold text-slate-900 mb-4">Skill Readiness Breakdown</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={overview.skillBreakdown}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="skill" stroke="#64748b" fontSize={12} />
                <YAxis stroke="#64748b" fontSize={12} domain={[0, 100]} />
                <Tooltip contentStyle={{ backgroundColor: '#ffffff', borderColor: '#e2e8f0', color: '#0f172a' }} />
                <Bar dataKey="score" fill="#4f46e5" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="bg-white border border-slate-200 rounded-2xl p-5 shadow-sm">
          <h3 className="text-sm font-semibold text-slate-900 mb-4">Personalization & Accuracy Growth (Session 1 → 5)</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={comparison.progression}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="session" stroke="#64748b" fontSize={12} />
                <YAxis stroke="#64748b" fontSize={12} domain={[0, 100]} />
                <Tooltip contentStyle={{ backgroundColor: '#ffffff', borderColor: '#e2e8f0', color: '#0f172a' }} />
                <Legend />
                <Line type="monotone" dataKey="personalization" name="Personalization %" stroke="#0891b2" strokeWidth={2.5} />
                <Line type="monotone" dataKey="accuracy" name="Prep Accuracy %" stroke="#4f46e5" strokeWidth={2.5} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Session 1 vs Session 5 Comparison */}
      <div className="bg-white border border-slate-200 rounded-2xl p-6 shadow-sm">
        <h3 className="text-base font-semibold text-slate-900 mb-4">Session 1 vs Session 5: Adaptive Memory Impact</h3>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {[comparison.session1, comparison.session5].map((s, idx) => (
            <div
              key={s.label}
              className={`p-4 rounded-xl border ${
                idx === 1
                  ? 'bg-indigo-50/70 border-indigo-200'
                  : 'bg-slate-50 border-slate-200'
              }`}
            >
              <div className="flex items-center justify-between mb-2">
                <span className="text-sm font-semibold text-slate-900">{s.label}</span>
                <span className={`text-xs font-bold px-2 py-0.5 rounded-full ${
                  idx === 1 ? 'bg-indigo-100 text-indigo-700' : 'bg-slate-200 text-slate-700'
                }`}>
                  {s.personalizationScore}% Personalized
                </span>
              </div>
              <p className="text-xs text-slate-600 mb-2"><strong>Prompt:</strong> "{s.samplePrompt}"</p>
              <p className="text-xs text-slate-700 mb-2"><strong>Agent Behavior:</strong> {s.sampleAdaptation}</p>
              <div className="flex flex-wrap gap-2 text-[11px] text-slate-600">
                <span className="px-2 py-0.5 rounded bg-white border border-slate-200">Memories: {s.memoriesUsed}</span>
                <span className="px-2 py-0.5 rounded bg-white border border-slate-200">Pace: {s.pace}</span>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
