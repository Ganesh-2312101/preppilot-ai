import React, { useEffect, useState } from 'react';
import { Shield, Trash2, Play, Activity, Brain, Clock } from 'lucide-react';
import { apiRequest } from '../api';

export default function MemorySecurityView() {
  const [memoryData, setMemoryData] = useState({ memoryEnabled: true, memories: [] });
  const [tasks, setTasks] = useState([]);
  const [logs, setLogs] = useState([]);

  const loadAll = async () => {
    const [mem, t, l] = await Promise.all([
      apiRequest('/memory'),
      apiRequest('/scheduler/tasks'),
      apiRequest('/dashboard/logs'),
    ]);
    setMemoryData(mem);
    setTasks(t);
    setLogs(l);
  };

  useEffect(() => {
    loadAll().catch(() => {});
  }, []);

  const toggleMemory = async () => {
    const res = await apiRequest('/memory/toggle', {
      method: 'PATCH',
      body: JSON.stringify({ enabled: !memoryData.memoryEnabled }),
    });
    setMemoryData({ ...memoryData, memoryEnabled: res.memoryEnabled });
  };

  const deleteMemory = async (id) => {
    await apiRequest(`/memory/${id}`, { method: 'DELETE' });
    loadAll();
  };

  const clearMemories = async () => {
    await apiRequest('/memory/clear', { method: 'DELETE' });
    loadAll();
  };

  const runTaskNow = async (id) => {
    await apiRequest(`/scheduler/tasks/${id}/run`, { method: 'POST' });
    loadAll();
  };

  return (
    <div className="space-y-6">
      {/* Memory & Security Controls */}
      <div className="bg-[#0a1026] border border-slate-800/80 rounded-2xl p-6">
        <div className="flex flex-wrap items-center justify-between gap-4 mb-4">
          <div className="flex items-center gap-3">
            <Shield className="w-5 h-5 text-cyan-400" />
            <div>
              <h2 className="text-lg font-bold text-white">Persistent Memory & Privacy Controls</h2>
              <p className="text-xs text-slate-400">Inspect, toggle, or purge what PrepPilot AI remembers across sessions</p>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <button
              onClick={toggleMemory}
              className={`px-3 py-1.5 rounded-xl text-xs font-semibold border transition ${
                memoryData.memoryEnabled
                  ? 'bg-emerald-500/15 border-emerald-500/40 text-emerald-300'
                  : 'bg-slate-800 border-slate-700 text-slate-400'
              }`}
            >
              Memory: {memoryData.memoryEnabled ? 'ENABLED' : 'PAUSED'}
            </button>
            <button
              onClick={clearMemories}
              className="px-3 py-1.5 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-300 text-xs font-medium hover:bg-rose-500/20"
            >
              Purge All
            </button>
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
          {memoryData.memories.map((m) => (
            <div key={m.id} className="p-3.5 rounded-xl bg-[#050814] border border-slate-800 flex items-start justify-between gap-3">
              <div>
                <div className="flex items-center gap-2">
                  <Brain className="w-3.5 h-3.5 text-indigo-400" />
                  <span className="text-[11px] font-semibold text-indigo-300">{m.memoryType}</span>
                  <span className="text-[11px] text-slate-500">Session {m.sourceSession}</span>
                </div>
                <div className="text-xs font-medium text-white mt-1">{m.memoryKey}</div>
                <div className="text-xs text-slate-400 mt-0.5">{m.memoryValue}</div>
              </div>
              <button onClick={() => deleteMemory(m.id)} className="text-slate-500 hover:text-rose-400">
                <Trash2 className="w-4 h-4" />
              </button>
            </div>
          ))}
        </div>
      </div>

      {/* Background Scheduler */}
      <div className="bg-[#0a1026] border border-slate-800/80 rounded-2xl p-6">
        <div className="flex items-center gap-2 mb-4">
          <Clock className="w-5 h-5 text-amber-400" />
          <h3 className="text-base font-bold text-white">Background Task Scheduler</h3>
        </div>
        <div className="space-y-3">
          {tasks.map((t) => (
            <div key={t.id} className="p-3.5 rounded-xl bg-[#050814] border border-slate-800 flex flex-wrap items-center justify-between gap-3">
              <div>
                <div className="text-sm font-medium text-white">{t.taskName}</div>
                <div className="text-xs text-slate-400">{t.taskType} · {t.lastResult}</div>
              </div>
              <button
                onClick={() => runTaskNow(t.id)}
                className="px-3 py-1.5 rounded-xl bg-indigo-600/20 border border-indigo-500/40 text-indigo-300 text-xs font-medium flex items-center gap-1.5 hover:bg-indigo-600/30"
              >
                <Play className="w-3.5 h-3.5" /> Run Now
              </button>
            </div>
          ))}
        </div>
      </div>

      {/* Agent Activity Logs */}
      <div className="bg-[#0a1026] border border-slate-800/80 rounded-2xl p-6">
        <div className="flex items-center gap-2 mb-4">
          <Activity className="w-5 h-5 text-emerald-400" />
          <h3 className="text-base font-bold text-white">Agent Tool Execution & Activity Logs</h3>
        </div>
        <div className="space-y-2 max-h-72 overflow-y-auto">
          {logs.map((l) => (
            <div key={l.id} className="p-3 rounded-xl bg-[#050814] border border-slate-800 text-xs flex flex-wrap items-center justify-between gap-2">
              <div>
                <span className="px-2 py-0.5 rounded bg-indigo-500/15 text-indigo-300 font-semibold mr-2">{l.toolName}</span>
                <span className="text-white font-medium">{l.actionSummary}</span>
                <div className="text-slate-500 mt-1">{l.reasoning}</div>
              </div>
              <span className="text-emerald-400 font-semibold">{l.status}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
