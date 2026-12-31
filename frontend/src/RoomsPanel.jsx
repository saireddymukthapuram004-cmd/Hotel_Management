import { useState } from 'react';
import { api } from './api';

export default function RoomsPanel() {
  const [type, setType] = useState('');
  const [info, setInfo] = useState(null);
  const [error, setError] = useState('');

  async function select(value) {
    setType(value);
    setInfo(null);
    setError('');
    if (!value) return;
    const today = new Date().toLocaleDateString('en-CA');
    try {
      setInfo(await api(`/bookings/availability?roomType=${value}&checkInDate=${today}&days=1`));
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div className="roompanel">
      <label>Room type
        <select value={type} onChange={(e) => select(e.target.value)}>
          <option value="">Select</option>
          {['Single', 'Double', 'Deluxe', 'Suite'].map((t) => <option key={t}>{t}</option>)}
        </select>
      </label>
      {info && (
        <>
          <div className="card"><p>Total rooms</p><p className="price">{info.total}</p></div>
          <div className="card"><p>Available today</p><p className="price">{info.available}</p></div>
        </>
      )}
      {error && <p className="danger">{error}</p>}
    </div>
  );
}