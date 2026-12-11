import React, { useEffect, useState, useRef } from 'react';
import { Mic, MicOff, Send, Star, Volume2, VolumeX } from 'lucide-react';
import { apiRequest } from '../api';

export default function MockInterviewView() {
  const [interviews, setInterviews] = useState([]);
  const [active, setActive] = useState(null);
  const [answer, setAnswer] = useState('');
  const [type, setType] = useState('TECHNICAL');
  const [speaking, setSpeaking] = useState(false);
  const [listening, setListening] = useState(false);
  const recognitionRef = useRef(null);

  useEffect(() => {
    apiRequest('/interviews').then(setInterviews).catch(() => {});
    return () => {
      window.speechSynthesis?.cancel();
      recognitionRef.current?.stop();
    };
  }, []);

  const speakText = (text) => {
    if (!('speechSynthesis' in window) || !text) return;
    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.rate = 1.0;
    utterance.pitch = 1.0;
    utterance.onstart = () => setSpeaking(true);
    utterance.onend = () => setSpeaking(false);
    utterance.onerror = () => setSpeaking(false);
    window.speechSynthesis.speak(utterance);
  };

  const stopSpeaking = () => {
    window.speechSynthesis?.cancel();
    setSpeaking(false);
  };

  const toggleListening = () => {
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRecognition) {
      alert('Speech recognition is not supported in this browser. Please use Chrome or Edge.');
      return;
    }
    if (listening) {
      recognitionRef.current?.stop();
      setListening(false);
      return;
    }
    const recognition = new SpeechRecognition();
    recognition.lang = 'en-US';
    recognition.interimResults = true;
    recognition.continuous = true;
    recognition.onresult = (event) => {
      let transcript = '';
      for (let i = 0; i < event.results.length; i++) {
        transcript += event.results[i][0].transcript + ' ';
      }
      setAnswer(transcript.trim());
    };
    recognition.onerror = () => setListening(false);
    recognition.onend = () => setListening(false);
    recognitionRef.current = recognition;
    recognition.start();
    setListening(true);
  };

  const handleStart = async () => {
    const created = await apiRequest('/interviews/start', {
      method: 'POST',
      body: JSON.stringify({ interviewType: type }),
    });
    setActive(created);
    setInterviews([created, ...interviews]);
    setAnswer('');
    speakText(created.question);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!answer.trim() || !active) return;
    if (listening) {
      recognitionRef.current?.stop();
      setListening(false);
    }
    const updated = await apiRequest(`/interviews/${active.id}/answer`, {
      method: 'POST',
      body: JSON.stringify({ answer }),
    });
    setActive(updated);
    setInterviews(interviews.map((i) => (i.id === updated.id ? updated : i)));
    setAnswer('');
    if (updated.aiFeedback) {
      speakText(`Your overall score is ${updated.overallScore} out of 100. ${updated.aiFeedback}`);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold text-slate-900">AI Mock Interviews</h2>
          <p className="text-sm text-slate-500">Practice Technical, Behavioral & System Design rounds with voice-over & instant scoring</p>
        </div>
        <div className="flex items-center gap-2">
          <select
            value={type}
            onChange={(e) => setType(e.target.value)}
            className="px-3 py-2 rounded-xl bg-white border border-slate-300 text-sm text-slate-900 focus:outline-none focus:border-indigo-500"
          >
            <option value="TECHNICAL">Technical (DSA)</option>
            <option value="SYSTEM_DESIGN">System Design</option>
            <option value="BEHAVIORAL">Behavioral (STAR)</option>
          </select>
          <button
            onClick={handleStart}
            className="px-4 py-2 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium flex items-center gap-2 transition"
          >
            <Mic className="w-4 h-4" /> New Mock Interview
          </button>
        </div>
      </div>

      {active && (
        <div className="bg-white border border-indigo-200 rounded-2xl p-6 space-y-4 shadow-sm">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="text-xs font-semibold text-indigo-700">{active.interviewType} · {active.roleFocus}</div>
            <button
              type="button"
              onClick={() => (speaking ? stopSpeaking() : speakText(active.question))}
              className="px-3 py-1 rounded-lg bg-indigo-50 border border-indigo-200 text-indigo-700 text-xs font-medium flex items-center gap-1.5 hover:bg-indigo-100"
            >
              {speaking ? <VolumeX className="w-3.5 h-3.5" /> : <Volume2 className="w-3.5 h-3.5" />}
              {speaking ? 'Stop Voice' : 'Read Question'}
            </button>
          </div>
          <p className="text-base font-medium text-slate-900">{active.question}</p>
          {!active.userAnswer ? (
            <form onSubmit={handleSubmit} className="space-y-3">
              <textarea
                rows={4}
                value={answer}
                onChange={(e) => setAnswer(e.target.value)}
                placeholder="Type your structured answer here, or click 'Speak Answer'..."
                className="w-full p-3 rounded-xl bg-slate-50 border border-slate-300 text-sm text-slate-900 focus:outline-none focus:border-indigo-500"
              />
              <div className="flex flex-wrap gap-2">
                <button
                  type="button"
                  onClick={toggleListening}
                  className={`px-4 py-2 rounded-xl text-sm font-medium flex items-center gap-2 border transition ${
                    listening
                      ? 'bg-rose-50 border-rose-300 text-rose-700'
                      : 'bg-slate-100 border-slate-300 text-slate-700 hover:bg-slate-200'
                  }`}
                >
                  {listening ? <MicOff className="w-4 h-4" /> : <Mic className="w-4 h-4" />}
                  {listening ? 'Stop Recording' : 'Speak Answer'}
                </button>
                <button type="submit" className="px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-sm font-medium flex items-center gap-2">
                  <Send className="w-4 h-4" /> Submit Answer
                </button>
              </div>
            </form>
          ) : (
            <div className="p-4 rounded-xl bg-slate-50 border border-slate-200 space-y-2">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="flex gap-4 text-xs font-semibold text-emerald-700">
                  <span>Overall: {active.overallScore}/100</span>
                  <span>Technical: {active.technicalScore}/100</span>
                  <span>Communication: {active.communicationScore}/100</span>
                </div>
                <button
                  type="button"
                  onClick={() => speakText(active.aiFeedback)}
                  className="px-2.5 py-1 rounded-lg bg-white border border-slate-300 text-slate-700 text-xs flex items-center gap-1 hover:bg-slate-100"
                >
                  <Volume2 className="w-3.5 h-3.5" /> Read Feedback
                </button>
              </div>
              <p className="text-xs text-slate-700">{active.aiFeedback}</p>
            </div>
          )}
        </div>
      )}

      <div className="space-y-3">
        {interviews.map((i) => (
          <div key={i.id} className="bg-white border border-slate-200 rounded-2xl p-5 shadow-sm">
            <div className="flex items-center justify-between mb-2">
              <span className="text-xs font-semibold px-2.5 py-0.5 rounded bg-indigo-50 text-indigo-700 border border-indigo-200">{i.interviewType}</span>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => speakText(i.question)}
                  className="text-slate-500 hover:text-indigo-600"
                  title="Read question aloud"
                >
                  <Volume2 className="w-4 h-4" />
                </button>
                {i.overallScore && (
                  <span className="text-xs font-bold text-amber-600 flex items-center gap-1">
                    <Star className="w-3.5 h-3.5" /> {i.overallScore}/100
                  </span>
                )}
              </div>
            </div>
            <p className="text-sm font-medium text-slate-900">{i.question}</p>
            {i.aiFeedback && <p className="text-xs text-slate-600 mt-2">{i.aiFeedback}</p>}
          </div>
        ))}
      </div>
    </div>
  );
}
