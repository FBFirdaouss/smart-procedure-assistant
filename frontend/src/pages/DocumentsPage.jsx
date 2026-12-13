import { useMemo, useState } from 'react';

export default function DocumentsPage({
  documents, departments, isAdmin, onOpen, onUpload, onDelete, uploadMsg,
}) {
  const [query, setQuery] = useState('');
  const [dept, setDept] = useState('');

  const filtered = useMemo(() => documents.filter((d) => {
    const okDept = !dept || d.department === dept;
    const q = query.toLowerCase();
    const okText = !q || d.title.toLowerCase().includes(q) || (d.excerpt || '').toLowerCase().includes(q);
    return okDept && okText;
  }), [documents, query, dept]);

  return (
    <section className="page">
      <h2>Documents</h2>
      <p className="page-sub">Parcourez les documents de procédure disponibles et ouvrez celui qui concerne votre situation.</p>

      <div className="page-filters">
        <input
          type="search"
          placeholder="Rechercher un document…"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
        <select value={dept} onChange={(e) => setDept(e.target.value)}>
          <option value="">Tous les départements</option>
          {departments.map((d) => <option key={d} value={d}>{d}</option>)}
        </select>
        <span className="hint">{filtered.length} document(s)</span>
      </div>

      <ul className="doc-grid">
        {filtered.map((d) => (
          <li key={d.id} className="doc-card">
            <span className="doc-icon" aria-hidden="true">📕</span>
            <div className="doc-card-main">
              <strong>{d.title}</strong>
              <small>{[d.department, d.category, d.clientType].filter(Boolean).join(' · ')}</small>
              <p className="doc-excerpt">{d.excerpt}</p>
              <span className="doc-actions">
                <button type="button" className="link-btn" onClick={() => onOpen(d.id)}>Ouvrir le document →</button>
                {isAdmin && (
                  <button type="button" className="delete-btn" onClick={() => onDelete(d.id, d.title)}>Supprimer</button>
                )}
              </span>
            </div>
          </li>
        ))}
      </ul>
      {filtered.length === 0 && <p className="hint">Aucun document ne correspond à ces critères.</p>}

      {isAdmin && (
        <div className="card-block">
          <h3>Importer un document (PDF, TXT…)</h3>
          <form onSubmit={onUpload} className="upload-form">
            <input type="file" name="file" required accept=".pdf,.txt,.docx,.md" />
            <input name="title" placeholder="Titre (optionnel)" />
            <input name="department" placeholder="Département" />
            <input name="category" placeholder="Catégorie / type de situation" />
            <input name="clientType" placeholder="Type de client (Particulier, Employé…)" />
            <button type="submit">Indexer le document</button>
          </form>
          {uploadMsg && <p className="upload-msg">{uploadMsg}</p>}
        </div>
      )}
    </section>
  );
}
