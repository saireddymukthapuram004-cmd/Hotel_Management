import { useEffect, useState } from 'react';
import { api } from './api';

const types = ['Single', 'Double', 'Deluxe', 'Suite'];
const today = new Date().toLocaleDateString('en-CA');
const empty = { customerName: '', email: '', mobileNumber: '', roomQuantity: 1,
  numberOfPersons: 1, paymentMode: '', transactionId: '' };

export default function BookingForm({ onDone }) {
  const [step, setStep] = useState(1);
  const [stay, setStay] = useState({ checkInDate: today, days: 1 });
  const [stock, setStock] = useState({});
  const [type, setType] = useState('');
  const [guest, setGuest] = useState(empty);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [version, setVersion] = useState(0);

  useEffect(() => {
    let current = true;
    setStock({});
    if (stay.checkInDate && stay.days > 0) {
      Promise.all(types.map((t) =>
        api(`/bookings/availability?roomType=${t}&checkInDate=${stay.checkInDate}&days=${stay.days}`)
          .then((d) => [t, d])))
        .then((list) => current && setStock(Object.fromEntries(list)))
        .catch((e) => current && setError(e.message));
    }
    return () => { current = false; };
  }, [stay, version]);

  const bind = (name, required = true) => ({ required, value: guest[name],
    onChange: (e) => setGuest({ ...guest, [name]: e.target.value }) });
  const info = stock[type];
  const total = info ? info.price * stay.days * guest.roomQuantity : 0;

  async function pay(e) {
    e.preventDefault();
    setError('');
    try {
      setResult(await api('/bookings', 'POST', { ...guest, ...stay, roomType: type }));
      setGuest(empty);
      setStep(1);
      setVersion((n) => n + 1);
      onDone();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <>
      <p className="steps">
        {['1. Room', '2. Customer', '3. Payment'].map((s, i) =>
          <span key={s} className={step === i + 1 ? 'on' : ''}>{s}</span>)}
      </p>

      {result && (
        <p role="status" className={`banner ${result.paymentStatus}`}>
          {result.paymentStatus === 'PAID' ? '✓ Payment confirmed' : 'Payment pending'}: ₹{result.amount}
        </p>
      )}
      {error && <p role="alert" className="danger">{error}</p>}

      {step === 1 && (
        <>
          <div className="hero">
            <h2>Find your stay</h2>
            <div className="search">
              <label>Check-in
                <input type="date" min={today} value={stay.checkInDate}
                  onChange={(e) => setStay({ ...stay, checkInDate: e.target.value })} />
              </label>
              <label>Nights
                <input type="number" min="1" value={stay.days}
                  onChange={(e) => setStay({ ...stay, days: e.target.value })} />
              </label>
            </div>
          </div>
          <div className="cards">
            {types.map((t) => (
              <article key={t} className="card">
                <h3>{t} room</h3>
                <p>Up to {stock[t]?.capacity ?? '–'} guests</p>
                <p className="price">₹{stock[t]?.price ?? '–'} <small>/ night</small></p>
                <p>{stock[t] ? `${stock[t].available} of ${stock[t].total} available` : 'Checking…'}</p>
                <button disabled={!stock[t]?.available}
                  onClick={() => { setType(t); setResult(null); setError(''); setStep(2); }}>
                  Select
                </button>
              </article>
            ))}
          </div>
        </>
      )}

      {step === 2 && info && (
        <form className="checkout" onSubmit={(e) => { e.preventDefault(); setStep(3); }}>
          <label>Customer name<input {...bind('customerName')} /></label>
          <label>Email<input type="email" {...bind('email')} /></label>
          <label>Mobile<input type="tel" pattern="[0-9]{10}" title="10 digits" {...bind('mobileNumber')} /></label>
          <label>Rooms<input type="number" min="1" max={info.available} {...bind('roomQuantity')} /></label>
          <label>Persons<input type="number" min="1" max={info.capacity * guest.roomQuantity} {...bind('numberOfPersons')} /></label>
          <button type="button" className="link" onClick={() => setStep(1)}>Back</button>
          <button>Continue to payment</button>
        </form>
      )}

      {step === 3 && info && (
        <form className="checkout" onSubmit={pay}>
          <p>
            <strong>{guest.customerName}</strong><br />
            {type} × {guest.roomQuantity}, {stay.days} night(s) from {stay.checkInDate}<br />
            Total: <strong>₹{total}</strong>
          </p>
          <label>Payment mode
            <select {...bind('paymentMode')}>
              <option value="">Select</option>
              <option value="CASH">Cash</option>
              <option value="CARD">Card</option>
              <option value="UPI">UPI</option>
            </select>
          </label>
          {['CARD', 'UPI'].includes(guest.paymentMode) && (
            <label>Transaction ID<input placeholder="Blank if not paid" {...bind('transactionId', false)} /></label>
          )}
          <button type="button" className="link" onClick={() => setStep(2)}>Back</button>
          <button>Confirm booking</button>
        </form>
      )}
    </>
  );
}