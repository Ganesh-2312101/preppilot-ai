import React, { useEffect, useState } from 'react';
import {
  LayoutDashboard, MessageSquareCode, Map, ClipboardCheck,
  Mic, Shield, LogOut, Sparkles, PanelLeftClose, PanelLeftOpen
} from 'lucide-react';
import { apiRequest, getToken, setToken } from './api';
import AuthPage from './components/AuthPage';
import DashboardOverview from './components/DashboardOverview';
import SidekickChat from './components/SidekickChat';
import RoadmapView from './components/RoadmapView';
import AssessmentsView from './components/AssessmentsView';
import MockInterviewView from './components/MockInterviewView';
import MemorySecurityView from './components/MemorySecurityView';

const NAV_ITEMS = [
  { id: 'overview', label: 'Dashboard', icon: LayoutDashboard },
  { id: 'sidekick', label: 'AI Sidekick', icon: MessageSquareCode },
  { id: 'roadmap', label: 'Roadmap', icon: Map },
  { id: 'assessments', label: 'Assessments', icon: ClipboardCheck },
  { id: 'interviews', label: 'Mock Interviews', icon: Mic },
  { id: 'memory', label: 'Memory & Logs', icon: Shield },
];

export default function App() {
  const [user, setUser] = useState(null);
  const [activeTab, setActiveTab] = useState('overview');
  const [checkingAuth, setCheckingAuth] = useState(true);
  const [sidebarOpen, setSidebarOpen] = useState(true);

  useEffect(() => {
    if (!getToken()) {
      setCheckingAuth(false);
      return;
    }
    apiRequest('/auth/me')
      .then(setUser)
      .catch(() => setToken(null))
      .finally(() => setCheckingAuth(false));
  }, []);

  if (checkingAuth) {
    return (
      <div className="min-h-screen bg-[#050814] flex items-center justify-center text-slate-400 text-sm">
        Initializing PrepPilot AI...
      </div>
    );
  }

  if (!user) {
    return <AuthPage onAuthSuccess={setUser} />;
  }

  const handleLogout = () => {
    setToken(null);
    setUser(null);
  };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 flex flex-col md:flex-row">
      {/* Sidebar */}
      {sidebarOpen ? (
        <aside className="w-full md:w-64 bg-white border-b md:border-b-0 md:border-r border-slate-200 p-4 flex flex-col justify-between shrink-0 transition-all">
          <div>
            <div className="flex items-center justify-between px-2 py-3 mb-6">
              <div className="flex items-center gap-3">
                <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-indigo-600 to-cyan-500 flex items-center justify-center shadow-md shadow-indigo-500/20">
                  <Sparkles className="w-5 h-5 text-white" />
                </div>
                <div>
                  <div className="text-base font-bold text-slate-900 leading-tight">PrepPilot AI</div>
                  <div className="text-[11px] text-indigo-600 font-medium">Track 2: Sidekick</div>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setSidebarOpen(false)}
                className="p-1.5 rounded-lg text-slate-400 hover:text-slate-700 hover:bg-slate-100 transition"
                title="Close sidebar"
              >
                <PanelLeftClose className="w-4 h-4" />
              </button>
            </div>

          <nav className="flex md:flex-col gap-1 overflow-x-auto pb-2 md:pb-0">
            {NAV_ITEMS.map((item) => {
              const Icon = item.icon;
              const active = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  onClick={() => setActiveTab(item.id)}
                  className={`flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-sm font-medium transition whitespace-nowrap ${
                    active
                      ? 'bg-indigo-600 text-white shadow-md shadow-indigo-600/20'
                      : 'text-slate-600 hover:text-slate-900 hover:bg-slate-100'
                  }`}
                >
                  <Icon className="w-4 h-4 shrink-0" />
                  {item.label}
                </button>
              );
            })}
          </nav>
        </div>

        <div className="hidden md:block pt-4 border-t border-slate-200">
          <div className="px-2 mb-3">
            <div className="text-xs font-semibold text-slate-900 truncate">{user.fullName}</div>
            <div className="text-[11px] text-slate-500 truncate">{user.email}</div>
          </div>
          <button
            onClick={handleLogout}
            className="w-full flex items-center gap-2 px-3 py-2 rounded-xl text-xs font-medium text-slate-600 hover:text-rose-600 hover:bg-rose-50 transition"
          >
            <LogOut className="w-4 h-4" /> Sign Out
          </button>
        </div>
        </aside>
      ) : (
        <div className="p-3 bg-white border-b md:border-b-0 md:border-r border-slate-200 flex items-start">
          <button
            type="button"
            onClick={() => setSidebarOpen(true)}
            className="p-2 rounded-xl text-slate-600 hover:text-indigo-600 hover:bg-indigo-50 transition"
            title="Open sidebar"
          >
            <PanelLeftOpen className="w-5 h-5" />
          </button>
        </div>
      )}

      {/* Main Content */}
      <main className="flex-1 p-4 md:p-8 overflow-y-auto">
        <div className="max-w-6xl mx-auto">
          {activeTab === 'overview' && <DashboardOverview user={user} onUserUpdate={setUser} />}
          {activeTab === 'sidekick' && <SidekickChat />}
          {activeTab === 'roadmap' && <RoadmapView />}
          {activeTab === 'assessments' && <AssessmentsView />}
          {activeTab === 'interviews' && <MockInterviewView />}
          {activeTab === 'memory' && <MemorySecurityView />}
        </div>
      </main>
    </div>
  );
}
