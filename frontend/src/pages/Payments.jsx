import { useEffect, useState } from 'react';
import { api, money, monthLabel } from '../api.js';
import Payslip from '../Payslip.jsx';

export default function Payments({ user }) {
  const [runs, setRuns] = useState([]);
  const [runId, setRunId] = useState('');
  const [slips, setSlips] = useState([]);
  const [edit, setEdit] = useState(null); // { id, paymentDate, amount, reference }
  const [slip, setSlip] = useState(null);
  const [err, setErr] = useState('');
  const isHR = user.role === 'HR';

  useEffect(() => {
    api('/payroll/runs').then((r) => {
      const ok = r.filter((x) => x.status === 'APPROVED');
      setRuns(ok);
      if (ok[0]) setRunId(String(ok[0].id));
    }).catch((e) => setErr(e.message));
  }, []);

  const load = () => runId && api(`/payroll/runs/${runId}/payslips`).then(setSlips).catch((e) => setErr(e.message));
  useEffect(() => { load(); }, [runId]);

  async function record(p, status) {
    setErr('');
    try {
      await api('/payments/' + p.id, { method: 'POST', body: { status, paymentDate: edit.paymentDate, amount: Number(edit.amount), reference: edit.reference } });
      setEdit(null); load();
    } catch (x) { setErr(x.message); }
  }

  const paid = slips.filter((p) => p.paymentStatus === 'PAID');
  const paidTotal = paid.reduce((s, p) => s + (p.paidAmount || 0), 0);
  const dueTotal = slips.filter((p) => p.paymentStatus !== 'PAID').reduce((s, p) => s + p.netPay, 0);

  return (
    <section>
      <div className="bar">
        <h2>Payments</h2>
        <select value={runId} onChange={(e) => setRunId(e.target.value)}>
          {runs.map((r) => <option key={r.id} value={r.id}>{monthLabel(r.month)}</option>)}
        </select>
      </div>
      {runs.length === 0 && <p className="empty">Payments open once a payroll run is approved.</p>}
      {err && <p className="error">{err}</p>}
      {slips.length > 0 && <p className="muted">Paid ₹ {money(paidTotal)} ({paid.length} of {slips.length}) · Still to pay ₹ {money(dueTotal)}</p>}

      <div className="scroll">
        <table>
          <thead><tr><th>Employee</th><th className="n">Net pay</th><th>Status</th><th>Paid on</th><th className="n">Amount paid</th><th>Reference</th><th /></tr></thead>
          <tbody>
            {slips.map((p) => (
              <tr key={p.id}>
                <td>{p.empCode} · {p.employeeName}</td>
                <td className="n">{money(p.netPay)}</td>
                <td><span className={'badge ' + p.paymentStatus}>{p.paymentStatus === 'PAID' ? 'Paid' : p.paymentStatus === 'FAILED' ? 'Failed' : 'Pending'}</span></td>
                <td>{p.paymentDate || '—'}</td><td className="n">{p.paidAmount != null ? money(p.paidAmount) : '—'}</td><td>{p.paymentRef || '—'}</td>
                <td className="row-actions">
                  <button className="link" onClick={() => setSlip(p)}>Payslip</button>
                  {isHR && p.paymentStatus !== 'PAID' && <button className="link" onClick={() => setEdit({ id: p.id, paymentDate: new Date().toISOString().slice(0, 10), amount: p.netPay, reference: '' })}>Record payment</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {edit && (
        <div className="overlay" onClick={() => setEdit(null)}>
          <div className="panel modal" onClick={(e) => e.stopPropagation()}>
            <h3>Record payment</h3>
            <label>Payment date<input type="date" value={edit.paymentDate} onChange={(e) => setEdit({ ...edit, paymentDate: e.target.value })} /></label>
            <label>Amount paid<input type="number" step="0.01" value={edit.amount} onChange={(e) => setEdit({ ...edit, amount: e.target.value })} /></label>
            <label>Transaction reference<input value={edit.reference} onChange={(e) => setEdit({ ...edit, reference: e.target.value })} /></label>
            <div className="actions">
              <button className="primary" onClick={() => record(slips.find((s) => s.id === edit.id), 'PAID')}>Mark as paid</button>
              <button className="danger-btn" onClick={() => record(slips.find((s) => s.id === edit.id), 'FAILED')}>Mark as failed</button>
              <button onClick={() => setEdit(null)}>Cancel</button>
            </div>
          </div>
        </div>
      )}
      {slip && <Payslip p={slip} onClose={() => setSlip(null)} />}
    </section>
  );
}
