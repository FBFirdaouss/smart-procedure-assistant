const ITEMS = [
  { id: 'recherche', label: 'Recherche IA', icon: '🔍' },
  { id: 'procedures', label: 'Mes procédures', icon: '📋' },
  { id: 'documents', label: 'Documents', icon: '🗂️' },
  { id: 'historique', label: 'Historique', icon: '🕘' },
];

export default function Sidebar({ page, setPage, savedCount, onLogout }) {
  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <span className="brand-icon">🤖</span>
        <div>
          <strong>SmartProcedure</strong>
          <small>Assistant intelligent pour le service client</small>
        </div>
      </div>

      <nav className="sidebar-nav">
        {ITEMS.map((item) => (
          <button
            key={item.id}
            type="button"
            className={page === item.id ? 'active' : ''}
            onClick={() => setPage(item.id)}
          >
            <span aria-hidden="true">{item.icon}</span>
            {item.label}
            {item.id === 'procedures' && savedCount > 0 && (
              <span className="nav-badge">{savedCount}</span>
            )}
          </button>
        ))}
      </nav>

      <div className="sidebar-footer">
        <button
          type="button"
          className={page === 'parametres' ? 'active' : ''}
          onClick={() => setPage('parametres')}
        >
          <span aria-hidden="true">⚙️</span> Paramètres
        </button>
        <button type="button" onClick={onLogout}>
          <span aria-hidden="true">↩️</span> Déconnexion
        </button>
      </div>
    </aside>
  );
}
