import { useEffect, useState } from 'react';
import { api, currentMonth, money, monthLabel } from '../api.js';
import Payslip from '../Payslip.jsx';

const LABEL = { DRAFT: 'Draft', PENDING_APPROVAL: 'Awaiting approval', APPROVED: 'Approved' };

export default function Payroll({ user }) {
  const [runs, setRuns] = useState([]);
  const [month, setMonth] = useState(currentMonth());
  const [open, setOpen] = useState(null);      // selected run
  const [slips, setSlips] = useState([]);
  const [slip, setSlip] = useState(null);
  const [err, setErr] = useState('');
  const isHR = user.role === 'HR';

  const load = () => api('/payroll/runs').then(setRuns).catch((e) => setErr(e.message));
  useEffect(() => { load(); }, []);

  async function act(fn) {
    setErr('');
    try { await fn(); await load(); } catch (x) { setErr(x.message); }
  }
  async function view(run) { setOpen(run); setSlips(await api(`/payroll/runs/${run.id}/payslips`)); }
  const refresh = async (run, path) => act(async () => { const r = await api(`/payroll/runs/${run.id}/${path}`, { method: 'POST' }); await view(r); });

  const total = slips.reduce((s, p) => s + p.netPay, 0);

  return (
    <section>
      <div className="bar">
        <h2>Payroll runs</h2>
        {isHR && (
          <div className="inline-form">
            <input type="month" value={month} onChange={(e) => setMonth(e.target.value)} />
            <button className="primary" onClick={() => act(async () => view(await api('/payroll/runs', { method: 'POST', body: { month } })))}>Calculate payroll</button>
          </div>
        )}
      </div>
      {err && <p className="error">{err}</p>}

      <div className="scroll">
        <table>
          <thead><tr><th>Month</th><th>Status</th><th>Prepared by</th><th>Approved by</th><th /></tr></thead>
          <tbody>
            {runs.map((r) => (
              <tr key={r.id} className={open?.id === r.id ? 'sel' : ''}>
                <td>{monthLabel(r.month)}</td>
                <td><span className={'badge ' + r.status}>{LABEL[r.status]}</span></td>
                <td>{r.createdBy}</td><td>{r.approvedBy || '—'}</td>
                <td className="row-actions">
                  <button className="link" onClick={() => view(r)}>Review</button>
                  {isHR && r.status === 'DRAFT' && <button className="link" onClick={() => refresh(r, 'submit')}>Send for approval</button>}
                  {!isHR && r.status === 'PENDING_APPROVAL' && <>
                    <button className="primary sm" onClick={() => refresh(r, 'approve')}>Approve</button>
                    <button className="link danger" onClick={() => refresh(r, 'reject')}>Send back</button></>}
                </td>
              </tr>
            ))}
            {runs.length === 0 && <tr><td colSpan="5" className="empty">No payroll runs yet. Pick a month and calculate.</td></tr>}
          </tbody>
        </table>
      </div>

      {open && (
        <div className="panel">
          <div className="bar">
            <h3>{monthLabel(open.month)} · {slips.length} employees · Net total ₹ {money(total)}</h3>
            {open.status !== 'APPROVED' && <span className="muted small">Payslips are released after approval.</span>}
          </div>
          <div className="scroll">
            <table>
              <thead><tr><th>Employee</th><th>Department</th><th className="n">Gross</th><th className="n">Deductions</th><th className="n">Net pay</th><th /></tr></thead>
              <tbody>
                {slips.map((p) => (
                  <tr key={p.id}>
                    <td>{p.empCode} · {p.employeeName}</td><td>{p.department}</td>
                    <td className="n">{money(p.grossEarnings)}</td><td className="n">{money(p.totalDeductions)}</td><td className="n strong">{money(p.netPay)}</td>
                    <td className="row-actions">{open.status === 'APPROVED' && <button className="link" onClick={() => setSlip(p)}>Payslip</button>}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
      {slip && <Payslip p={slip} onClose={() => setSlip(null)} />}
    </section>
  );
}
