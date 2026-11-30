import { useEffect, useState } from 'react';
import { api, currentMonth } from '../api.js';

const FIELDS = [['workingDays', 'Working days'], ['daysPresent', 'Present'], ['absences', 'Absent (unpaid)'], ['approvedLeave', 'Approved leave'], ['overtimeHours', 'Overtime hrs']];

export default function Attendance({ user }) {
  const [month, setMonth] = useState(currentMonth());
  const [emps, setEmps] = useState([]);
  const [rows, setRows] = useState({});
  const [saved, setSaved] = useState({});
  const [err, setErr] = useState('');
  const canEdit = user.role === 'HR';

  useEffect(() => {
    Promise.all([api('/employees'), api('/attendance?month=' + month)]).then(([e, a]) => {
      setEmps(e);
      const r = {}; const s = {};
      e.forEach((x) => {
        const found = a.find((y) => y.employeeId === x.id);
        r[x.id] = found || { employeeId: x.id, month, workingDays: 22, daysPresent: 22, absences: 0, approvedLeave: 0, overtimeHours: 0 };
        s[x.id] = !!found;
      });
      setRows(r); setSaved(s); setErr('');
    }).catch((x) => setErr(x.message));
  }, [month]);

  const edit = (id, k, v) => { setRows({ ...rows, [id]: { ...rows[id], [k]: v } }); setSaved({ ...saved, [id]: false }); };

  async function save(id) {
    const r = rows[id];
    const body = { ...r, month };
    FIELDS.forEach(([k]) => (body[k] = Number(body[k] || 0)));
    try { await api('/attendance', { method: 'POST', body }); setSaved((s) => ({ ...s, [id]: true })); setErr(''); }
    catch (x) { setErr(x.message); }
  }

  return (
    <section>
      <div className="bar">
        <h2>Attendance</h2>
        <label className="inline">Month<input type="month" value={month} onChange={(e) => setMonth(e.target.value)} /></label>
      </div>
      <p className="muted">Absent days are unpaid. Approved leave is paid. Overtime is paid at 1.5× the hourly basic rate.</p>
      {err && <p className="error">{err}</p>}
      <div className="scroll">
        <table>
          <thead><tr><th>Employee</th>{FIELDS.map(([k, l]) => <th key={k} className="n">{l}</th>)}{canEdit && <th />}</tr></thead>
          <tbody>
            {emps.map((e) => (
              <tr key={e.id}>
                <td>{e.empCode} · {e.name}</td>
                {FIELDS.map(([k]) => (
                  <td key={k} className="n"><input className="num" type="number" min="0" step={k === 'overtimeHours' ? '0.5' : '1'} disabled={!canEdit}
                    value={rows[e.id]?.[k] ?? ''} onChange={(ev) => edit(e.id, k, ev.target.value)} /></td>
                ))}
                {canEdit && <td className="row-actions">{saved[e.id] ? <span className="ok">Saved</span> : <button className="primary sm" onClick={() => save(e.id)}>Save</button>}</td>}
              </tr>
            ))}
            {emps.length === 0 && <tr><td colSpan="7" className="empty">Add employees first.</td></tr>}
          </tbody>
        </table>
      </div>
    </section>
  );
}
