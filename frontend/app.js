// State Management
const API_BASE = 'http://localhost:8080/api';
let questions = [];
let currentQuestionIndex = 0;
let userAnswers = [];
let studentData = JSON.parse(localStorage.getItem('studentData'));

// Determine Context
document.addEventListener('DOMContentLoaded', () => {
    const path = window.location.pathname;
    
    if (path.includes('index.html') || path.endsWith('/')) {
        initLogin();
    } else if (path.includes('exam.html')) {
        if (!studentData) { window.location.href = 'index.html'; return; }
        initExam();
    } else if (path.includes('result.html')) {
        if (!studentData) { window.location.href = 'index.html'; return; }
        initResult();
    }
});

// 1. Login Logic
function initLogin() {
    const loginForm = document.getElementById('loginForm');
    const loginError = document.getElementById('loginError');

    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const studentId = document.getElementById('studentId').value;
        const studentName = document.getElementById('studentName').value;

        try {
            const btn = loginForm.querySelector('button');
            btn.innerHTML = 'Connecting...';
            btn.disabled = true;

            const req = await fetch(`${API_BASE}/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ id: studentId, name: studentName })
            });
            const res = await req.json();
            
            if (res.success) {
                localStorage.setItem('studentData', JSON.stringify(res.student));
                window.location.href = 'exam.html';
            } else {
                throw new Error("Login failed");
            }
        } catch (err) {
            console.error(err);
            loginError.classList.remove('hidden');
            const btn = loginForm.querySelector('button');
            btn.innerHTML = 'Start Exam';
            btn.disabled = false;
        }
    });
}

// 2. Exam Logic
async function initExam() {
    document.getElementById('displayId').innerText = studentData.id;
    document.getElementById('displayName').innerText = studentData.name;

    setupNavigation();
    startTimer();

    try {
        const req = await fetch(`${API_BASE}/questions`);
        questions = await req.json();

        // Initialize user answers array with -1
        userAnswers = new Array(questions.length).fill(-1);
        
        document.getElementById('loading').classList.add('hidden');
        document.getElementById('questionWrapper').classList.remove('hidden');
        
        loadQuestion(0);
    } catch (err) {
        console.error("Failed to fetch questions:", err);
        alert("Failed to fetch questions. Ensure backend is running.");
    }
}

function loadQuestion(index) {
    if (index < 0 || index >= questions.length) return;
    currentQuestionIndex = index;
    const q = questions[index];

    // Tracker & Progress
    document.getElementById('questionTracker').innerText = `Question ${index + 1} of ${questions.length}`;
    document.getElementById('progressIndicator').style.width = `${((index + 1) / questions.length) * 100}%`;

    // Question Text
    document.getElementById('questionText').innerText = q.text;

    // Options
    const optionsContainer = document.getElementById('optionsContainer');
    optionsContainer.innerHTML = '';
    q.options.forEach((optText, i) => {
        const div = document.createElement('div');
        div.className = `option ${userAnswers[index] === i ? 'selected' : ''}`;
        div.innerText = optText;
        div.onclick = () => selectOption(i, div);
        optionsContainer.appendChild(div);
    });

    // Buttons
    document.getElementById('prevBtn').disabled = (index === 0);
    
    // Toggle Next vs Submit button
    if (index === questions.length - 1) {
        document.getElementById('nextBtn').classList.add('hidden');
        document.getElementById('submitBtn').classList.remove('hidden');
    } else {
        document.getElementById('nextBtn').classList.remove('hidden');
        document.getElementById('submitBtn').classList.add('hidden');
    }
}

function selectOption(optIndex, element) {
    userAnswers[currentQuestionIndex] = optIndex;
    
    // Update UI
    const options = document.querySelectorAll('.option');
    options.forEach(opt => opt.classList.remove('selected'));
    element.classList.add('selected');
}

function setupNavigation() {
    document.getElementById('prevBtn').onclick = () => loadQuestion(currentQuestionIndex - 1);
    document.getElementById('nextBtn').onclick = () => loadQuestion(currentQuestionIndex + 1);
    document.getElementById('submitBtn').onclick = () => submitExam();
}

let timerInterval;
function startTimer() {
    let timeLeft = 15 * 60; // 15 mins
    const timerDisplay = document.getElementById('timer');
    
    timerInterval = setInterval(() => {
        timeLeft--;
        const m = Math.floor(timeLeft / 60).toString().padStart(2, '0');
        const s = (timeLeft % 60).toString().padStart(2, '0');
        timerDisplay.innerText = `Time Left: ${m}:${s}`;
        
        if (timeLeft <= 0) {
            clearInterval(timerInterval);
            alert("Time is up! Auto-submitting the exam.");
            submitExam();
        }
    }, 1000);
}

async function submitExam() {
    // Show loading on button
    const btn = document.getElementById('submitBtn');
    btn.innerText = "Submitting...";
    btn.disabled = true;
    clearInterval(timerInterval);

    try {
        const req = await fetch(`${API_BASE}/submit`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                studentId: studentData.id,
                answers: userAnswers
            })
        });
        const res = await req.json();
        
        if (res.success) {
            localStorage.setItem('examResult', JSON.stringify(res));
            window.location.href = 'result.html';
        }
    } catch(err) {
        alert("Failed to submit exam!");
        btn.innerText = "Submit Exam";
        btn.disabled = false;
    }
}

// 3. Result Logic
function initResult() {
    const result = JSON.parse(localStorage.getItem('examResult'));
    if (!result) { window.location.href = 'index.html'; return; }

    document.getElementById('studentNameDisplay').innerText = studentData.name;
    document.getElementById('scoreFraction').innerText = `${result.score} / ${result.total}`;
    
    // Animate score percent
    const targetPercent = result.percentage;
    let curr = 0;
    const scoreVal = document.getElementById('scoreValue');
    const circle = document.querySelector('.score-circle');
    
    const interval = setInterval(() => {
        if(curr >= targetPercent) {
            clearInterval(interval);
            scoreVal.innerText = targetPercent.toFixed(0);
            circle.style.setProperty('--score-deg', `${targetPercent * 3.6}`);
            
            // Trigger Confetti if passed (> 50%)
            if (targetPercent >= 50 && typeof confetti !== 'undefined') {
                confetti({
                    particleCount: 100,
                    spread: 70,
                    origin: { y: 0.6 }
                });
            }
        } else {
            curr += 1;
            scoreVal.innerText = curr;
            circle.style.setProperty('--score-deg', `${curr * 3.6}`);
        }
    }, 20);

    const statusObj = document.getElementById('passStatus');
    if (targetPercent >= 50) {
        statusObj.innerText = "PASSED";
        statusObj.style.color = "var(--success)";
    } else {
        statusObj.innerText = "FAILED";
        statusObj.style.color = "var(--danger)";
    }
}
