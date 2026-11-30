import { money, monthLabel } from './api.js';

export default function Payslip({ p, onClose }) {
  const earn = [['Basic', p.basic], ['HRA', p.hra], ['Allowances', p.allowances], [`Overtime (${p.overtimeHours} hrs)`, p.overtimePay]];
  const ded = [[`Loss of pay (${p.absences} day${p.absences === 1 ? '' : 's'})`, p.lossOfPay], ['Provident fund', p.pf], ['Income tax', p.tax]];
  return (
    <div className="overlay" onClick={onClose}>
      <article className="slip" onClick={(e) => e.stopPropagation()}>
        <header>
          <div><h2>Payslip</h2><p>{monthLabel(p.month)}</p></div>
          <div className="right"><strong>{p.employeeName}</strong><p>{p.empCode} · {p.designation}, {p.department}</p></div>
        </header>
        <p className="muted small">Working days {p.workingDays} · Approved leave {p.approvedLeave} · Absent {p.absences}</p>
        <div className="two">
          <table><thead><tr><th>Earnings</th><th className="n">Amount</th></tr></thead>
            <tbody>{earn.map(([l, v]) => <tr key={l}><td>{l}</td><td className="n">{money(v)}</td></tr>)}
              <tr className="total"><td>Gross earnings</td><td className="n">{money(p.grossEarnings)}</td></tr></tbody></table>
          <table><thead><tr><th>Deductions</th><th className="n">Amount</th></tr></thead>
            <tbody>{ded.map(([l, v]) => <tr key={l}><td>{l}</td><td className="n">{money(v)}</td></tr>)}
              <tr className="total"><td>Total deductions</td><td className="n">{money(p.totalDeductions)}</td></tr></tbody></table>
        </div>
        <div className="net"><span>Net pay</span><strong>₹ {money(p.netPay)}</strong></div>
        <p className="muted small">
          {p.paymentStatus === 'PAID' ? `Paid ${p.paymentDate} · ₹ ${money(p.paidAmount)}${p.paymentRef ? ' · Ref ' + p.paymentRef : ''}` : `Payment ${p.paymentStatus.toLowerCase()}`}
        </p>
        <div className="actions noprint">
          <button className="primary" onClick={() => window.print()}>Print payslip</button>
          <button onClick={onClose}>Close</button>
        </div>
      </article>
    </div>
  );
}
