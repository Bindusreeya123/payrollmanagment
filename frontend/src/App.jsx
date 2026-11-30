import { useState } from 'react';
import Login from './pages/Login.jsx';
import Employees from './pages/Employees.jsx';
import Attendance from './pages/Attendance.jsx';
import Payroll from './pages/Payroll.jsx';
import Payments from './pages/Payments.jsx';

const TABS = [
  ['employees', 'Employees', Employees],
  ['attendance', 'Attendance', Attendance],
  ['payroll', 'Payroll runs', Payroll],
  ['payments', 'Payments', Payments],
];

export default function App() {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem('user') || 'null'));
  const [tab, setTab] = useState('employees');

  if (!user) return <Login onLogin={(u) => { localStorage.setItem('user', JSON.stringify(u)); setUser(u); }} />;

  const Page = TABS.find((t) => t[0] === tab)[2];
  return (
    <div className="shell">
      <header className="top">
        <h1>Payroll</h1>
        <nav>
          {TABS.map(([key, label]) => (
            <button key={key} className={tab === key ? 'tab on' : 'tab'} onClick={() => setTab(key)}>{label}</button>
          ))}
        </nav>
        <div className="who">
          <span>{user.username} · {user.role === 'HR' ? 'HR' : 'Manager'}</span>
          <button className="link" onClick={() => { localStorage.clear(); setUser(null); }}>Sign out</button>
        </div>
      </header>
      <main><Page user={user} /></main>
    </div>
  );
}
