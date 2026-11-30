import { useEffect, useState } from 'react';
import { api, money } from '../api.js';

const EMPTY = { empCode: '', name: '', department: '', designation: '', basicSalary: '', hra: '', allowances: '', pfPercent: 12, taxPercent: 10 };

export default function Employees({ user }) {
  const [list, setList] = useState([]);
  const [form, setForm] = useState(null);
  const [err, setErr] = useState('');
  const canEdit = user.role === 'HR';

  const load = () => api('/employees').then(setList).catch((e) => setErr(e.message));
  useEffect(() => { load(); }, []);

  async function save(e) {
    e.preventDefault();
    setErr('');
    const body = { ...form };
    ['basicSalary', 'hra', 'allowances', 'pfPercent', 'taxPercent'].forEach((k) => (body[k] = Number(body[k] || 0)));
    try {
      await api(form.id ? `/employees/${form.id}` : '/employees', { method: form.id ? 'PUT' : 'POST', body });
      setForm(null);
      load();
    } catch (x) { setErr(x.message); }
  }

  async function remove(emp) {
    if (!confirm(`Remove ${emp.name} from future payroll runs? Past payslips are kept.`)) return;
    await api(`/employees/${emp.id}`, { method: 'DELETE' }).catch((x) => setErr(x.message));
    load();
  }

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  return (
    <section>
      <div className="bar">
        <h2>Employees <span className="count">{list.length}</span></h2>
        {canEdit && <button className="primary" onClick={() => setForm(EMPTY)}>Add employee</button>}
      </div>
      {err && <p className="error">{err}</p>}

      {form && (
        <form className="panel grid" onSubmit={save}>
          <label>Employee ID<input required value={form.empCode} onChange={set('empCode')} /></label>
          <label>Name<input required value={form.name} onChange={set('name')} /></label>
          <label>Department<input required value={form.department} onChange={set('department')} /></label>
          <label>Designation<input required value={form.designation} onChange={set('designation')} /></label>
          <label>Basic salary / month<input type="number" min="0" required value={form.basicSalary} onChange={set('basicSalary')} /></label>
          <label>HRA / month<input type="number" min="0" value={form.hra} onChange={set('hra')} /></label>
          <label>Allowances / month<input type="number" min="0" value={form.allowances} onChange={set('allowances')} /></label>
          <label>PF % of basic<input type="number" min="0" max="100" value={form.pfPercent} onChange={set('pfPercent')} /></label>
          <label>Tax % of earnings<input type="number" min="0" max="100" value={form.taxPercent} onChange={set('taxPercent')} /></label>
          <div className="actions">
            <button className="primary">Save employee</button>
            <button type="button" onClick={() => setForm(null)}>Cancel</button>
          </div>
        </form>
      )}

      <div className="scroll">
        <table>
          <thead><tr><th>ID</th><th>Name</th><th>Department</th><th>Designation</th><th className="n">Basic</th><th className="n">HRA</th><th className="n">Allowances</th><th className="n">PF %</th><th className="n">Tax %</th>{canEdit && <th />}</tr></thead>
          <tbody>
            {list.map((e) => (
              <tr key={e.id}>
                <td>{e.empCode}</td><td>{e.name}</td><td>{e.department}</td><td>{e.designation}</td>
                <td className="n">{money(e.basicSalary)}</td><td className="n">{money(e.hra)}</td><td className="n">{money(e.allowances)}</td>
                <td className="n">{e.pfPercent}</td><td className="n">{e.taxPercent}</td>
                {canEdit && <td className="row-actions"><button className="link" onClick={() => setForm(e)}>Edit</button><button className="link danger" onClick={() => remove(e)}>Remove</button></td>}
              </tr>
            ))}
            {list.length === 0 && <tr><td colSpan="10" className="empty">No employees yet. Add the first one to start.</td></tr>}
          </tbody>
        </table>
      </div>
    </section>
  );
}
