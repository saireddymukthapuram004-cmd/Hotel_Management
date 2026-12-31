import { useState } from 'react';
import Auth from './Auth.jsx';
import Page from './Page.jsx';
import { pages } from './pages';

export default function App() {
  const [loggedIn, setLoggedIn] = useState(!!localStorage.getItem('token'));
  const [tab, setTab] = useState('Rooms');

  if (!loggedIn) return <Auth onLogin={() => setLoggedIn(true)} />;

  return (
    <>
      <header>
        <strong>Hotel Management</strong>
        <nav>
          {Object.keys(pages).map((name) => (
            <button key={name} aria-current={tab === name ? 'page' : undefined}
              onClick={() => setTab(name)}>{name}</button>
          ))}
          <button onClick={() => { localStorage.removeItem('token'); setLoggedIn(false); }}>Log out</button>
        </nav>
      </header>
      <main>
  <h1>{tab}</h1>
  {pages[tab].component
    ? (() => { const Panel = pages[tab].component; return <Panel />; })()
    : <Page key={tab} config={pages[tab]} />}
</main>
    </>
  );
}
