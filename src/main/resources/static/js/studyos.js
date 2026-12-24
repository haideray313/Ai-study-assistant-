/* ==========================================================================
   ScholarAI Enterprise StudyOS — Interactive SPA Engine v2.0
   ========================================================================== */

const APP = {
    view: 'dashboard',
    selectedStrategy: 'summary',
    lastGeneratedNote: null,
    notesCache: [],
    tasksCache: [],
    cardsCache: [],
    cardIndex: 0,
    timerInterval: null,
    timerTotalSec: 1500,
    timerRemainSec: 1500,
    timerMode: 'POMODORO',
    timerRunning: false,
    charts: {},
    quizState: { active: false, topic: '', difficulty: 'INTERMEDIATE', idx: 0, score: 0, questions: [] }
};

const VIEW_META = {
    dashboard: { title: 'Command Dashboard', sub: 'Your AI-powered academic overview, goals, and recent study activity' },
    studio: { title: 'AI Study Studio', sub: '7 Strategy-Pattern AI generators powered by Spring Boot async threads' },
    notes: { title: 'Smart Notes Vault', sub: 'Search, pin, edit, organize, and export your study materials' },
    flashcards: { title: 'Flashcard Arena', sub: '3D spaced-repetition flip cards with SQL Server mastery tracking' },
    quiz: { title: 'Quiz Simulator', sub: 'Interactive practice assessments with instant feedback and score logs' },
    planner: { title: 'Study Planner', sub: '3-column Kanban board for assignments, labs, and exam milestones' },
    focus: { title: 'Focus Timer', sub: 'Pomodoro & deep-work timer that logs sessions and awards XP' },
    resources: { title: 'Resource Library', sub: 'Curated course links, videos, textbooks, and documentation' },
    analytics: { title: 'Analytics & GPA', sub: 'Visual study telemetry charts and built-in semester GPA calculator' },
    architecture: { title: 'System & Profile', sub: 'Account preferences, theme, and live Spring Boot architecture diagnostics' }
};

document.addEventListener('DOMContentLoaded', () => {
    const savedTheme = localStorage.getItem('scholar_theme') || document.documentElement.dataset.theme || 'dark';
    applyTheme(savedTheme, false);

    document.addEventListener('keydown', (e) => {
        if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') { e.preventDefault(); toggleCmd(true); }
        if (e.key === 'Escape') { toggleCmd(false); closeModal('noteModal'); closeModal('taskModal'); closeModal('cardModal'); }
        if (e.code === 'Space' && APP.view === 'flashcards' && !['INPUT','TEXTAREA','SELECT'].includes(document.activeElement.tagName)) {
            e.preventDefault();
            flipCurrentCard();
        }
    });

    loadDashboard();
    initGpaRows();
    updateTimerDisplay();
});

function switchView(id) {
    if (!VIEW_META[id]) id = 'dashboard';
    APP.view = id;
    document.querySelectorAll('.view-panel').forEach(p => p.classList.add('hidden'));
    document.getElementById('view-' + id)?.classList.remove('hidden');
    document.querySelectorAll('.nav-item[data-view]').forEach(b => b.classList.toggle('active', b.dataset.view === id));
    document.getElementById('topbarTitle').textContent = VIEW_META[id].title;
    document.getElementById('topbarSub').textContent = VIEW_META[id].sub;
    closeMobileSidebar();

    if (id === 'dashboard') loadDashboard();
    if (id === 'notes') loadNotes();
    if (id === 'flashcards') loadFlashcards();
    if (id === 'planner') loadTasks();
    if (id === 'focus') loadFocusHistory();
    if (id === 'resources') loadResources();
    if (id === 'quiz') loadQuizHistory();
    if (id === 'analytics') loadAnalytics();
    if (id === 'architecture') loadSystemStatus();
}

function toggleMobileSidebar() {
    document.getElementById('sidebar').classList.toggle('open');
    document.getElementById('sidebarBackdrop').classList.toggle('open');
}
function closeMobileSidebar() {
    document.getElementById('sidebar').classList.remove('open');
    document.getElementById('sidebarBackdrop').classList.remove('open');
}

function applyTheme(theme, persist = false) {
    document.documentElement.dataset.theme = theme;
    localStorage.setItem('scholar_theme', theme);
    const icon = document.getElementById('themeIcon');
    if (icon) icon.className = theme === 'light' ? 'fa-solid fa-moon' : 'fa-solid fa-sun';
    const sel = document.getElementById('profTheme');
    if (sel) sel.value = theme;
    if (persist) {
        fetch('/api/profile', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ themePreference: theme }) }).catch(() => {});
    }
    if (APP.view === 'analytics') loadAnalytics();
}
function toggleTheme() {
    const next = document.documentElement.dataset.theme === 'light' ? 'dark' : 'light';
    applyTheme(next, true);
    showToast(`Switched to ${next === 'light' ? 'Light' : 'Dark'} Enterprise theme`, 'info');
}

function showToast(msg, type = 'info') {
    const c = document.getElementById('toastContainer');
    if (!c) return;
    const t = document.createElement('div');
    t.className = `toast ${type}`;
    const ic = type === 'success' ? 'fa-circle-check text-success' : (type === 'error' ? 'fa-circle-exclamation text-danger' : 'fa-circle-info text-accent');
    t.innerHTML = `<i class="fa-solid ${ic}"></i><span>${esc(msg)}</span>`;
    c.appendChild(t);
    setTimeout(() => { t.style.opacity = '0'; t.style.transition = 'opacity 0.25s'; setTimeout(() => t.remove(), 260); }, 3200);
}

function toggleCmd(show) {
    const m = document.getElementById('cmdModal');
    if (!m) return;
    if (show) {
        m.classList.remove('hidden');
        const i = document.getElementById('cmdSearch');
        i.value = '';
        filterCmd('');
        setTimeout(() => i.focus(), 40);
    } else m.classList.add('hidden');
}
function filterCmd(q) {
    const s = (q || '').toLowerCase();
    document.querySelectorAll('#cmdList .cmd-item').forEach(el => el.classList.toggle('hidden', !el.textContent.toLowerCase().includes(s)));
}
function openModal(id) { document.getElementById(id)?.classList.remove('hidden'); }
function closeModal(id) { document.getElementById(id)?.classList.add('hidden'); }

// ==========================================================================
// 1. DASHBOARD
// ==========================================================================
async function loadDashboard() {
    try {
        const res = await fetch('/api/analytics');
        if (!res.ok) return;
        const a = await res.json();
        setText('dashNotes', a.totalNotes);
        setText('dashFocus', a.totalFocusMinutes + 'm');
        setText('dashTasks', `${a.doneTasks}/${a.totalTasks}`);
        setText('dashQuiz', a.avgQuizPercent + '%');
        setText('sideLevel', `Level ${a.level}`);
        setText('sideXp', `${a.xpPoints} XP`);
        const xpPct = Math.min(100, (a.xpPoints % 200) / 2);
        const xpBar = document.getElementById('sideXpBar');
        if (xpBar) xpBar.style.width = xpPct + '%';
        setText('dashStreak', `${a.streakDays}-day streak`);
        setText('dashNoteBadge', a.totalNotes);
    } catch {}

    try {
        const nr = await fetch('/api/notes');
        if (nr.ok) {
            const notes = await nr.json();
            const box = document.getElementById('dashRecentNotes');
            if (box) {
                box.innerHTML = notes.slice(0, 4).map(n => `
                    <div style="display:flex;justify-content:space-between;align-items:center;padding:10px 12px;border-radius:10px;background:var(--bg-input);border:1px solid var(--border);margin-bottom:8px;">
                        <div style="min-width:0;">
                            <div style="font-size:13px;font-weight:600;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${esc(n.title)}</div>
                            <div style="font-size:11px;color:var(--text-muted);">${esc(n.courseTag || 'General')} • ${n.estimatedMinutes || 1} min read</div>
                        </div>
                        <span class="badge-chip">${esc(n.toolType || 'NOTE')}</span>
                    </div>`).join('') || `<div class="empty-state" style="padding:20px;"><p>No study notes yet — launch AI Study Studio!</p></div>`;
            }
        }
    } catch {}
}

// ==========================================================================
// 2. AI STUDY STUDIO (7 Strategy Pattern Generators)
// ==========================================================================
function selectStrategy(key, el) {
    APP.selectedStrategy = key;
    document.querySelectorAll('.strategy-card').forEach(c => c.classList.remove('selected'));
    el?.classList.add('selected');
}

async function generateWithAI() {
    const topic = (document.getElementById('aiTopic')?.value || '').trim();
    const courseTag = (document.getElementById('aiCourse')?.value || 'General').trim();
    const difficulty = document.getElementById('aiDifficulty')?.value || 'INTERMEDIATE';
    const context = (document.getElementById('aiContext')?.value || '').trim();
    const btn = document.getElementById('btnAiGen');
    const outCard = document.getElementById('aiOutputCard');

    if (!topic) { showToast('Enter a topic to generate study material', 'error'); return; }
    btn.disabled = true;
    btn.innerHTML = '<i class="fa-solid fa-circle-notch fa-spin"></i> Generating via Strategy Factory…';

    try {
        const res = await fetch('/api/notes/generate', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ toolType: APP.selectedStrategy, topic, courseTag, difficulty, context })
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || 'Generation failed');
        APP.lastGeneratedNote = data;
        setText('aiOutputTitle', data.title);
        setText('aiOutputMeta', `${data.toolType} • ${data.courseTag} • ${data.difficulty} • ${data.wordCount} words`);
        document.getElementById('aiOutputContent').textContent = data.content;
        outCard.classList.remove('hidden');
        showToast('Generated & saved (+25 XP earned!)', 'success');
        loadDashboard();
    } catch (e) {
        showToast(e.message, 'error');
    } finally {
        btn.disabled = false;
        btn.innerHTML = '<i class="fa-solid fa-wand-magic-sparkles"></i> Generate Study Material';
    }
}

function copyAiOutput() {
    const text = document.getElementById('aiOutputContent')?.textContent || '';
    navigator.clipboard.writeText(text).then(() => showToast('Copied study note to clipboard', 'success'));
}

function downloadAiMarkdown() {
    if (!APP.lastGeneratedNote) return;
    const blob = new Blob([APP.lastGeneratedNote.content], { type: 'text/markdown;charset=utf-8' });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = (APP.lastGeneratedNote.topic || 'study-note').replace(/[^a-z0-9]/gi, '_') + '.md';
    a.click();
}

// ==========================================================================
// 3. SMART NOTES VAULT
// ==========================================================================
async function loadNotes() {
    const q = encodeURIComponent((document.getElementById('noteSearch')?.value || '').trim());
    const type = encodeURIComponent(document.getElementById('noteTypeFilter')?.value || 'ALL');
    const fav = document.getElementById('noteFavOnly')?.checked ? 'true' : 'false';
    const res = await fetch(`/api/notes?q=${q}&type=${type}&favOnly=${fav}`);
    if (!res.ok) return;
    APP.notesCache = await res.json();
    const grid = document.getElementById('notesGrid');
    if (!APP.notesCache.length) {
        grid.innerHTML = `<div class="empty-state" style="grid-column:1/-1;"><i class="fa-regular fa-note-sticky"></i><h3>No notes found</h3><p>Generate notes with AI Study Studio or create a manual note.</p></div>`;
        return;
    }
    grid.innerHTML = APP.notesCache.map(n => `
        <div class="note-card ${n.pinned ? 'pinned' : ''}">
            <div style="display:flex;justify-content:space-between;align-items:center;gap:6px;">
                <div style="display:flex;gap:6px;flex-wrap:wrap;">
                    <span class="badge-chip">${esc(n.toolType || 'NOTE')}</span>
                    <span class="badge-chip course">${esc(n.courseTag || 'General')}</span>
                </div>
                <div style="display:flex;gap:4px;">
                    <button class="btn btn-secondary btn-sm" title="Pin" onclick="toggleNoteFlag(${n.id}, 'pinned', ${!n.pinned})"><i class="fa-solid fa-thumbtack ${n.pinned ? 'text-warning' : ''}"></i></button>
                    <button class="btn btn-secondary btn-sm" title="Favorite" onclick="toggleNoteFlag(${n.id}, 'favorite', ${!n.favorite})"><i class="fa-${n.favorite ? 'solid' : 'regular'} fa-star ${n.favorite ? 'text-warning' : ''}"></i></button>
                </div>
            </div>
            <h4 style="font-size:14.5px;font-weight:700;">${esc(n.title)}</h4>
            <div class="note-preview">${esc(n.content)}</div>
            <div style="display:flex;justify-content:space-between;align-items:center;margin-top:auto;padding-top:8px;border-top:1px solid var(--border);font-size:11px;color:var(--text-muted);">
                <span>${n.wordCount || 0} words • ${n.estimatedMinutes || 1}m read</span>
                <div style="display:flex;gap:6px;">
                    <button class="btn btn-secondary btn-sm" onclick="openViewNote(${n.id})"><i class="fa-regular fa-eye"></i></button>
                    <button class="btn btn-danger btn-sm" onclick="deleteNote(${n.id})"><i class="fa-solid fa-trash"></i></button>
                </div>
            </div>
        </div>`).join('');
}

async function toggleNoteFlag(id, field, val) {
    await fetch(`/api/notes/${id}`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ [field]: val }) });
    loadNotes();
}

async function deleteNote(id) {
    if (!confirm('Delete this study note?')) return;
    await fetch(`/api/notes/${id}`, { method: 'DELETE' });
    showToast('Note deleted', 'info');
    loadNotes();
}

function openViewNote(id) {
    const n = APP.notesCache.find(x => x.id === id);
    if (!n) return;
    setText('viewNoteTitle', n.title);
    document.getElementById('viewNoteBody').textContent = n.content;
    openModal('viewNoteModal');
}

async function submitManualNote(e) {
    e.preventDefault();
    const res = await fetch('/api/notes/manual', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            title: document.getElementById('mnTitle').value.trim(),
            courseTag: document.getElementById('mnCourse').value.trim() || 'General',
            content: document.getElementById('mnContent').value.trim()
        })
    });
    if (res.ok) {
        closeModal('noteModal');
        document.getElementById('mnTitle').value = '';
        document.getElementById('mnContent').value = '';
        showToast('Manual note saved (+15 XP)!', 'success');
        loadNotes();
    }
}

// ==========================================================================
// 4. FLASHCARD ARENA (3D FLIP)
// ==========================================================================
async function loadFlashcards() {
    const res = await fetch('/api/flashcards');
    if (!res.ok) return;
    APP.cardsCache = await res.json();
    APP.cardIndex = 0;
    renderCurrentCard();
}

function renderCurrentCard() {
    const stage = document.getElementById('flashcardStage');
    const controls = document.getElementById('fcControls');
    const empty = document.getElementById('fcEmpty');
    stage.classList.remove('flipped');

    if (!APP.cardsCache.length) {
        stage.classList.add('hidden');
        controls.classList.add('hidden');
        empty.classList.remove('hidden');
        setText('fcCounter', '0 / 0 cards');
        return;
    }
    stage.classList.remove('hidden');
    controls.classList.remove('hidden');
    empty.classList.add('hidden');

    const c = APP.cardsCache[APP.cardIndex % APP.cardsCache.length];
    setText('fcFront', c.frontText);
    setText('fcBack', c.backText);
    setText('fcDeckBadge', `${c.deckName} • Mastery ${c.masteryLevel}/5`);
    setText('fcCounter', `${APP.cardIndex + 1} / ${APP.cardsCache.length}`);
}

function flipCurrentCard() { document.getElementById('flashcardStage')?.classList.toggle('flipped'); }
function prevCard() { if (!APP.cardsCache.length) return; APP.cardIndex = (APP.cardIndex - 1 + APP.cardsCache.length) % APP.cardsCache.length; renderCurrentCard(); }
function nextCard() { if (!APP.cardsCache.length) return; APP.cardIndex = (APP.cardIndex + 1) % APP.cardsCache.length; renderCurrentCard(); }
function shuffleCards() { APP.cardsCache.sort(() => Math.random() - 0.5); APP.cardIndex = 0; renderCurrentCard(); showToast('Deck shuffled', 'info'); }

async function rateCard(rating) {
    if (!APP.cardsCache.length) return;
    const c = APP.cardsCache[APP.cardIndex];
    const res = await fetch(`/api/flashcards/${c.id}/review`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ rating })
    });
    if (res.ok) {
        APP.cardsCache[APP.cardIndex] = await res.json();
        showToast(`Marked as ${rating} (+5 XP)`, 'success');
        nextCard();
    }
}

async function submitFlashcard(e) {
    e.preventDefault();
    const res = await fetch('/api/flashcards', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            deckName: document.getElementById('fcNewDeck').value.trim() || 'General Deck',
            frontText: document.getElementById('fcNewFront').value.trim(),
            backText: document.getElementById('fcNewBack').value.trim()
        })
    });
    if (res.ok) {
        closeModal('cardModal');
        document.getElementById('fcNewFront').value = '';
        document.getElementById('fcNewBack').value = '';
        showToast('Flashcard added to deck!', 'success');
        loadFlashcards();
    }
}

// ==========================================================================
// 5. QUIZ SIMULATOR
// ==========================================================================
function startQuiz() {
    const topic = (document.getElementById('quizTopic')?.value || 'Software Design').trim();
    const diff = document.getElementById('quizDifficulty')?.value || 'INTERMEDIATE';
    APP.quizState = {
        active: true, topic, difficulty: diff, idx: 0, score: 0,
        questions: [
            { q: `What is the main advantage of applying modular architecture in ${topic}?`, opts: ['Tighter coupling', 'Higher maintainability & testability', 'Slower iteration', 'Duplicated logic'], a: 1 },
            { q: `Which design pattern separates algorithm selection from caller code in ${topic}?`, opts: ['Strategy Pattern', 'God Object', 'Global Static Map', 'Spaghetti Branching'], a: 0 },
            { q: `Why is asynchronous processing (@Async) useful in Spring Boot portals handling ${topic}?`, opts: ['Blocks UI threads', 'Prevents thread safety', 'Keeps responses fast while background work runs', 'Disables database writes'], a: 2 },
            { q: `Which study method maximizes long-term retention for ${topic}?`, opts: ['Highlighting every line', 'Active recall & spaced repetition', 'Reading once silently', 'Ignoring practice problems'], a: 1 },
            { q: `What is the best practice before deploying changes related to ${topic}?`, opts: ['Skip verification', 'Test edge cases & review separation of concerns', 'Hardcode credentials', 'Remove logs'], a: 1 }
        ]
    };
    document.getElementById('quizSetup').classList.add('hidden');
    document.getElementById('quizResult').classList.add('hidden');
    document.getElementById('quizRunner').classList.remove('hidden');
    renderQuizQuestion();
}

function renderQuizQuestion() {
    const qs = APP.quizState;
    const cur = qs.questions[qs.idx];
    setText('quizProg', `Question ${qs.idx + 1} of ${qs.questions.length}`);
    setText('quizQuestion', cur.q);
    document.getElementById('quizBar').style.width = `${((qs.idx + 1) / qs.questions.length) * 100}%`;
    document.getElementById('quizOptions').innerHTML = cur.opts.map((o, i) =>
        `<button class="quiz-option" onclick="answerQuiz(${i}, this)">${String.fromCharCode(65+i)}) ${esc(o)}</button>`
    ).join('');
}

async function answerQuiz(choice, el) {
    const qs = APP.quizState;
    const cur = qs.questions[qs.idx];
    document.querySelectorAll('.quiz-option').forEach(b => b.disabled = true);
    if (choice === cur.a) { el.classList.add('correct'); qs.score++; }
    else { el.classList.add('wrong'); document.querySelectorAll('.quiz-option')[cur.a]?.classList.add('correct'); }

    setTimeout(async () => {
        qs.idx++;
        if (qs.idx < qs.questions.length) renderQuizQuestion();
        else {
            const pct = Math.round((qs.score * 100) / qs.questions.length);
            document.getElementById('quizRunner').classList.add('hidden');
            document.getElementById('quizResult').classList.remove('hidden');
            setText('quizFinalScore', `${qs.score} / ${qs.questions.length} (${pct}%)`);
            await fetch('/api/quizzes', {
                method: 'POST', headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ topic: qs.topic, difficulty: qs.difficulty, score: qs.score, totalQuestions: qs.questions.length })
            });
            showToast(`Quiz saved! Earned +${15 + qs.score * 5} XP`, 'success');
            loadQuizHistory();
        }
    }, 650);
}

function resetQuiz() {
    document.getElementById('quizResult').classList.add('hidden');
    document.getElementById('quizRunner').classList.add('hidden');
    document.getElementById('quizSetup').classList.remove('hidden');
}

async function loadQuizHistory() {
    const res = await fetch('/api/quizzes');
    if (!res.ok) return;
    const list = await res.json();
    const tb = document.getElementById('quizHistoryBody');
    if (!tb) return;
    tb.innerHTML = list.map(q => `<tr>
        <td><strong>${esc(q.topic)}</strong></td>
        <td><span class="badge-chip">${esc(q.difficulty)}</span></td>
        <td class="mono">${q.score}/${q.totalQuestions} (${q.percentage}%)</td>
        <td class="mono text-muted">${esc((q.attemptedAt || '').replace('T',' ').substring(0,16))}</td>
    </tr>`).join('') || `<tr><td colspan="4" class="text-muted" style="text-align:center;padding:18px;">No quiz attempts yet.</td></tr>`;
}

// ==========================================================================
// 6. STUDY PLANNER (KANBAN)
// ==========================================================================
async function loadTasks() {
    const res = await fetch('/api/tasks');
    if (!res.ok) return;
    APP.tasksCache = await res.json();
    const cols = { TODO: document.getElementById('colTODO'), IN_PROGRESS: document.getElementById('colIN_PROGRESS'), DONE: document.getElementById('colDONE') };
    Object.values(cols).forEach(c => { if (c) c.innerHTML = ''; });
    const counts = { TODO: 0, IN_PROGRESS: 0, DONE: 0 };

    APP.tasksCache.forEach(t => {
        const st = cols[t.status] ? t.status : 'TODO';
        counts[st]++;
        const pr = (t.priority || 'MEDIUM').toLowerCase();
        const el = document.createElement('div');
        el.className = 'kanban-task';
        el.innerHTML = `
            <div style="display:flex;justify-content:space-between;align-items:center;">
                <span class="badge-chip ${pr}">${esc(t.priority)}</span>
                <span class="badge-chip course">${esc(t.courseTag)}</span>
            </div>
            <strong style="font-size:13.5px;">${esc(t.title)}</strong>
            ${t.dueDate ? `<div class="mono text-muted" style="font-size:11px;"><i class="fa-regular fa-calendar"></i> Due ${esc(t.dueDate)}</div>` : ''}
            <div style="display:flex;gap:6px;flex-wrap:wrap;padding-top:6px;border-top:1px solid var(--border);">
                ${st !== 'TODO' ? `<button class="btn btn-secondary btn-sm" onclick="moveTask(${t.id},'TODO')">← To Do</button>` : ''}
                ${st !== 'IN_PROGRESS' ? `<button class="btn btn-secondary btn-sm" onclick="moveTask(${t.id},'IN_PROGRESS')">Doing</button>` : ''}
                ${st !== 'DONE' ? `<button class="btn btn-success btn-sm" onclick="moveTask(${t.id},'DONE')">Done ✓</button>` : ''}
                <button class="btn btn-danger btn-sm" style="margin-left:auto;" onclick="deleteTask(${t.id})"><i class="fa-solid fa-trash"></i></button>
            </div>`;
        cols[st].appendChild(el);
    });
    setText('cntTODO', counts.TODO); setText('cntIN_PROGRESS', counts.IN_PROGRESS); setText('cntDONE', counts.DONE);
}

async function submitTask(e) {
    e.preventDefault();
    const res = await fetch('/api/tasks', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            title: document.getElementById('tkTitle').value.trim(),
            courseTag: document.getElementById('tkCourse').value.trim() || 'General',
            priority: document.getElementById('tkPriority').value,
            dueDate: document.getElementById('tkDue').value
        })
    });
    if (res.ok) {
        closeModal('taskModal');
        document.getElementById('tkTitle').value = '';
        showToast('Task added to Kanban board!', 'success');
        loadTasks();
    }
}

async function moveTask(id, status) {
    await fetch(`/api/tasks/${id}`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ status }) });
    if (status === 'DONE') showToast('Task completed (+20 XP)!', 'success');
    loadTasks();
}
async function deleteTask(id) {
    await fetch(`/api/tasks/${id}`, { method: 'DELETE' });
    loadTasks();
}

// ==========================================================================
// 7. FOCUS TIMER (POMODORO)
// ==========================================================================
function setTimerMode(mins, mode) {
    pauseTimer();
    APP.timerMode = mode;
    APP.timerTotalSec = mins * 60;
    APP.timerRemainSec = mins * 60;
    setText('timerModeLabel', mode.replace('_',' '));
    updateTimerDisplay();
}

function startTimer() {
    if (APP.timerRunning) return;
    APP.timerRunning = true;
    APP.timerInterval = setInterval(() => {
        if (APP.timerRemainSec > 0) {
            APP.timerRemainSec--;
            updateTimerDisplay();
        } else {
            pauseTimer();
            playChime();
            logCompletedFocus();
        }
    }, 1000);
}
function pauseTimer() { APP.timerRunning = false; if (APP.timerInterval) clearInterval(APP.timerInterval); }
function resetTimer() { pauseTimer(); APP.timerRemainSec = APP.timerTotalSec; updateTimerDisplay(); }

function updateTimerDisplay() {
    const m = String(Math.floor(APP.timerRemainSec / 60)).padStart(2, '0');
    const s = String(APP.timerRemainSec % 60).padStart(2, '0');
    setText('timerDisplay', `${m}:${s}`);
    const ring = document.getElementById('timerRing');
    if (ring) {
        const circ = 2 * Math.PI * 102;
        const pct = APP.timerTotalSec > 0 ? APP.timerRemainSec / APP.timerTotalSec : 1;
        ring.style.strokeDasharray = circ;
        ring.style.strokeDashoffset = circ * (1 - pct);
    }
}

async function logCompletedFocus() {
    const subject = (document.getElementById('focusSubject')?.value || 'Deep Study').trim();
    const mins = Math.max(1, Math.round(APP.timerTotalSec / 60));
    await fetch('/api/focus', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ subject, durationMinutes: mins, mode: APP.timerMode })
    });
    showToast(`Focus session logged (+${mins} XP)!`, 'success');
    loadFocusHistory();
}

async function loadFocusHistory() {
    const res = await fetch('/api/focus');
    if (!res.ok) return;
    const list = await res.json();
    const tb = document.getElementById('focusHistoryBody');
    if (!tb) return;
    tb.innerHTML = list.slice(0, 10).map(f => `<tr>
        <td><strong>${esc(f.subject)}</strong></td>
        <td><span class="badge-chip">${esc(f.mode)}</span></td>
        <td class="mono">${f.durationMinutes} min</td>
        <td class="mono text-muted">${esc((f.completedAt || '').replace('T',' ').substring(0,16))}</td>
    </tr>`).join('') || `<tr><td colspan="4" class="text-muted" style="text-align:center;padding:18px;">Complete a focus session to log your study hours!</td></tr>`;
}

function playChime() {
    try {
        const ctx = new (window.AudioContext || window.webkitAudioContext)();
        const osc = ctx.createOscillator();
        const gain = ctx.createGain();
        osc.frequency.value = 528;
        osc.connect(gain); gain.connect(ctx.destination);
        osc.start(); gain.gain.exponentialRampToValueAtTime(0.0001, ctx.currentTime + 1.2);
        osc.stop(ctx.currentTime + 1.2);
    } catch {}
}

// ==========================================================================
// 8. RESOURCE LIBRARY
// ==========================================================================
async function loadResources() {
    const res = await fetch('/api/resources');
    if (!res.ok) return;
    const list = await res.json();
    const grid = document.getElementById('resourcesGrid');
    if (!list.length) {
        grid.innerHTML = `<div class="empty-state" style="grid-column:1/-1;"><i class="fa-solid fa-book-bookmark"></i><h3>No saved resources yet</h3><p>Bookmark lectures, documentation, and articles for quick access.</p></div>`;
        return;
    }
    grid.innerHTML = list.map(r => `
        <div class="note-card">
            <div style="display:flex;justify-content:space-between;">
                <span class="badge-chip">${esc(r.category)}</span>
                <span class="badge-chip course">${esc(r.courseTag)}</span>
            </div>
            <h4 style="font-size:14px;">${esc(r.title)}</h4>
            <div class="text-muted" style="font-size:12px;">${esc(r.notes || r.url)}</div>
            <div style="display:flex;gap:8px;margin-top:auto;">
                <a href="${escAttr(r.url)}" target="_blank" rel="noopener" class="btn btn-primary btn-sm" style="flex:1;"><i class="fa-solid fa-arrow-up-right-from-square"></i> Open</a>
                <button class="btn btn-danger btn-sm" onclick="deleteResource(${r.id})"><i class="fa-solid fa-trash"></i></button>
            </div>
        </div>`).join('');
}

async function submitResource(e) {
    e.preventDefault();
    const res = await fetch('/api/resources', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            title: document.getElementById('resTitle').value.trim(),
            url: document.getElementById('resUrl').value.trim(),
            courseTag: document.getElementById('resCourse').value.trim() || 'General',
            category: document.getElementById('resCat').value,
            notes: document.getElementById('resNotes').value.trim()
        })
    });
    if (res.ok) {
        document.getElementById('resTitle').value = '';
        document.getElementById('resUrl').value = '';
        document.getElementById('resNotes').value = '';
        showToast('Resource added to library!', 'success');
        loadResources();
    }
}
async function deleteResource(id) {
    await fetch(`/api/resources/${id}`, { method: 'DELETE' });
    loadResources();
}

// ==========================================================================
// 9. ANALYTICS & GPA CALCULATOR
// ==========================================================================
async function loadAnalytics() {
    const res = await fetch('/api/analytics');
    if (!res.ok) return;
    const d = await res.json();
    setText('anFocus', d.totalFocusMinutes + ' min');
    setText('anMastered', `${d.masteredCards}/${d.totalFlashcards}`);
    setText('anTasks', d.taskCompletionRate + '%');
    setText('anQuiz', d.avgQuizPercent + '%');

    if (typeof Chart === 'undefined') return;
    const light = document.documentElement.dataset.theme === 'light';
    const gc = light ? 'rgba(15,23,42,0.08)' : 'rgba(148,163,184,0.12)';
    const tc = light ? '#475569' : '#94a3b8';

    destroyChart('focus');
    APP.charts.focus = new Chart(document.getElementById('focusChart'), {
        type: 'line',
        data: { labels: Object.keys(d.weeklyFocus || {}), datasets: [{ data: Object.values(d.weeklyFocus || {}), borderColor: '#6366f1', backgroundColor: 'rgba(99,102,241,0.18)', fill: true, tension: 0.35, borderWidth: 2.5 }] },
        options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } }, scales: { x: { grid: { color: gc }, ticks: { color: tc } }, y: { beginAtZero: true, grid: { color: gc }, ticks: { color: tc } } } }
    });

    destroyChart('strat');
    const se = Object.entries(d.byStrategy || {});
    APP.charts.strat = new Chart(document.getElementById('strategyChart'), {
        type: 'doughnut',
        data: { labels: se.length ? se.map(e => e[0]) : ['Empty'], datasets: [{ data: se.length ? se.map(e => e[1]) : [1], backgroundColor: ['#6366f1','#06b6d4','#10b981','#f59e0b','#f43f5e','#8b5cf6','#ec4899'], borderWidth: 0 }] },
        options: { responsive: true, maintainAspectRatio: false, cutout: '62%', plugins: { legend: { position: 'bottom', labels: { color: tc, boxWidth: 11 } } } }
    });
}
function destroyChart(k) { if (APP.charts[k]) { APP.charts[k].destroy(); delete APP.charts[k]; } }

function initGpaRows() {
    const c = document.getElementById('gpaRows');
    if (!c || c.children.length) return;
    addGpaRow('Software Construction & Dev', 3, 4.0);
    addGpaRow('Database Systems', 3, 3.7);
    addGpaRow('Data Structures', 4, 3.3);
    calcGpa();
}
function addGpaRow(name = '', cr = 3, gp = 3.7) {
    const div = document.createElement('div');
    div.style.cssText = 'display:grid;grid-template-columns:1fr 90px 110px 40px;gap:8px;margin-bottom:8px;';
    div.innerHTML = `<input class="form-control" placeholder="Course name" value="${escAttr(name)}">
        <input class="form-control mono gpa-cr" type="number" min="1" max="6" value="${cr}" oninput="calcGpa()">
        <select class="form-control gpa-gr" onchange="calcGpa()">
            <option value="4.0" ${gp==4.0?'selected':''}>A (4.0)</option>
            <option value="3.7" ${gp==3.7?'selected':''}>A- (3.7)</option>
            <option value="3.3" ${gp==3.3?'selected':''}>B+ (3.3)</option>
            <option value="3.0" ${gp==3.0?'selected':''}>B (3.0)</option>
            <option value="2.7" ${gp==2.7?'selected':''}>B- (2.7)</option>
            <option value="2.3" ${gp==2.3?'selected':''}>C+ (2.3)</option>
            <option value="2.0" ${gp==2.0?'selected':''}>C (2.0)</option>
            <option value="1.0" ${gp==1.0?'selected':''}>D (1.0)</option>
            <option value="0.0" ${gp==0.0?'selected':''}>F (0.0)</option>
        </select>
        <button class="btn btn-danger btn-sm" onclick="this.parentElement.remove();calcGpa()"><i class="fa-solid fa-xmark"></i></button>`;
    document.getElementById('gpaRows')?.appendChild(div);
    calcGpa();
}
function calcGpa() {
    let pts = 0, creds = 0;
    document.querySelectorAll('#gpaRows > div').forEach(r => {
        const cr = parseFloat(r.querySelector('.gpa-cr')?.value || 0);
        const gr = parseFloat(r.querySelector('.gpa-gr')?.value || 0);
        if (cr > 0) { pts += cr * gr; creds += cr; }
    });
    setText('gpaOutput', creds > 0 ? (pts / creds).toFixed(2) : '0.00');
    setText('gpaCredits', `${creds} credit hrs`);
}

// ==========================================================================
// 10. PROFILE & SYSTEM ARCHITECTURE CONSOLE
// ==========================================================================
async function saveProfile(e) {
    e.preventDefault();
    const res = await fetch('/api/profile', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            displayName: document.getElementById('profName').value.trim(),
            email: document.getElementById('profEmail').value.trim(),
            university: document.getElementById('profUni').value.trim(),
            major: document.getElementById('profMajor').value.trim(),
            dailyGoalMinutes: document.getElementById('profGoal').value,
            themePreference: document.getElementById('profTheme').value
        })
    });
    const d = await res.json();
    if (res.ok) {
        applyTheme(d.themePreference, false);
        setText('topbarUserName', d.displayName);
        setText('topbarAvatar', d.avatarInitials);
        showToast('Profile & preferences saved!', 'success');
    }
}

async function loadSystemStatus() {
    const res = await fetch('/api/system/status');
    if (!res.ok) return;
    const s = await res.json();
    setText('sysJava', 'Java ' + s.javaVersion);
    setText('sysUptime', s.uptime);
    setText('sysThreads', `${s.activeThreads} active threads • ${s.cpuCores} cores`);
    setText('sysHeapText', `${s.heapUsedMb} MB / ${s.heapMaxMb} MB (${s.heapPercent}%)`);
    document.getElementById('sysHeapBar').style.width = Math.min(100, s.heapPercent) + '%';
    setText('sysUsers', s.totalUsers);
    setText('sysNotes', s.totalNotes);
    setText('sysTasks', s.totalTasks);
    setText('sysCards', s.totalFlashcards);
    const list = document.getElementById('sysStrategies');
    if (list) {
        list.innerHTML = (s.strategies || []).map(st =>
            `<span class="badge-chip course"><i class="fa-solid fa-cube"></i> ${esc(st.name)} (${esc(st.className)})</span>`
        ).join('');
    }
}

function setText(id, v) { const el = document.getElementById(id); if (el) el.textContent = v; }
function esc(s) { return String(s ?? '').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;'); }
function escAttr(s) { return String(s ?? '').replace(/"/g,'&quot;').replace(/'/g,'&#039;'); }
