import { useState } from 'react';
import { api } from './api';
import Form from './Form.jsx';

const login = [['email', 'Email', 'email'], ['password', 'Password', 'password']];
const register = [
  ['name', 'Name'], ...login, ['mobileNumber', 'Mobile number'],
  ['age', 'Age', 'number'], ['gender', 'Gender', ['Male', 'Female', 'Other']],
  ['numberOfPersons', 'Persons', 'number'],
];

export default function Auth({ onLogin }) {
  const [isNew, setIsNew] = useState(false);
  const [message, setMessage] = useState('');

  async function submit(values) {
    setMessage('');
    try {
      if (isNew) {
        setMessage(await api('/auth/register', 'POST', values));
        setIsNew(false);
      } else {
        const token = await api('/auth/login', 'POST', values);
        localStorage.setItem('token', token);
        onLogin();
      }
    } catch (e) {
      setMessage(e.message);
    }
  }

  return (
    <main className="auth">
      <h1>Hotel Management</h1>
      <Form key={String(isNew)} fields={isNew ? register : login}
        action={isNew ? 'Register' : 'Log in'} onSubmit={submit} />
      <p role="status">{message}</p>
      <button className="link" onClick={() => { setIsNew(!isNew); setMessage(''); }}>
        {isNew ? 'I already have an account' : 'Create an account'}
      </button>
    </main>
  );
}
