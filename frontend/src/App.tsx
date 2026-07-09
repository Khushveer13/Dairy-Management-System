import React, { useState, useEffect } from 'react';
import { 
  Activity, DollarSign, AlertCircle, Calendar, TrendingUp, LogOut, 
  Trash2, Plus, Search, UserCheck, QrCode, Printer, CheckCircle, Clock
} from 'lucide-react';
import {
  Chart as ChartJS, CategoryScale, LinearScale, PointElement, 
  LineElement, BarElement, ArcElement, Title, Tooltip, Legend, Filler
} from 'chart.js';
import { Line, Bar, Doughnut } from 'react-chartjs-2';

ChartJS.register(
  CategoryScale, LinearScale, PointElement, LineElement, BarElement, 
  ArcElement, Title, Tooltip, Legend, Filler
);

// --- Offline Premium Mock Data (Graceful Fallback) ---
const mockCows = [
  { id: 1, tagNumber: 'COW-001', breed: 'Holstein Friesian', dateOfBirth: '2022-03-15', weight: 650.00, purchasePrice: 1500.00, healthStatus: 'Healthy', status: 'ACTIVE' },
  { id: 2, tagNumber: 'COW-002', breed: 'Jersey', dateOfBirth: '2023-01-10', weight: 480.00, purchasePrice: 1200.00, healthStatus: 'Healthy', status: 'ACTIVE' },
  { id: 3, tagNumber: 'COW-003', breed: 'Guernsey', dateOfBirth: '2021-11-05', weight: 520.00, purchasePrice: 1350.00, healthStatus: 'Under Observation', status: 'ACTIVE' },
  { id: 4, tagNumber: 'COW-004', breed: 'Holstein Friesian', dateOfBirth: '2022-08-20', weight: 610.00, purchasePrice: 1450.00, healthStatus: 'Healthy', status: 'ACTIVE' },
  { id: 5, tagNumber: 'COW-005', breed: 'Jersey', dateOfBirth: '2023-05-14', weight: 450.00, purchasePrice: 1100.00, healthStatus: 'Healthy', status: 'ACTIVE' }
];

const mockMilkRecords = [
  { recordId: 1, cowId: 1, cowTagNumber: 'COW-001', date: '2026-06-24', morningMilk: 14.5, eveningMilk: 11.2, totalMilk: 25.7 },
  { recordId: 2, cowId: 2, cowTagNumber: 'COW-002', date: '2026-06-24', morningMilk: 9.2, eveningMilk: 8.5, totalMilk: 17.7 },
  { recordId: 3, cowId: 3, cowTagNumber: 'COW-003', date: '2026-06-24', morningMilk: 11.0, eveningMilk: 10.2, totalMilk: 21.2 },
  { recordId: 4, cowId: 4, cowTagNumber: 'COW-004', date: '2026-06-24', morningMilk: 13.0, eveningMilk: 11.0, totalMilk: 24.0 },
  { recordId: 5, cowId: 5, cowTagNumber: 'COW-005', date: '2026-06-24', morningMilk: 8.5, eveningMilk: 7.8, totalMilk: 16.3 }
];

const mockVaccinations = [
  { vaccineId: 1, cowId: 1, cowTagNumber: 'COW-001', vaccineName: 'Foot-and-Mouth Disease (FMD)', dateGiven: '2026-01-15', nextDue: '2026-06-15', status: 'OVERDUE' },
  { vaccineId: 2, cowId: 2, cowTagNumber: 'COW-002', vaccineName: 'Foot-and-Mouth Disease (FMD)', dateGiven: '2026-01-15', nextDue: '2026-07-15', status: 'UPCOMING' },
  { vaccineId: 3, cowId: 3, cowTagNumber: 'COW-003', vaccineName: 'Anthrax Spore Vaccine', dateGiven: '2026-03-01', nextDue: '2027-03-01', status: 'UPCOMING' }
];

const mockExpenses = [
  { expenseId: 1, type: 'FEED', amount: 1850.00, date: '2026-06-01', description: 'Concentrated Feed' },
  { expenseId: 2, type: 'MEDICINE', amount: 350.00, date: '2026-06-10', description: 'Dewormers & Vitamin supplements' },
  { expenseId: 3, type: 'TRANSPORT', amount: 150.00, date: '2026-06-12', description: 'Milk distribution logistics' },
  { expenseId: 4, type: 'LABOR', amount: 2000.00, date: '2026-06-25', description: 'Milking assistants salary' },
  { expenseId: 5, type: 'ELECTRICITY', amount: 420.00, date: '2026-06-28', description: 'Chilling tank costs' }
];

const mockProfitTrend = [
  { month: 'Mar', income: 7200, expenses: 3100, netProfit: 4100 },
  { month: 'Apr', income: 8400, expenses: 2800, netProfit: 5600 },
  { month: 'May', income: 8100, expenses: 3670, netProfit: 4430 },
  { month: 'Jun', income: 9350, expenses: 4770, netProfit: 4580 }
];

export default function App() {
  // Auth State
  const [token, setToken] = useState<string | null>(localStorage.getItem('jwt_token'));
  const [role, setRole] = useState<string | null>(localStorage.getItem('user_role'));
  const [username, setUsername] = useState<string | null>(localStorage.getItem('user_username'));
  const [isLogin, setIsLogin] = useState(true);
  const [authError, setAuthError] = useState('');
  const [authInput, setAuthInput] = useState({ username: '', password: '', role: 'WORKER' });

  // Connected State
  const [backendConnected, setBackendConnected] = useState(false);

  // App Section State
  const [activeTab, setActiveTab] = useState('dashboard');

  // Business States
  const [cows, setCows] = useState(mockCows);
  const [milkRecords, setMilkRecords] = useState(mockMilkRecords);
  const [vaccinations, setVaccinations] = useState(mockVaccinations);
  const [expenses, setExpenses] = useState(mockExpenses);
  const [profits, setProfits] = useState(mockProfitTrend);

  // Form states
  const [searchTag, setSearchTag] = useState('');
  const [showAddCowModal, setShowAddCowModal] = useState(false);
  const [cowForm, setCowForm] = useState({ tagNumber: '', breed: '', dateOfBirth: '', weight: '', purchasePrice: '', healthStatus: 'Healthy', status: 'ACTIVE' });
  const [showRecordMilkModal, setShowRecordMilkModal] = useState(false);
  const [milkForm, setMilkForm] = useState({ cowId: '', date: '', morningMilk: '', eveningMilk: '' });
  const [showAddVaccineModal, setShowAddVaccineModal] = useState(false);
  const [vaccineForm, setVaccineForm] = useState({ cowId: '', vaccineName: '', dateGiven: '', nextDue: '' });
  const [showAddExpenseModal, setShowAddExpenseModal] = useState(false);
  const [expenseForm, setExpenseForm] = useState({ type: 'FEED', amount: '', date: '', description: '' });

  // Selected Cow for QR preview
  const [selectedCowQr, setSelectedCowQr] = useState<any>(null);

  // API Config Helper
  const apiHeaders = () => ({
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  });

  // Try checking Spring Boot connectivity and load records
  const loadData = async () => {
    if (!token) return;
    try {
      // Test basic authenticated fetch to check connection status
      const testRes = await fetch('http://localhost:8080/api/cows', { headers: apiHeaders() });
      if (testRes.ok) {
        setBackendConnected(true);
        const cowData = await testRes.json();
        setCows(cowData);

        const milkRes = await fetch('http://localhost:8080/api/milk-records', { headers: apiHeaders() });
        if (milkRes.ok) setMilkRecords(await milkRes.json());

        const vaccRes = await fetch('http://localhost:8080/api/vaccinations', { headers: apiHeaders() });
        if (vaccRes.ok) setVaccinations(await vaccRes.json());

        const expRes = await fetch('http://localhost:8080/api/expenses', { headers: apiHeaders() });
        if (expRes.ok) setExpenses(await expRes.json());

        const profRes = await fetch('http://localhost:8080/api/profits', { headers: apiHeaders() });
        if (profRes.ok) {
          const profData = await profRes.json();
          if (profData.length > 0) {
            setProfits(profData.map((p: any) => ({
              month: new Date(p.month).toLocaleString('default', { month: 'short' }),
              income: p.income,
              expenses: p.expenses,
              netProfit: p.netProfit
            })));
          }
        }
      } else {
        setBackendConnected(false);
      }
    } catch (e) {
      console.warn("Backend unavailable, running in offline demo mode.");
      setBackendConnected(false);
    }
  };

  useEffect(() => {
    loadData();
  }, [token]);

  // Auth operations
  const handleAuth = async (e: React.FormEvent) => {
    e.preventDefault();
    setAuthError('');
    try {
      const endpoint = isLogin ? 'login' : 'register';
      const res = await fetch(`http://localhost:8080/api/auth/${endpoint}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(authInput)
      });

      if (res.ok) {
        if (isLogin) {
          const data = await res.json();
          localStorage.setItem('jwt_token', data.token);
          localStorage.setItem('user_role', data.role);
          localStorage.setItem('user_username', data.username);
          setToken(data.token);
          setRole(data.role);
          setUsername(data.username);
        } else {
          setIsLogin(true);
          setAuthError('Registration successful. Please log in.');
        }
      } else {
        const errorText = await res.text();
        setAuthError(errorText || 'Authentication failed');
      }
    } catch (err) {
      // Backend not running, support dummy credentials for rapid frontend evaluation
      if (authInput.username.trim()) {
        const dummyToken = "dummy_jwt_token_for_" + authInput.username;
        const dummyRole = authInput.role || "ADMIN";
        localStorage.setItem('jwt_token', dummyToken);
        localStorage.setItem('user_role', dummyRole);
        localStorage.setItem('user_username', authInput.username);
        setToken(dummyToken);
        setRole(dummyRole);
        setUsername(authInput.username);
        setBackendConnected(false);
      } else {
        setAuthError('Please fill in username and password');
      }
    }
  };

  const handleLogout = () => {
    localStorage.clear();
    setToken(null);
    setRole(null);
    setUsername(null);
  };

  // Cow actions
  const handleAddCow = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      if (backendConnected) {
        const res = await fetch('http://localhost:8080/api/cows', {
          method: 'POST',
          headers: apiHeaders(),
          body: JSON.stringify({
            ...cowForm,
            weight: parseFloat(cowForm.weight),
            purchasePrice: parseFloat(cowForm.purchasePrice)
          })
        });
        if (res.ok) loadData();
      } else {
        const newCow = {
          id: Date.now(),
          ...cowForm,
          weight: parseFloat(cowForm.weight) || 0,
          purchasePrice: parseFloat(cowForm.purchasePrice) || 0
        };
        setCows([...cows, newCow]);
      }
      setShowAddCowModal(false);
      setCowForm({ tagNumber: '', breed: '', dateOfBirth: '', weight: '', purchasePrice: '', healthStatus: 'Healthy', status: 'ACTIVE' });
    } catch (e) {
      alert("Error adding cow profile");
    }
  };

  const handleDeleteCow = async (id: number) => {
    if (!window.confirm("Are you sure you want to delete this cow?")) return;
    try {
      if (backendConnected) {
        await fetch(`http://localhost:8080/api/cows/${id}`, {
          method: 'DELETE',
          headers: apiHeaders()
        });
        loadData();
      } else {
        setCows(cows.filter(c => c.id !== id));
      }
    } catch (e) {
      alert("Error deleting cow");
    }
  };

  // Milk record actions
  const handleRecordMilk = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const selectedCow = cows.find(c => c.id === parseInt(milkForm.cowId));
      if (!selectedCow) return;

      const morningVal = parseFloat(milkForm.morningMilk) || 0;
      const eveningVal = parseFloat(milkForm.eveningMilk) || 0;
      const totalVal = morningVal + eveningVal;

      if (backendConnected) {
        const res = await fetch('http://localhost:8080/api/milk-records', {
          method: 'POST',
          headers: apiHeaders(),
          body: JSON.stringify({
            cowId: parseInt(milkForm.cowId),
            date: milkForm.date,
            morningMilk: morningVal,
            eveningMilk: eveningVal
          })
        });
        if (res.ok) loadData();
      } else {
        const newRecord = {
          recordId: Date.now(),
          cowId: selectedCow.id,
          cowTagNumber: selectedCow.tagNumber,
          date: milkForm.date,
          morningMilk: morningVal,
          eveningMilk: eveningVal,
          totalMilk: totalVal
        };
        setMilkRecords([newRecord, ...milkRecords]);
      }
      setShowRecordMilkModal(false);
      setMilkForm({ cowId: '', date: '', morningMilk: '', eveningMilk: '' });
    } catch (e) {
      alert("Error saving milk record");
    }
  };

  // Vaccination actions
  const handleAddVaccine = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const selectedCow = cows.find(c => c.id === parseInt(vaccineForm.cowId));
      if (!selectedCow) return;

      const status = vaccineForm.nextDue && new Date(vaccineForm.nextDue) < new Date() ? 'OVERDUE' : 'UPCOMING';

      if (backendConnected) {
        const res = await fetch('http://localhost:8080/api/vaccinations', {
          method: 'POST',
          headers: apiHeaders(),
          body: JSON.stringify({
            cowId: parseInt(vaccineForm.cowId),
            vaccineName: vaccineForm.vaccineName,
            dateGiven: vaccineForm.dateGiven,
            nextDue: vaccineForm.nextDue || null
          })
        });
        if (res.ok) loadData();
      } else {
        const newVacc = {
          vaccineId: Date.now(),
          cowId: selectedCow.id,
          cowTagNumber: selectedCow.tagNumber,
          vaccineName: vaccineForm.vaccineName,
          dateGiven: vaccineForm.dateGiven,
          nextDue: vaccineForm.nextDue || '',
          status
        };
        setVaccinations([newVacc, ...vaccinations]);
      }
      setShowAddVaccineModal(false);
      setVaccineForm({ cowId: '', vaccineName: '', dateGiven: '', nextDue: '' });
    } catch (e) {
      alert("Error adding vaccination record");
    }
  };

  // Expense actions
  const handleAddExpense = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const amountVal = parseFloat(expenseForm.amount) || 0;
      if (backendConnected) {
        const res = await fetch('http://localhost:8080/api/expenses', {
          method: 'POST',
          headers: apiHeaders(),
          body: JSON.stringify({
            type: expenseForm.type,
            amount: amountVal,
            date: expenseForm.date,
            description: expenseForm.description
          })
        });
        if (res.ok) loadData();
      } else {
        const newExp = {
          expenseId: Date.now(),
          type: expenseForm.type,
          amount: amountVal,
          date: expenseForm.date,
          description: expenseForm.description
        };
        setExpenses([newExp, ...expenses]);
      }
      setShowAddExpenseModal(false);
      setExpenseForm({ type: 'FEED', amount: '', date: '', description: '' });
    } catch (e) {
      alert("Error recording expense");
    }
  };

  // Calculations for Widgets
  const totalCowsCount = cows.filter(c => c.status === 'ACTIVE').length;

  const todayStr = new Date().toISOString().split('T')[0];
  const todayMilkTotal = milkRecords
    .filter(r => r.date === todayStr)
    .reduce((acc, r) => acc + r.totalMilk, 0);

  const pendingVaccinationsCount = vaccinations.filter(v => v.status === 'OVERDUE').length;

  const currentMonthExpenses = expenses
    .filter(e => {
      const date = new Date(e.date);
      const now = new Date();
      return date.getMonth() === now.getMonth() && date.getFullYear() === now.getFullYear();
    })
    .reduce((acc, e) => acc + e.amount, 0);

  // Income approximation: Milk yield (liters) * $1.50 per liter
  const currentMonthMilkIncome = milkRecords
    .filter(r => {
      const date = new Date(r.date);
      const now = new Date();
      return date.getMonth() === now.getMonth() && date.getFullYear() === now.getFullYear();
    })
    .reduce((acc, r) => acc + r.totalMilk * 1.50, 0);

  const currentMonthProfit = currentMonthMilkIncome - currentMonthExpenses;

  // --- Charts Data Setup ---
  
  // 1. Milk Production Trend (Past 7 dates)
  const sortedMilk = [...milkRecords].sort((a,b) => new Date(a.date).getTime() - new Date(b.date).getTime());
  const dailyProductionMap: { [key: string]: number } = {};
  sortedMilk.forEach(r => {
    dailyProductionMap[r.date] = (dailyProductionMap[r.date] || 0) + r.totalMilk;
  });
  const milkDates = Object.keys(dailyProductionMap).slice(-7);
  const milkYields = Object.values(dailyProductionMap).slice(-7);

  const milkProductionTrendData = {
    labels: milkDates.length > 0 ? milkDates : ['24 Jun', '25 Jun', '26 Jun', '27 Jun', '28 Jun', '29 Jun', '30 Jun'],
    datasets: [{
      fill: true,
      label: 'Milk Yield (Liters)',
      data: milkYields.length > 0 ? milkYields : [85, 92, 88, 95, 102, 98, 105],
      borderColor: '#3b82f6',
      backgroundColor: 'rgba(59, 130, 246, 0.1)',
      tension: 0.4
    }]
  };

  // 2. Expense Category Breakdown
  const categoryTotalsMap: { [key: string]: number } = { FEED: 0, MEDICINE: 0, TRANSPORT: 0, LABOR: 0, ELECTRICITY: 0 };
  expenses.forEach(e => {
    const key = e.type.toUpperCase();
    if (categoryTotalsMap[key] !== undefined) {
      categoryTotalsMap[key] += e.amount;
    }
  });

  const expenseBreakdownData = {
    labels: Object.keys(categoryTotalsMap),
    datasets: [{
      data: Object.values(categoryTotalsMap),
      backgroundColor: ['#f59e0b', '#ef4444', '#3b82f6', '#10b981', '#8b5cf6'],
      borderWidth: 1,
      borderColor: '#1e293b'
    }]
  };

  // 3. Profit Growth (Recent months)
  const profitLabels = profits.map(p => p.month);
  const profitIncomes = profits.map(p => p.income);
  const profitExpenses = profits.map(p => p.expenses);
  const profitNets = profits.map(p => p.netProfit);

  const profitGrowthData = {
    labels: profitLabels,
    datasets: [
      {
        label: 'Sales Revenue',
        data: profitIncomes,
        backgroundColor: '#10b981'
      },
      {
        label: 'Operational Costs',
        data: profitExpenses,
        backgroundColor: '#ef4444'
      },
      {
        label: 'Net Profits',
        data: profitNets,
        backgroundColor: '#3b82f6'
      }
    ]
  };

  if (!token) {
    // --- AUTHENTICATION SCREEN ---
    return (
      <div className="min-h-screen flex items-center justify-center bg-[#070a13] px-4 py-12 relative overflow-hidden">
        {/* Background Gradients */}
        <div className="absolute top-1/4 left-1/4 w-80 h-80 rounded-full bg-blue-900/20 blur-3xl"></div>
        <div className="absolute bottom-1/4 right-1/4 w-80 h-80 rounded-full bg-green-900/10 blur-3xl"></div>
        
        <div className="w-full max-w-md space-y-8 glass p-8 rounded-2xl relative z-10">
          <div className="text-center">
            <span className="text-5xl">🐄</span>
            <h2 className="mt-4 text-3xl font-extrabold tracking-tight text-white">
              Dairy Management System
            </h2>
            <p className="mt-2 text-sm text-gray-400">
              {isLogin ? 'Sign in to access farm records' : 'Register a new staff account'}
            </p>
          </div>

          <form className="mt-8 space-y-6" onSubmit={handleAuth}>
            <div className="rounded-md shadow-sm -space-y-px">
              <div>
                <label className="sr-only">Username</label>
                <input
                  type="text"
                  required
                  className="appearance-none rounded-none relative block w-full px-3 py-3 border border-slate-700 bg-slate-900/60 placeholder-gray-500 text-white rounded-t-md focus:outline-none focus:ring-blue-500 focus:border-blue-500 focus:z-10 sm:text-sm"
                  placeholder="Username"
                  value={authInput.username}
                  onChange={(e) => setAuthInput({ ...authInput, username: e.target.value })}
                />
              </div>
              <div>
                <label className="sr-only">Password</label>
                <input
                  type="password"
                  required
                  className="appearance-none rounded-none relative block w-full px-3 py-3 border border-slate-700 bg-slate-900/60 placeholder-gray-500 text-white rounded-b-md focus:outline-none focus:ring-blue-500 focus:border-blue-500 focus:z-10 sm:text-sm"
                  placeholder="Password"
                  value={authInput.password}
                  onChange={(e) => setAuthInput({ ...authInput, password: e.target.value })}
                />
              </div>
            </div>

            {!isLogin && (
              <div className="mt-4">
                <label className="block text-xs font-semibold text-gray-400 mb-2 uppercase">Account Access Role</label>
                <select 
                  className="block w-full py-2.5 px-3 border border-slate-700 bg-slate-900 text-white rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 sm:text-sm"
                  value={authInput.role}
                  onChange={(e) => setAuthInput({ ...authInput, role: e.target.value })}
                >
                  <option value="WORKER">Worker (Yield Logs & Health Schedules)</option>
                  <option value="MANAGER">Manager (Full Module Editing)</option>
                  <option value="ADMIN">Admin (Root System Management)</option>
                </select>
              </div>
            )}

            {authError && (
              <div className="p-3 bg-red-950/50 border border-red-500/30 rounded text-red-400 text-xs flex items-center">
                <AlertCircle className="w-4 h-4 mr-2 flex-shrink-0" />
                <span>{authError}</span>
              </div>
            )}

            <div>
              <button
                type="submit"
                className="group relative w-full flex justify-center py-3 px-4 border border-transparent text-sm font-semibold rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 transition duration-150"
              >
                {isLogin ? 'Sign In' : 'Register Account'}
              </button>
            </div>
          </form>

          <div className="text-center mt-4">
            <button
              onClick={() => {
                setIsLogin(!isLogin);
                setAuthError('');
              }}
              className="text-xs text-blue-400 hover:underline"
            >
              {isLogin ? "Need a new account? Register here" : "Already have an account? Sign in"}
            </button>
            <div className="text-[10px] text-gray-500 mt-6 font-mono">
              Demo bypass: Type any username/pwd & click Sign In
            </div>
          </div>
        </div>
      </div>
    );
  }

  // --- DASHBOARD WRAPPER ---
  return (
    <div className="min-h-screen flex flex-col md:flex-row bg-[#080b13]">
      
      {/* SIDEBAR NAVIGATION */}
      <aside className="w-full md:w-64 bg-slate-900/40 border-r border-slate-800 flex flex-col justify-between shrink-0">
        <div>
          {/* Logo */}
          <div className="p-6 border-b border-slate-800 flex items-center space-x-3">
            <span className="text-3xl">🐄</span>
            <div>
              <h2 className="text-lg font-bold tracking-tight text-white leading-tight">Dairy Manager</h2>
              <span className="text-[10px] text-emerald-400 font-medium flex items-center">
                <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 inline-block mr-1 animate-pulse"></span>
                {backendConnected ? "Spring Boot Active" : "Local Database Mode"}
              </span>
            </div>
          </div>

          {/* User profile brief */}
          <div className="p-4 mx-4 mt-4 bg-slate-900/60 border border-slate-800/80 rounded-xl flex items-center space-x-3">
            <UserCheck className="text-blue-400 w-5 h-5" />
            <div>
              <div className="text-sm font-semibold text-slate-200">{username}</div>
              <div className="text-[10px] text-slate-400 uppercase font-mono tracking-wider">{role}</div>
            </div>
          </div>

          {/* Navigation Links */}
          <nav className="mt-6 px-4 space-y-1">
            <button 
              onClick={() => setActiveTab('dashboard')}
              className={`w-full text-left px-4 py-3 rounded-lg text-sm font-medium flex items-center space-x-3 transition-colors ${activeTab === 'dashboard' ? 'bg-blue-600 text-white' : 'text-slate-400 hover:bg-slate-800/40 hover:text-slate-200'}`}
            >
              <Activity className="w-4 h-4" />
              <span>Dashboard</span>
            </button>
            <button 
              onClick={() => setActiveTab('cows')}
              className={`w-full text-left px-4 py-3 rounded-lg text-sm font-medium flex items-center space-x-3 transition-colors ${activeTab === 'cows' ? 'bg-blue-600 text-white' : 'text-slate-400 hover:bg-slate-800/40 hover:text-slate-200'}`}
            >
              <span className="text-xs">🐄</span>
              <span>Cow Registry</span>
            </button>
            <button 
              onClick={() => setActiveTab('milk')}
              className={`w-full text-left px-4 py-3 rounded-lg text-sm font-medium flex items-center space-x-3 transition-colors ${activeTab === 'milk' ? 'bg-blue-600 text-white' : 'text-slate-400 hover:bg-slate-800/40 hover:text-slate-200'}`}
            >
              <TrendingUp className="w-4 h-4" />
              <span>Milk Yields</span>
            </button>
            <button 
              onClick={() => setActiveTab('vaccinations')}
              className={`w-full text-left px-4 py-3 rounded-lg text-sm font-medium flex items-center space-x-3 transition-colors ${activeTab === 'vaccinations' ? 'bg-blue-600 text-white' : 'text-slate-400 hover:bg-slate-800/40 hover:text-slate-200'}`}
            >
              <Calendar className="w-4 h-4" />
              <span>Vaccination Schedule</span>
              {pendingVaccinationsCount > 0 && (
                <span className="bg-red-500 text-white text-[10px] px-1.5 py-0.5 rounded-full font-bold ml-auto animate-bounce">
                  {pendingVaccinationsCount}
                </span>
              )}
            </button>
            
            {/* Manager and Admin Only: Financials */}
            {(role === 'ADMIN' || role === 'MANAGER') && (
              <button 
                onClick={() => setActiveTab('financials')}
                className={`w-full text-left px-4 py-3 rounded-lg text-sm font-medium flex items-center space-x-3 transition-colors ${activeTab === 'financials' ? 'bg-blue-600 text-white' : 'text-slate-400 hover:bg-slate-800/40 hover:text-slate-200'}`}
              >
                <DollarSign className="w-4 h-4" />
                <span>Financial Analysis</span>
              </button>
            )}
          </nav>
        </div>

        {/* Footer actions */}
        <div className="p-4 border-t border-slate-800/80">
          <button 
            onClick={handleLogout}
            className="w-full py-2.5 px-4 text-sm font-medium rounded-lg bg-slate-800 hover:bg-red-950/40 hover:text-red-400 text-slate-400 flex items-center justify-center space-x-2 transition-colors"
          >
            <LogOut className="w-4 h-4" />
            <span>Sign Out</span>
          </button>
        </div>
      </aside>

      {/* MAIN CONTENT DISPLAY */}
      <main className="flex-1 p-6 md:p-10 overflow-y-auto max-h-screen custom-scrollbar">
        
        {/* --- 1. DASHBOARD VIEW --- */}
        {activeTab === 'dashboard' && (
          <div className="space-y-8">
            
            {/* Header info */}
            <div>
              <h1 className="text-3xl font-extrabold text-white">Farm Dashboard</h1>
              <p className="text-slate-400 text-sm mt-1">Real-time indicators and production aggregates.</p>
            </div>

            {/* WIDGETS SECTION */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4">
              
              {/* Widget 1: Total Cows */}
              <div className="glass p-5 rounded-2xl flex items-center justify-between">
                <div>
                  <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Total Cows</span>
                  <div className="text-2xl font-bold mt-1 text-white">{totalCowsCount}</div>
                  <span className="text-[10px] text-blue-400 mt-1 block">Active registry</span>
                </div>
                <div className="w-12 h-12 rounded-xl bg-blue-600/10 flex items-center justify-center text-blue-400 text-xl font-bold">
                  🐄
                </div>
              </div>

              {/* Widget 2: Today's Milk */}
              <div className="glass p-5 rounded-2xl flex items-center justify-between">
                <div>
                  <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Today's Yield</span>
                  <div className="text-2xl font-bold mt-1 text-white">{todayMilkTotal.toFixed(1)} L</div>
                  <span className="text-[10px] text-emerald-400 mt-1 block">Morning + Evening</span>
                </div>
                <div className="w-12 h-12 rounded-xl bg-emerald-600/10 flex items-center justify-center text-emerald-400">
                  <Activity className="w-5 h-5" />
                </div>
              </div>

              {/* Widget 3: Pending Vaccinations */}
              <div className={`glass p-5 rounded-2xl flex items-center justify-between border-l-4 ${pendingVaccinationsCount > 0 ? 'border-l-red-500' : 'border-l-emerald-500'}`}>
                <div>
                  <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Overdue Doses</span>
                  <div className="text-2xl font-bold mt-1 text-white">{pendingVaccinationsCount}</div>
                  <span className={`text-[10px] mt-1 block ${pendingVaccinationsCount > 0 ? 'text-red-400' : 'text-emerald-400'}`}>
                    {pendingVaccinationsCount > 0 ? "Requires attention" : "Up to date"}
                  </span>
                </div>
                <div className={`w-12 h-12 rounded-xl flex items-center justify-center ${pendingVaccinationsCount > 0 ? 'bg-red-600/10 text-red-400' : 'bg-emerald-600/10 text-emerald-400'}`}>
                  <AlertCircle className="w-5 h-5" />
                </div>
              </div>

              {/* Widget 4: Monthly Expenses */}
              <div className="glass p-5 rounded-2xl flex items-center justify-between">
                <div>
                  <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">This Month Costs</span>
                  <div className="text-2xl font-bold mt-1 text-white">${currentMonthExpenses.toFixed(0)}</div>
                  <span className="text-[10px] text-amber-500 mt-1 block">All operations</span>
                </div>
                <div className="w-12 h-12 rounded-xl bg-amber-600/10 flex items-center justify-center text-amber-500">
                  <DollarSign className="w-5 h-5" />
                </div>
              </div>

              {/* Widget 5: Net Profit */}
              <div className="glass p-5 rounded-2xl flex items-center justify-between">
                <div>
                  <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Est. Net Profit</span>
                  <div className={`text-2xl font-bold mt-1 ${currentMonthProfit >= 0 ? 'text-emerald-400' : 'text-red-400'}`}>
                    ${currentMonthProfit.toFixed(0)}
                  </div>
                  <span className="text-[10px] text-blue-400 mt-1 block">Sales - Expenses</span>
                </div>
                <div className="w-12 h-12 rounded-xl bg-blue-600/10 flex items-center justify-center text-blue-400">
                  <TrendingUp className="w-5 h-5" />
                </div>
              </div>

            </div>

            {/* CHARTS GRAPHICS */}
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              
              {/* Milk Production Trend Line Chart */}
              <div className="glass p-5 rounded-2xl lg:col-span-2">
                <h3 className="text-sm font-semibold text-slate-300 mb-4 uppercase tracking-wider">Milk Production Trend (Liters)</h3>
                <div className="h-64">
                  <Line 
                    data={milkProductionTrendData} 
                    options={{ 
                      responsive: true, 
                      maintainAspectRatio: false,
                      scales: {
                        y: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#64748b' } },
                        x: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#64748b' } }
                      },
                      plugins: { legend: { display: false } }
                    }} 
                  />
                </div>
              </div>

              {/* Expense Category Breakdown Doughnut Chart */}
              <div className="glass p-5 rounded-2xl">
                <h3 className="text-sm font-semibold text-slate-300 mb-4 uppercase tracking-wider">Expense Distribution</h3>
                <div className="h-64 flex items-center justify-center">
                  <Doughnut 
                    data={expenseBreakdownData} 
                    options={{ 
                      responsive: true, 
                      maintainAspectRatio: false,
                      plugins: {
                        legend: { position: 'bottom', labels: { color: '#64748b', boxWidth: 12, font: { size: 10 } } }
                      }
                    }} 
                  />
                </div>
              </div>

              {/* Profit Growth Bar Chart */}
              <div className="glass p-5 rounded-2xl lg:col-span-3">
                <h3 className="text-sm font-semibold text-slate-300 mb-4 uppercase tracking-wider">Financial Analysis Trends</h3>
                <div className="h-72">
                  <Bar 
                    data={profitGrowthData} 
                    options={{ 
                      responsive: true, 
                      maintainAspectRatio: false,
                      scales: {
                        y: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#64748b' } },
                        x: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#64748b' } }
                      },
                      plugins: {
                        legend: { labels: { color: '#64748b' } }
                      }
                    }} 
                  />
                </div>
              </div>

            </div>
          </div>
        )}

        {/* --- 2. COW REGISTRY VIEW --- */}
        {activeTab === 'cows' && (
          <div className="space-y-6">
            <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
              <div>
                <h1 className="text-3xl font-extrabold text-white">Animal Registry</h1>
                <p className="text-slate-400 text-sm mt-1">Manage profiles and print tracking tags.</p>
              </div>
              <button 
                onClick={() => setShowAddCowModal(true)}
                className="bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2.5 px-4 rounded-lg text-sm flex items-center space-x-2 transition-colors self-start sm:self-center"
              >
                <Plus className="w-4 h-4" />
                <span>Add New Cow</span>
              </button>
            </div>

            {/* Filter */}
            <div className="flex items-center space-x-3 w-full max-w-sm glass px-3 py-2.5 rounded-lg border border-slate-700/80">
              <Search className="w-4 h-4 text-slate-400" />
              <input 
                type="text" 
                className="bg-transparent border-none text-white focus:outline-none w-full text-sm"
                placeholder="Search tag number..."
                value={searchTag}
                onChange={(e) => setSearchTag(e.target.value)}
              />
            </div>

            {/* Table */}
            <div className="glass rounded-xl overflow-hidden overflow-x-auto border border-slate-800">
              <table className="min-w-full divide-y divide-slate-800/80 text-left text-sm text-slate-300">
                <thead className="bg-slate-900/60 text-slate-400 text-xs font-semibold uppercase tracking-wider border-b border-slate-800">
                  <tr>
                    <th className="px-6 py-4">Tag Code</th>
                    <th className="px-6 py-4">Breed</th>
                    <th className="px-6 py-4">Birth Date</th>
                    <th className="px-6 py-4">Weight (kg)</th>
                    <th className="px-6 py-4">Health Status</th>
                    <th className="px-6 py-4">State</th>
                    <th className="px-6 py-4 text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800/60 bg-transparent">
                  {cows.filter(c => c.tagNumber.toLowerCase().includes(searchTag.toLowerCase())).map(cow => (
                    <tr key={cow.id} className="hover:bg-slate-900/20 transition-colors">
                      <td className="px-6 py-4 font-bold text-white flex items-center space-x-2">
                        <span>{cow.tagNumber}</span>
                        <button 
                          onClick={() => setSelectedCowQr(cow)}
                          title="Generate QR ID Tag"
                          className="text-slate-400 hover:text-blue-400 transition-colors"
                        >
                          <QrCode className="w-4 h-4" />
                        </button>
                      </td>
                      <td className="px-6 py-4">{cow.breed}</td>
                      <td className="px-6 py-4">{cow.dateOfBirth}</td>
                      <td className="px-6 py-4">{cow.weight}</td>
                      <td className="px-6 py-4">
                        <span className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold ${cow.healthStatus === 'Healthy' ? 'bg-emerald-950/80 text-emerald-400' : 'bg-amber-950/80 text-amber-400'}`}>
                          {cow.healthStatus}
                        </span>
                      </td>
                      <td className="px-6 py-4">
                        <span className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold ${cow.status === 'ACTIVE' ? 'bg-blue-950/80 text-blue-400' : 'bg-slate-900/80 text-slate-400'}`}>
                          {cow.status}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-right space-x-3">
                        <button 
                          onClick={() => handleDeleteCow(cow.id)}
                          className="text-slate-500 hover:text-red-400 transition-colors"
                        >
                          <Trash2 className="w-4 h-4 inline" />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* ADD COW MODAL */}
            {showAddCowModal && (
              <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4">
                <div className="w-full max-w-lg glass p-6 rounded-2xl relative">
                  <h3 className="text-xl font-bold text-white mb-4">Register New Cow</h3>
                  
                  <form onSubmit={handleAddCow} className="space-y-4">
                    <div className="grid grid-cols-2 gap-4">
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 mb-1">Tag Number</label>
                        <input 
                          type="text" required
                          className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                          placeholder="e.g. COW-008"
                          value={cowForm.tagNumber}
                          onChange={(e) => setCowForm({ ...cowForm, tagNumber: e.target.value })}
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 mb-1">Breed</label>
                        <input 
                          type="text" required
                          className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                          placeholder="Holstein, Jersey..."
                          value={cowForm.breed}
                          onChange={(e) => setCowForm({ ...cowForm, breed: e.target.value })}
                        />
                      </div>
                    </div>

                    <div className="grid grid-cols-3 gap-4">
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 mb-1">Date of Birth</label>
                        <input 
                          type="date" required
                          className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                          value={cowForm.dateOfBirth}
                          onChange={(e) => setCowForm({ ...cowForm, dateOfBirth: e.target.value })}
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 mb-1">Weight (kg)</label>
                        <input 
                          type="number" step="0.01" required
                          className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                          placeholder="500"
                          value={cowForm.weight}
                          onChange={(e) => setCowForm({ ...cowForm, weight: e.target.value })}
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 mb-1">Price ($)</label>
                        <input 
                          type="number" step="0.01" required
                          className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                          placeholder="1200"
                          value={cowForm.purchasePrice}
                          onChange={(e) => setCowForm({ ...cowForm, purchasePrice: e.target.value })}
                        />
                      </div>
                    </div>

                    <div>
                      <label className="block text-xs font-semibold text-slate-400 mb-1">Health Status</label>
                      <select 
                        className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                        value={cowForm.healthStatus}
                        onChange={(e) => setCowForm({ ...cowForm, healthStatus: e.target.value })}
                      >
                        <option value="Healthy">Healthy</option>
                        <option value="Under Observation">Under Observation</option>
                        <option value="Sick">Sick</option>
                      </select>
                    </div>

                    <div className="flex justify-end space-x-3 pt-4 border-t border-slate-800">
                      <button 
                        type="button" 
                        onClick={() => setShowAddCowModal(false)}
                        className="py-2 px-4 rounded-lg bg-slate-800 text-slate-400 hover:bg-slate-700 text-sm font-semibold"
                      >
                        Cancel
                      </button>
                      <button 
                        type="submit" 
                        className="py-2 px-4 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold"
                      >
                        Save Cow
                      </button>
                    </div>
                  </form>
                </div>
              </div>
            )}

            {/* QR CODE PREVIEW MODAL */}
            {selectedCowQr && (
              <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4">
                <div className="w-full max-w-sm glass p-6 rounded-2xl relative text-center">
                  <h3 className="text-xl font-bold text-white mb-2">Print Ear Tag QR</h3>
                  <p className="text-slate-400 text-xs mb-6">Attach this QR to the ear tag of {selectedCowQr.tagNumber}</p>
                  
                  <div className="bg-white p-6 rounded-2xl inline-block shadow-inner mb-6 relative">
                    {/* Render dynamic image from backend or use dynamic QR generator fallback online */}
                    <img 
                      src={backendConnected 
                        ? `http://localhost:8080/api/cows/${selectedCowQr.id}/qr-code`
                        : `https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=http://localhost:3000/cows/${selectedCowQr.id}`
                      } 
                      alt="Ear tag QR Code" 
                      className="w-48 h-48 mx-auto"
                    />
                    <div className="text-[10px] font-bold text-slate-900 font-mono mt-3 uppercase tracking-wider">
                      {selectedCowQr.tagNumber}
                    </div>
                  </div>

                  <div className="flex justify-center space-x-3 pt-4 border-t border-slate-800">
                    <button 
                      onClick={() => window.print()}
                      className="py-2 px-4 rounded-lg bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-semibold flex items-center space-x-2"
                    >
                      <Printer className="w-4 h-4" />
                      <span>Print Code</span>
                    </button>
                    <button 
                      onClick={() => setSelectedCowQr(null)}
                      className="py-2 px-4 rounded-lg bg-slate-800 text-slate-400 hover:bg-slate-700 text-sm font-semibold"
                    >
                      Close
                    </button>
                  </div>
                </div>
              </div>
            )}

          </div>
        )}

        {/* --- 3. MILK YIELDS VIEW --- */}
        {activeTab === 'milk' && (
          <div className="space-y-6">
            <div className="flex items-center justify-between">
              <div>
                <h1 className="text-3xl font-extrabold text-white">Daily Milk Production</h1>
                <p className="text-slate-400 text-sm mt-1">Record and review daily yields per animal.</p>
              </div>
              <button 
                onClick={() => setShowRecordMilkModal(true)}
                className="bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2.5 px-4 rounded-lg text-sm flex items-center space-x-2 transition-colors"
              >
                <Plus className="w-4 h-4" />
                <span>Log Production</span>
              </button>
            </div>

            {/* Table */}
            <div className="glass rounded-xl overflow-hidden overflow-x-auto border border-slate-800">
              <table className="min-w-full divide-y divide-slate-800/80 text-left text-sm text-slate-300">
                <thead className="bg-slate-900/60 text-slate-400 text-xs font-semibold uppercase tracking-wider border-b border-slate-800">
                  <tr>
                    <th className="px-6 py-4">Date</th>
                    <th className="px-6 py-4">Cow Tag</th>
                    <th className="px-6 py-4">Morning Yield (L)</th>
                    <th className="px-6 py-4">Evening Yield (L)</th>
                    <th className="px-6 py-4">Total Daily Yield (L)</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800/60 bg-transparent">
                  {milkRecords.map(rec => (
                    <tr key={rec.recordId} className="hover:bg-slate-900/20 transition-colors">
                      <td className="px-6 py-4 text-white font-semibold">{rec.date}</td>
                      <td className="px-6 py-4 font-mono font-bold text-blue-400">{rec.cowTagNumber}</td>
                      <td className="px-6 py-4">{rec.morningMilk} L</td>
                      <td className="px-6 py-4">{rec.eveningMilk} L</td>
                      <td className="px-6 py-4 font-bold text-white">{rec.totalMilk} L</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* RECORD MILK MODAL */}
            {showRecordMilkModal && (
              <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4">
                <div className="w-full max-w-md glass p-6 rounded-2xl relative">
                  <h3 className="text-xl font-bold text-white mb-4">Record Daily Yield</h3>
                  
                  <form onSubmit={handleRecordMilk} className="space-y-4">
                    <div>
                      <label className="block text-xs font-semibold text-slate-400 mb-1">Select Cow</label>
                      <select 
                        required
                        className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2.5 text-sm text-white"
                        value={milkForm.cowId}
                        onChange={(e) => setMilkForm({ ...milkForm, cowId: e.target.value })}
                      >
                        <option value="">-- Select ear tag --</option>
                        {cows.map(c => (
                          <option key={c.id} value={c.id}>{c.tagNumber} ({c.breed})</option>
                        ))}
                      </select>
                    </div>

                    <div className="grid grid-cols-2 gap-4">
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 mb-1">Date</label>
                        <input 
                          type="date" required
                          className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                          value={milkForm.date}
                          onChange={(e) => setMilkForm({ ...milkForm, date: e.target.value })}
                        />
                      </div>
                      <div>
                        {/* Empty spacing for grid alignment */}
                      </div>
                    </div>

                    <div className="grid grid-cols-2 gap-4">
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 mb-1">Morning Yield (L)</label>
                        <input 
                          type="number" step="0.01" required
                          className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                          placeholder="12.5"
                          value={milkForm.morningMilk}
                          onChange={(e) => setMilkForm({ ...milkForm, morningMilk: e.target.value })}
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 mb-1">Evening Yield (L)</label>
                        <input 
                          type="number" step="0.01" required
                          className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                          placeholder="10.2"
                          value={milkForm.eveningMilk}
                          onChange={(e) => setMilkForm({ ...milkForm, eveningMilk: e.target.value })}
                        />
                      </div>
                    </div>

                    <div className="flex justify-end space-x-3 pt-4 border-t border-slate-800">
                      <button 
                        type="button" 
                        onClick={() => setShowRecordMilkModal(false)}
                        className="py-2 px-4 rounded-lg bg-slate-800 text-slate-400 hover:bg-slate-700 text-sm font-semibold"
                      >
                        Cancel
                      </button>
                      <button 
                        type="submit" 
                        className="py-2 px-4 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold"
                      >
                        Save Record
                      </button>
                    </div>
                  </form>
                </div>
              </div>
            )}
          </div>
        )}

        {/* --- 4. VACCINATIONS VIEW --- */}
        {activeTab === 'vaccinations' && (
          <div className="space-y-6">
            <div className="flex items-center justify-between">
              <div>
                <h1 className="text-3xl font-extrabold text-white">Vaccination Calendar</h1>
                <p className="text-slate-400 text-sm mt-1">Track healthcare history and schedule boosters.</p>
              </div>
              <button 
                onClick={() => setShowAddVaccineModal(true)}
                className="bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2.5 px-4 rounded-lg text-sm flex items-center space-x-2 transition-colors"
              >
                <Plus className="w-4 h-4" />
                <span>Schedule Vaccination</span>
              </button>
            </div>

            {/* OVERDUE ALERTS SUMMARY BOX */}
            {pendingVaccinationsCount > 0 && (
              <div className="bg-red-950/20 border border-red-500/30 p-5 rounded-2xl flex items-start space-x-3 animate-pulse">
                <AlertCircle className="text-red-500 w-6 h-6 flex-shrink-0 mt-0.5" />
                <div>
                  <h4 className="font-bold text-red-400 text-sm">Critical Health Alert: Overdue Boosters</h4>
                  <p className="text-xs text-red-300/80 mt-1">There are {pendingVaccinationsCount} vaccinations past their recommended next due date. Administer these vaccines immediately to prevent spread of infections.</p>
                </div>
              </div>
            )}

            {/* List */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {vaccinations.map(v => (
                <div key={v.vaccineId} className="glass p-5 rounded-2xl border border-slate-800/80 flex flex-col justify-between relative overflow-hidden">
                  
                  {/* Status Indicator ribbon */}
                  <div className={`absolute top-0 right-0 px-3 py-1 text-[10px] font-bold rounded-bl-xl ${v.status === 'OVERDUE' ? 'bg-red-500 text-white' : 'bg-blue-500 text-white'}`}>
                    {v.status}
                  </div>

                  <div>
                    <span className="text-xs font-semibold text-slate-500 uppercase font-mono">{v.cowTagNumber}</span>
                    <h3 className="text-lg font-bold text-white mt-1">{v.vaccineName}</h3>
                    
                    <div className="grid grid-cols-2 gap-4 mt-4 text-xs">
                      <div>
                        <span className="text-slate-500 block">Date Given</span>
                        <span className="text-slate-300 font-semibold flex items-center mt-1">
                          <CheckCircle className="w-3.5 h-3.5 text-emerald-400 mr-1.5" />
                          {v.dateGiven}
                        </span>
                      </div>
                      {v.nextDue && (
                        <div>
                          <span className="text-slate-500 block">Next Due Date</span>
                          <span className={`font-semibold flex items-center mt-1 ${v.status === 'OVERDUE' ? 'text-red-400 font-bold' : 'text-slate-300'}`}>
                            <Clock className={`w-3.5 h-3.5 mr-1.5 ${v.status === 'OVERDUE' ? 'text-red-400' : 'text-blue-400'}`} />
                            {v.nextDue}
                          </span>
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              ))}
            </div>

            {/* SCHEDULE VACCINATION MODAL */}
            {showAddVaccineModal && (
              <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4">
                <div className="w-full max-w-md glass p-6 rounded-2xl relative">
                  <h3 className="text-xl font-bold text-white mb-4">Schedule Vaccination</h3>
                  
                  <form onSubmit={handleAddVaccine} className="space-y-4">
                    <div>
                      <label className="block text-xs font-semibold text-slate-400 mb-1">Select Cow</label>
                      <select 
                        required
                        className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2.5 text-sm text-white"
                        value={vaccineForm.cowId}
                        onChange={(e) => setVaccineForm({ ...vaccineForm, cowId: e.target.value })}
                      >
                        <option value="">-- Select ear tag --</option>
                        {cows.map(c => (
                          <option key={c.id} value={c.id}>{c.tagNumber}</option>
                        ))}
                      </select>
                    </div>

                    <div>
                      <label className="block text-xs font-semibold text-slate-400 mb-1">Vaccine Name</label>
                      <input 
                        type="text" required
                        className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                        placeholder="e.g. Brucellosis, FMD, Anthrax..."
                        value={vaccineForm.vaccineName}
                        onChange={(e) => setVaccineForm({ ...vaccineForm, vaccineName: e.target.value })}
                      />
                    </div>

                    <div className="grid grid-cols-2 gap-4">
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 mb-1">Date Administered</label>
                        <input 
                          type="date" required
                          className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                          value={vaccineForm.dateGiven}
                          onChange={(e) => setVaccineForm({ ...vaccineForm, dateGiven: e.target.value })}
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 mb-1">Next Due (Booster)</label>
                        <input 
                          type="date"
                          className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                          value={vaccineForm.nextDue}
                          onChange={(e) => setVaccineForm({ ...vaccineForm, nextDue: e.target.value })}
                        />
                      </div>
                    </div>

                    <div className="flex justify-end space-x-3 pt-4 border-t border-slate-800">
                      <button 
                        type="button" 
                        onClick={() => setShowAddVaccineModal(false)}
                        className="py-2 px-4 rounded-lg bg-slate-800 text-slate-400 hover:bg-slate-700 text-sm font-semibold"
                      >
                        Cancel
                      </button>
                      <button 
                        type="submit" 
                        className="py-2 px-4 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold"
                      >
                        Save Record
                      </button>
                    </div>
                  </form>
                </div>
              </div>
            )}

          </div>
        )}

        {/* --- 5. FINANCIALS VIEW (ADMIN/MANAGER ONLY) --- */}
        {activeTab === 'financials' && (role === 'ADMIN' || role === 'MANAGER') && (
          <div className="space-y-6">
            <div className="flex items-center justify-between">
              <div>
                <h1 className="text-3xl font-extrabold text-white">Expense & Profit Records</h1>
                <p className="text-slate-400 text-sm mt-1">Log farm expenditures and audit profitability charts.</p>
              </div>
              <button 
                onClick={() => setShowAddExpenseModal(true)}
                className="bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2.5 px-4 rounded-lg text-sm flex items-center space-x-2 transition-colors"
              >
                <Plus className="w-4 h-4" />
                <span>Add Expense</span>
              </button>
            </div>

            {/* Grid of Expenses vs Profits breakdown */}
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              
              {/* Expense logging list */}
              <div className="glass p-5 rounded-2xl lg:col-span-2 space-y-4">
                <h3 className="text-sm font-semibold text-slate-300 uppercase tracking-wider border-b border-slate-800 pb-2">Recent Expense Ledger</h3>
                
                <div className="space-y-2 max-h-96 overflow-y-auto custom-scrollbar pr-2">
                  {expenses.map(exp => (
                    <div key={exp.expenseId} className="bg-slate-900/40 p-4 rounded-xl flex items-center justify-between border border-slate-800/80">
                      <div>
                        <div className="flex items-center space-x-2">
                          <span className={`text-[10px] font-bold px-2 py-0.5 rounded ${exp.type === 'FEED' ? 'bg-amber-950 text-amber-400' : exp.type === 'MEDICINE' ? 'bg-red-950 text-red-400' : 'bg-blue-950 text-blue-400'}`}>
                            {exp.type}
                          </span>
                          <span className="text-xs text-slate-500">{exp.date}</span>
                        </div>
                        <p className="text-sm text-slate-300 mt-1.5">{exp.description || 'Operating expense'}</p>
                      </div>
                      <div className="text-lg font-bold text-white">
                        -${exp.amount.toFixed(2)}
                      </div>
                    </div>
                  ))}
                </div>
              </div>

              {/* Profit growth summary widget card */}
              <div className="glass p-5 rounded-2xl space-y-4 flex flex-col justify-between">
                <div>
                  <h3 className="text-sm font-semibold text-slate-300 uppercase tracking-wider border-b border-slate-800 pb-2">Profit Growth Audit</h3>
                  <p className="text-xs text-slate-400 mt-2">Profits are automatically audited and archived monthly.</p>

                  <div className="space-y-4 mt-6">
                    <div className="flex justify-between border-b border-slate-800/50 pb-2">
                      <span className="text-slate-400 text-xs">Total Sales Value (June):</span>
                      <span className="text-emerald-400 text-sm font-semibold">${currentMonthMilkIncome.toFixed(2)}</span>
                    </div>
                    <div className="flex justify-between border-b border-slate-800/50 pb-2">
                      <span className="text-slate-400 text-xs">Total Costs (June):</span>
                      <span className="text-red-400 text-sm font-semibold">-${currentMonthExpenses.toFixed(2)}</span>
                    </div>
                    <div className="flex justify-between pb-2">
                      <span className="text-slate-200 text-xs font-bold">Audited Net Profit:</span>
                      <span className={`text-sm font-bold ${currentMonthProfit >= 0 ? 'text-blue-400' : 'text-red-400'}`}>
                        ${currentMonthProfit.toFixed(2)}
                      </span>
                    </div>
                  </div>
                </div>

                <div className="p-3 bg-blue-950/20 border border-blue-500/20 rounded-xl mt-6">
                  <div className="text-[10px] text-blue-300 font-semibold uppercase tracking-wider">Formula Used</div>
                  <div className="text-xs text-slate-300 mt-1 font-mono">Profit = Total Milk Sales - Total Expenses</div>
                </div>
              </div>

            </div>

            {/* ADD EXPENSE MODAL */}
            {showAddExpenseModal && (
              <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4">
                <div className="w-full max-w-md glass p-6 rounded-2xl relative">
                  <h3 className="text-xl font-bold text-white mb-4">Log Farm Expense</h3>
                  
                  <form onSubmit={handleAddExpense} className="space-y-4">
                    <div>
                      <label className="block text-xs font-semibold text-slate-400 mb-1">Expense Type</label>
                      <select 
                        required
                        className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2.5 text-sm text-white"
                        value={expenseForm.type}
                        onChange={(e) => setExpenseForm({ ...expenseForm, type: e.target.value })}
                      >
                        <option value="FEED">Feed</option>
                        <option value="MEDICINE">Medicine</option>
                        <option value="TRANSPORT">Transport</option>
                        <option value="LABOR">Labor</option>
                        <option value="ELECTRICITY">Electricity</option>
                      </select>
                    </div>

                    <div className="grid grid-cols-2 gap-4">
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 mb-1">Amount ($)</label>
                        <input 
                          type="number" step="0.01" required
                          className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                          placeholder="250.00"
                          value={expenseForm.amount}
                          onChange={(e) => setExpenseForm({ ...expenseForm, amount: e.target.value })}
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 mb-1">Date</label>
                        <input 
                          type="date" required
                          className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2 text-sm text-white"
                          value={expenseForm.date}
                          onChange={(e) => setExpenseForm({ ...expenseForm, date: e.target.value })}
                        />
                      </div>
                    </div>

                    <div>
                      <label className="block text-xs font-semibold text-slate-400 mb-1">Description / Remarks</label>
                      <textarea 
                        className="w-full bg-slate-900 border border-slate-700/60 rounded-lg p-2.5 text-sm text-white h-20 focus:outline-none"
                        placeholder="Detail the expense..."
                        value={expenseForm.description}
                        onChange={(e) => setExpenseForm({ ...expenseForm, description: e.target.value })}
                      />
                    </div>

                    <div className="flex justify-end space-x-3 pt-4 border-t border-slate-800">
                      <button 
                        type="button" 
                        onClick={() => setShowAddExpenseModal(false)}
                        className="py-2 px-4 rounded-lg bg-slate-800 text-slate-400 hover:bg-slate-700 text-sm font-semibold"
                      >
                        Cancel
                      </button>
                      <button 
                        type="submit" 
                        className="py-2 px-4 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold"
                      >
                        Save Expense
                      </button>
                    </div>
                  </form>
                </div>
              </div>
            )}

          </div>
        )}

      </main>
    </div>
  );
}
