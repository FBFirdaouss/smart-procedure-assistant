import { useState } from 'react';

function initials(name) {
  return (name || '?').split(/\s+/).map((w) => w[0]).slice(0, 2).join('').toUpperCase();
}

export default function Header({ agent, documentsCount, savedCount, onGoDocuments }) {
  const [showNotifs, setShowNotifs] = useState(false);

  return (
    <header className="top-header">
      <div className="header-spacer" />
      <div className="header-right">
        <div className="bell-wrap">
          <button type="button" className="bell-btn" onClick={() => setShowNotifs((s) => !s)} aria-label="Notifications">
            🔔
            <span className="bell-dot" />
          </button>
          {showNotifs && (
            <div className="notif-popover">
              <strong>Notifications</strong>
              <p>{documentsCount} document(s) de procédure disponible(s) dans le corpus.</p>
              <p>{savedCount} procédure(s) dans « Mes procédures ».</p>
              <button type="button" onClick={() => { setShowNotifs(false); onGoDocuments(); }}>
                Voir les documents →
              </button>
            </div>
          )}
        </div>
        <span className="avatar">{initials(agent.name)}</span>
        <span className="header-name">Bonjour, {agent.name}</span>
      </div>
    </header>
  );
}
