import React, { useEffect, useState } from 'react';
import { Play, Award, CheckCircle2 } from 'lucide-react';
import { apiRequest } from '../api';

const QUESTION_BANK = {
  CODING: [
    {
      q: 'What is the time complexity of finding two numbers that sum to a target using a HashMap?',
      options: ['O(n²)', 'O(n log n)', 'O(n)', 'O(1)'],
      answer: 2,
      topic: 'Arrays & Hashing',
    },
    {
      q: 'Which technique optimizes overlapping subproblems in Dynamic Programming?',
      options: ['Greedy choice', 'Memoization / Tabulation', 'Binary Search', 'Backtracking'],
      answer: 1,
      topic: 'Dynamic Programming',
    },
    {
      q: 'Which data structure is used for Breadth-First Search (BFS) on a graph?',
      options: ['Stack', 'Queue', 'Priority Queue', 'Trie'],
      answer: 1,
      topic: 'Graphs',
    },
  ],
  APTITUDE: [
    {
      q: 'A train 150m long passes a pole in 15 seconds. What is its speed in km/hr?',
      options: ['36 km/hr', '45 km/hr', '54 km/hr', '60 km/hr'],
      answer: 0,
      topic: 'Time, Speed & Distance',
    },
    {
      q: 'In how many ways can 5 students be seated in a row?',
      options: ['25', '60', '120', '240'],
      answer: 2,
      topic: 'Permutations',
    },
    {
      q: 'What is the probability of getting a sum of 7 when rolling two fair 6-sided dice?',
      options: ['1/6', '1/12', '5/36', '7/36'],
      answer: 0,
      topic: 'Probability',
    },
  ],
  TECHNICAL: [
    {
      q: 'In DBMS, which isolation level prevents dirty reads but allows non-repeatable reads?',
      options: ['READ UNCOMMITTED', 'READ COMMITTED', 'REPEATABLE READ', 'SERIALIZABLE'],
      answer: 1,
      topic: 'DBMS',
    },
    {
      q: 'Which HTTP status code indicates that a resource was successfully created?',
      options: ['200 OK', '201 Created', '204 No Content', '400 Bad Request'],
      answer: 1,
      topic: 'Web & APIs',
    },
    {
      q: 'What is the main purpose of virtual memory in an Operating System?',
      options: ['Increase CPU clock speed', 'Allow programs to use more memory than physical RAM', 'Encrypt disk sectors', 'Replace L1 cache'],
      answer: 1,
      topic: 'Operating Systems',
    },
  ],
};

export default function AssessmentsView() {
  const [assessments, setAssessments] = useState([]);
  const [takingQuiz, setTakingQuiz] = useState(true);
  const [answers, setAnswers] = useState({});
  const [category, setCategory] = useState('CODING');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    apiRequest('/assessments').then(setAssessments).catch(() => {});
  }, []);

  const questions = QUESTION_BANK[category] || QUESTION_BANK.CODING;

  const handleCategoryChange = (newCat) => {
    setCategory(newCat);
    setAnswers({});
    setTakingQuiz(true);
  };

  const handleSubmitQuiz = async () => {
    setSubmitting(true);
    try {
      let correct = 0;
      const weak = [];
      questions.forEach((q, idx) => {
        if (answers[idx] === q.answer) correct++;
        else weak.push(q.topic);
      });
      const score = Math.round((correct / questions.length) * 100);
      const created = await apiRequest('/assessments/submit', {
        method: 'POST',
        body: JSON.stringify({
          title: `${category} Diagnostic Sprint`,
          category,
          difficulty: 'MEDIUM',
          score,
          maxScore: 100,
          timeTakenMinutes: 12,
          weakTopics: weak.join(', '),
        }),
      });
      setAssessments([created, ...assessments]);
      setAnswers({});
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold text-slate-900">Coding, Aptitude & Technical Assessments</h2>
          <p className="text-sm text-slate-500">Results automatically update your persistent weakness memory</p>
        </div>
        <div className="flex items-center gap-2">
          <select
            value={category}
            onChange={(e) => handleCategoryChange(e.target.value)}
            className="px-3 py-2 rounded-xl bg-white border border-slate-300 text-sm text-slate-900 focus:outline-none focus:border-indigo-500"
          >
            <option value="CODING">Coding (DSA)</option>
            <option value="APTITUDE">Aptitude</option>
            <option value="TECHNICAL">Core CS</option>
          </select>
          <button
            type="button"
            onClick={() => { setAnswers({}); setTakingQuiz(true); }}
            className="px-4 py-2 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium flex items-center gap-2 transition"
          >
            <Play className="w-4 h-4" /> Start Assessment
          </button>
        </div>
      </div>

      {takingQuiz && (
        <div className="bg-white border border-indigo-200 rounded-2xl p-6 space-y-5 shadow-sm">
          <div className="flex items-center justify-between">
            <h3 className="text-base font-semibold text-slate-900">Interactive Practice ({category})</h3>
            <span className="text-xs text-slate-500">{Object.keys(answers).length}/{questions.length} answered</span>
          </div>
          {questions.map((item, idx) => (
            <div key={idx} className="space-y-2">
              <p className="text-sm text-slate-800 font-medium">{idx + 1}. {item.q}</p>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                {item.options.map((opt, oIdx) => (
                  <button
                    key={oIdx}
                    type="button"
                    onClick={() => setAnswers({ ...answers, [idx]: oIdx })}
                    className={`p-2.5 rounded-xl border text-left text-xs transition flex items-center justify-between ${
                      answers[idx] === oIdx
                        ? 'bg-indigo-50 border-indigo-500 text-indigo-700 font-medium'
                        : 'bg-slate-50 border-slate-200 text-slate-700 hover:bg-slate-100'
                    }`}
                  >
                    <span>{opt}</span>
                    {answers[idx] === oIdx && <CheckCircle2 className="w-4 h-4 text-indigo-600 shrink-0" />}
                  </button>
                ))}
              </div>
            </div>
          ))}
          <div className="flex gap-3">
            <button
              type="button"
              disabled={submitting}
              onClick={handleSubmitQuiz}
              className="px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-sm font-medium disabled:opacity-60"
            >
              {submitting ? 'Evaluating...' : 'Submit & Evaluate'}
            </button>
          </div>
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {assessments.map((a) => (
          <div key={a.id} className="bg-white border border-slate-200 rounded-2xl p-5 shadow-sm">
            <div className="flex items-center justify-between mb-2">
              <span className="text-xs font-semibold px-2.5 py-0.5 rounded bg-indigo-50 text-indigo-700 border border-indigo-200">
                {a.category}
              </span>
              <span className="text-sm font-bold text-cyan-700 flex items-center gap-1">
                <Award className="w-4 h-4" /> {a.accuracyPercent}%
              </span>
            </div>
            <h3 className="text-sm font-semibold text-slate-900">{a.title}</h3>
            <p className="text-xs text-slate-600 mt-1">{a.feedbackSummary}</p>
            {a.weakTopics && (
              <div className="mt-3 text-[11px] text-amber-700 font-medium">Weakness flagged: {a.weakTopics}</div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
