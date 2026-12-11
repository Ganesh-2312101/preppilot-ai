import React, { useEffect, useState } from 'react';
import { RefreshCw, CheckCircle2, Circle, Clock, Sparkles } from 'lucide-react';
import { apiRequest } from '../api';

export default function RoadmapView() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);

  const loadRoadmap = () => apiRequest('/roadmap').then(setItems).catch(() => {});

  useEffect(() => {
    loadRoadmap();
  }, []);

  const handleRegenerate = async () => {
    setLoading(true);
    try {
      const updated = await apiRequest('/roadmap/generate', { method: 'POST', body: JSON.stringify({}) });
      setItems(updated);
    } finally {
      setLoading(false);
    }
  };

  const toggleStatus = async (item) => {
    const next = item.status === 'COMPLETED' ? 'PENDING' : 'COMPLETED';
    const updated = await apiRequest(`/roadmap/${item.id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status: next }),
    });
    setItems(items.map((i) => (i.id === item.id ? updated : i)));
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold text-white">Personalized Preparation Roadmap</h2>
          <p className="text-sm text-slate-400">Daily & weekly plan dynamically adapted to your memory and feedback</p>
        </div>
        <button
          onClick={handleRegenerate}
          disabled={loading}
          className="px-4 py-2 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium flex items-center gap-2 transition"
        >
          <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
          Regenerate Plan
        </button>
      </div>

      <div className="space-y-3">
        {items.map((item) => {
          const done = item.status === 'COMPLETED';
          return (
            <div
              key={item.id}
              className={`p-4 rounded-2xl border transition flex items-start gap-4 ${
                done ? 'bg-emerald-500/5 border-emerald-500/20' : 'bg-[#0a1026] border-slate-800/80'
              }`}
            >
              <button onClick={() => toggleStatus(item)} className="mt-1 text-slate-400 hover:text-emerald-400">
                {done ? <CheckCircle2 className="w-5 h-5 text-emerald-400" /> : <Circle className="w-5 h-5" />}
              </button>
              <div className="flex-1">
                <div className="flex flex-wrap items-center gap-2">
                  <span className="text-xs font-semibold px-2 py-0.5 rounded bg-slate-800 text-slate-300">
                    Week {item.weekNumber} · Day {item.dayNumber}
                  </span>
                  <span className="text-xs px-2 py-0.5 rounded bg-indigo-500/15 text-indigo-300 border border-indigo-500/30">
                    {item.category}
                  </span>
                  <span className="text-xs px-2 py-0.5 rounded bg-cyan-500/10 text-cyan-300">
                    {item.difficulty}
                  </span>
                  <span className="text-xs text-slate-400 flex items-center gap-1 ml-auto">
                    <Clock className="w-3.5 h-3.5" /> {item.estimatedMinutes}m
                  </span>
                </div>
                <h3 className={`text-sm font-semibold mt-2 ${done ? 'line-through text-slate-500' : 'text-white'}`}>
                  {item.title}
                </h3>
                <p className="text-xs text-slate-400 mt-1">{item.description}</p>
                {item.adaptedReason && (
                  <div className="mt-2 text-[11px] text-amber-300/90 flex items-center gap-1">
                    <Sparkles className="w-3 h-3" /> {item.adaptedReason}
                  </div>
                )}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
