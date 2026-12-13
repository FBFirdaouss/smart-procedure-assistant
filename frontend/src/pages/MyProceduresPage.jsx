export default function MyProceduresPage({ saved, documentsById, onOpen, onRemove }) {
  return (
    <section className="page">
      <h2>Mes procédures</h2>
      <p className="page-sub">Les procédures que vous avez enregistrées depuis la Recherche IA, pour y revenir en un clic.</p>

      {saved.length === 0 ? (
        <div className="card-block">
          <p>Aucune procédure enregistrée pour le moment.</p>
          <p className="hint">Depuis la page Recherche IA, cliquez sur « Enregistrer dans Mes procédures »
            sous une procédure proposée pour la retrouver ici.</p>
        </div>
      ) : (
        <ul className="doc-grid">
          {saved.map((s) => {
            const doc = documentsById[s.documentId];
            return (
              <li key={s.documentId} className="doc-card">
                <span className="doc-icon" aria-hidden="true">🔖</span>
                <div className="doc-card-main">
                  <strong>{s.title}</strong>
                  <small>
                    {[doc?.department, doc?.category].filter(Boolean).join(' · ') || 'Document'}
                  </small>
                  <span className="doc-actions">
                    <button type="button" className="link-btn" onClick={() => onOpen(s.documentId)}>Ouvrir le document →</button>
                    <button type="button" className="delete-btn" onClick={() => onRemove(s.documentId)}>Retirer</button>
                  </span>
                </div>
              </li>
            );
          })}
        </ul>
      )}
    </section>
  );
}
