function formatDate(value) {
  if (!value) return '';
  const d = new Date(value);
  return Number.isNaN(d.getTime()) ? '' : d.toLocaleString('fr-FR', { dateStyle: 'medium', timeStyle: 'short' });
}

export default function SearchHistory({ conversations, onOpen, limit }) {
  const items = limit ? conversations.slice(0, limit) : conversations;
  if (!items.length) {
    return <p className="hint">Aucune recherche pour le moment. Vos prochaines analyses apparaîtront ici.</p>;
  }
  return (
    <ul className="history-list">
      {items.map((c) => (
        <li key={c.id}>
          <button type="button" onClick={() => onOpen(c)}>
            <span aria-hidden="true">🔍</span>
            <span className="history-text">
              <strong>{c.preview}</strong>
              <small>{formatDate(c.createdAt)}</small>
            </span>
          </button>
        </li>
      ))}
    </ul>
  );
}
