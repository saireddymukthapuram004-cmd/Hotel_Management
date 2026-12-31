import { useEffect, useState } from 'react';
import { api } from './api';

export default function CustomersPanel() {
  const [customers, setCustomers] = useState([]);
  const [query, setQuery] = useState('');
  const [selected, setSelected] = useState(null);
  const [stays, setStays] = useState([]);
  const [message, setMessage] = useState('');

  useEffect(() => { api('/customers').then(setCustomers).catch((e) => setMessage(e.message)); }, []);

  const q = query.trim().toLowerCase();
  const matches = q ? customers.filter((c) => [c.customerName, c.email, c.mobileNumber]
    .some((v) => v?.toLowerCase().includes(q))) : customers;

  async function select(c) {
    setSelected(c);
    setStays([]);
    setMessage('Loading…');
    try {
      const data = await api(`/bookings/customer/${c.customerId}`);
      setStays(data);
      setMessage(data.length ? '' : 'No bookings for this customer.');
    } catch (e) {
      setMessage(e.message);
    }
  }

  async function checkOut(id) {
    if (!window.confirm('Check out this guest?')) return;
    try {
      await api(`/bookings/${id}/checkout`, 'PUT');
      await select(selected);
    } catch (e) {
      setMessage(e.message);
    }
  }

  return (
    <>
      <input className="searchbar" type="search" placeholder="Search by name, email or mobile"
        value={query} onChange={(e) => { setQuery(e.target.value); setSelected(null); setMessage(''); }} />

      {!selected && matches.map((c) => (
        <button key={c.customerId} className="result" onClick={() => select(c)}>
          {c.customerName} | {c.mobileNumber} | {c.email}
        </button>
      ))}

      {selected && (
        <>
          <div className="checkout">
            <h3>{selected.customerName}</h3>
            <p>Email: {selected.email}<br />Phone: {selected.mobileNumber}</p>
          </div>
          <div className="cards">
            {stays.map((s) => (
              <article key={s.bookingId} className="card">
                <h3>{s.roomType}: room {s.roomNumber}</h3>
                <p>Check-in: {s.checkInDate} {s.checkInTime}</p>
                <p>Check-out: {s.checkOutDate} {s.checkOutTime}</p>
                <p>Amount: ₹{s.amount}</p>
                <p>Payment: {s.paymentMode ?? '-'} ({s.paymentStatus ?? '-'})</p>
                <p>Status: {s.status}</p>
                {s.status === 'CONFIRMED' && <button onClick={() => checkOut(s.bookingId)}>Check out</button>}
              </article>
            ))}
          </div>
        </>
      )}
      <p role="status">{message}</p>
    </>
  );
}