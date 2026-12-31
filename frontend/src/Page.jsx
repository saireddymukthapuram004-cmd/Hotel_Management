import { useEffect, useState } from 'react';
import { api } from './api';
import Form from './Form.jsx';

const get = (row, key) => key.split('.').reduce((o, k) => o?.[k], row);
const title = (key) => key.split('.').pop().replace(/([A-Z])/g, ' $1').replace(/^./, (c) => c.toUpperCase());

export default function Page({ config }) {
  const { path, id, columns, fields } = config;
  const [rows, setRows] = useState([]);
  const [editing, setEditing] = useState(null);
  const [query, setQuery] = useState('');
  const [version, setVersion] = useState(0);
  const [message, setMessage] = useState('Loading…');

  const load = () => api(path)
    .then((data) => { setRows(data); setMessage(data.length ? '' : 'No records yet.'); })
    .catch((e) => setMessage(e.message));

  useEffect(() => { load(); }, []);

  async function run(request, done) {
    try {
      await request();
      await load();
      done?.();
    } catch (e) {
      setMessage(e.message);
    }
  }

  const reset = () => { setEditing(null); setVersion((v) => v + 1); };
  const save = (values) => run(
    () => editing
      ? api(`${path}/${editing[id]}`, 'PUT', { ...editing, ...values })
      : api(path, 'POST', values),
    reset,
  );
const shown = !config.search ? rows : rows.filter((r) => config.search.some((k) =>
  String(r[k] ?? '').toLowerCase().includes(query.trim().toLowerCase())));
  return (
    <section>
      {config.custom && <config.custom onDone={load} />}
      {fields && (
        <Form key={`${editing?.[id] ?? 'new'}-${version}`} fields={fields}
          initial={editing ?? {}} action={editing ? 'Save changes' : 'Add'} onSubmit={save} />
      )}
      {editing && <button className="link" onClick={reset}>Stop editing</button>}
      <p role="status">{message}</p>
      {config.search && (
  <input className="searchbar" type="search" aria-label="Search customers"
    placeholder="Search by name, email or mobile"
    value={query} onChange={(e) => setQuery(e.target.value)} />
)}
      <div className="scroll">
        <table>
          <thead>
            <tr>{columns.map((c) => <th key={c}>{title(c)}</th>)}<th /></tr>
          </thead>
          <tbody>
            {shown.map((row) => (
              <tr key={row[id]}>
                {columns.map((c) => <td key={c}>{get(row, c)}</td>)}
                <td>
                  {config.edit && <button className="link" onClick={() => setEditing(row)}>Edit</button>}
                  {config.remove && (
                    <button className="link danger" onClick={() => window.confirm('Delete this record?')
                      && run(() => api(`${path}/${row[id]}`, 'DELETE'))}>Delete</button>
                  )}
                  {config.cancel && row.bookingStatus == 'CONFIRMED' && (
                    <button className="link danger" onClick={() => window.confirm('Cancel this booking?')
                      && run(() => api(`${path}/${row[id]}/cancel`, 'PUT'))}
                      >Cancel</button>
                  )}
                  {config.confirm && row.paymentStatus === 'PENDING' && (
  <button className="link" onClick={() => run(() => api(`${path}/${row[id]}/confirm`, 'PUT'))}>Mark paid</button>
)}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}