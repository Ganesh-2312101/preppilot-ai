import React, { useEffect, useState } from 'react';
import { Send, Plus, Bot, User as UserIcon, ThumbsUp, AlertTriangle, Sparkles, Loader2 } from 'lucide-react';
import { apiRequest } from '../api';

export default function SidekickChat() {
  const [sessions, setSessions] = useState([]);
  const [activeSession, setActiveSession] = useState(null);
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState('');
  const [sending, setSending] = useState(false);
  const [feedbackNotice, setFeedbackNotice] = useState('');

  const loadSessions = async () => {
    const list = await apiRequest('/sidekick/sessions');
    setSessions(list);
    if (list.length > 0 && !activeSession) {
      setActiveSession(list[0]);
    }
  };

  useEffect(() => {
    loadSessions().catch(() => {});
  }, []);

  useEffect(() => {
    if (activeSession) {
      apiRequest(`/sidekick/sessions/${activeSession.id}/messages`)
        .then(setMessages)
        .catch(() => {});
    }
  }, [activeSession]);

  const handleNewSession = async () => {
    const created = await apiRequest('/sidekick/sessions', {
      method: 'POST',
      body: JSON.stringify({ title: `Session ${sessions.length + 1} - Adaptive Coaching` }),
    });
    setSessions([created, ...sessions]);
    setActiveSession(created);
  };

  const handleSend = async (textOverride) => {
    const msg = (textOverride ?? input).trim();
    if (!msg || !activeSession) return;
    setSending(true);
    if (!textOverride) setInput('');
    try {
      const reply = await apiRequest('/sidekick/chat', {
        method: 'POST',
        body: JSON.stringify({ sessionId: activeSession.id, message: msg }),
      });
      const updated = await apiRequest(`/sidekick/sessions/${activeSession.id}/messages`);
      setMessages(updated);
    } finally {
      setSending(false);
    }
  };

  const handleFeedback = async (feedbackType) => {
    const res = await apiRequest('/feedback', {
      method: 'POST',
      body: JSON.stringify({
        sessionId: activeSession?.id,
        feedbackType,
        comment: `User clicked ${feedbackType} in Sidekick workspace`,
      }),
    });
    setFeedbackNotice(res.adaptationApplied);
    setTimeout(() => setFeedbackNotice(''), 5000);
  };

  return (
    <div className="grid grid-cols-1 lg:grid-cols-4 gap-5 h-[calc(100vh-8rem)]">
      {/* Session List */}
      <div className="bg-[#0a1026] border border-slate-800/80 rounded-2xl p-4 flex flex-col">
        <button
          onClick={handleNewSession}
          className="w-full py-2.5 px-3 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium flex items-center justify-center gap-2 mb-4 transition"
        >
          <Plus className="w-4 h-4" /> New Session
        </button>
        <div className="space-y-2 overflow-y-auto flex-1">
          {sessions.map((s) => (
            <button
              key={s.id}
              onClick={() => setActiveSession(s)}
              className={`w-full text-left p-3 rounded-xl border transition ${
                activeSession?.id === s.id
                  ? 'bg-indigo-600/20 border-indigo-500/50 text-white'
                  : 'bg-[#050814] border-slate-800/80 text-slate-400 hover:text-white'
              }`}
            >
              <div className="text-xs font-semibold truncate">{s.title}</div>
              <div className="text-[11px] text-slate-500 mt-1 truncate">{s.adaptationNote}</div>
            </button>
          ))}
        </div>
      </div>

      {/* Chat Workspace */}
      <div className="lg:col-span-3 bg-[#0a1026] border border-slate-800/80 rounded-2xl flex flex-col overflow-hidden">
        <div className="p-4 border-b border-slate-800/80 flex flex-wrap items-center justify-between gap-2">
          <div>
            <h3 className="text-sm font-semibold text-white">{activeSession?.title || 'AI Sidekick'}</h3>
            <p className="text-xs text-slate-400">{activeSession?.adaptationNote}</p>
          </div>
          <div className="flex items-center gap-2">
            <button onClick={() => handleFeedback('TOO_HARD')} className="px-2.5 py-1 rounded-lg bg-amber-500/10 border border-amber-500/30 text-amber-300 text-xs hover:bg-amber-500/20">
              Too Hard
            </button>
            <button onClick={() => handleFeedback('TOO_EASY')} className="px-2.5 py-1 rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-300 text-xs hover:bg-cyan-500/20">
              Too Easy
            </button>
            <button onClick={() => handleFeedback('HELPFUL')} className="px-2.5 py-1 rounded-lg bg-emerald-500/10 border border-emerald-500/30 text-emerald-300 text-xs hover:bg-emerald-500/20 flex items-center gap-1">
              <ThumbsUp className="w-3 h-3" /> Helpful
            </button>
          </div>
        </div>

        {feedbackNotice && (
          <div className="mx-4 mt-3 p-2.5 rounded-xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-300 text-xs flex items-center gap-2">
            <Sparkles className="w-4 h-4 shrink-0" />
            <span><strong>Adapted:</strong> {feedbackNotice}</span>
          </div>
        )}

        <div className="flex-1 overflow-y-auto p-4 space-y-4">
          {messages.map((m) => {
            let clarifications = [];
            try {
              clarifications = m.clarificationQuestions ? JSON.parse(m.clarificationQuestions) : [];
            } catch {
              clarifications = [];
            }
            const isAgent = m.sender === 'AGENT';
            return (
              <div key={m.id} className={`flex gap-3 ${isAgent ? '' : 'justify-end'}`}>
                {isAgent && (
                  <div className="w-8 h-8 rounded-lg bg-indigo-600/20 border border-indigo-500/40 flex items-center justify-center shrink-0">
                    <Bot className="w-4 h-4 text-indigo-400" />
                  </div>
                )}
                <div className={`max-w-2xl rounded-2xl p-4 text-sm ${
                  isAgent
                    ? 'bg-[#050814] border border-slate-800 text-slate-200'
                    : 'bg-indigo-600 text-white'
                }`}>
                  <div className="whitespace-pre-wrap leading-relaxed">{m.content}</div>
                  {isAgent && m.toolInvoked && (
                    <div className="mt-2 pt-2 border-t border-slate-800/80 flex flex-wrap items-center gap-2 text-[11px] text-slate-400">
                      <span className="px-2 py-0.5 rounded bg-indigo-500/10 text-indigo-300 border border-indigo-500/20">
                        Tool: {m.toolInvoked}
                      </span>
                      {m.agentReasoning && <span>{m.agentReasoning}</span>}
                    </div>
                  )}
                  {clarifications.length > 0 && (
                    <div className="mt-3 flex flex-wrap gap-2">
                      {clarifications.map((q, idx) => (
                        <button
                          key={idx}
                          onClick={() => handleSend(q)}
                          className="text-left text-xs px-3 py-1.5 rounded-xl bg-cyan-500/10 border border-cyan-500/30 text-cyan-300 hover:bg-cyan-500/20 transition"
                        >
                          {q}
                        </button>
                      ))}
                    </div>
                  )}
                </div>
                {!isAgent && (
                  <div className="w-8 h-8 rounded-lg bg-slate-800 flex items-center justify-center shrink-0">
                    <UserIcon className="w-4 h-4 text-slate-300" />
                  </div>
                )}
              </div>
            );
          })}
        </div>

        <form
          onSubmit={(e) => {
            e.preventDefault();
            handleSend();
          }}
          className="p-4 border-t border-slate-800/80 flex gap-3"
        >
          <input
            type="text"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Ask PrepPilot AI about your roadmap, weak topics, or interview prep..."
            className="flex-1 px-4 py-2.5 rounded-xl bg-[#050814] border border-slate-800 text-white text-sm focus:outline-none focus:border-indigo-500"
          />
          <button
            type="submit"
            disabled={sending}
            className="px-4 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium flex items-center gap-2 disabled:opacity-60"
          >
            {sending ? <Loader2 className="w-4 h-4 animate-spin" /> : <Send className="w-4 h-4" />}
            Send
          </button>
        </form>
      </div>
    </div>
  );
}
