import { useState } from 'react';

export default function SourceViewer({ sources, onOpenDocument }) {
  const [open, setOpen] = useState(null);
  if (!sources?.length) return null;

  const distinct = [...new Map(sources.map((s) => [s.documentId, s])).values()];

  return (
    <div className="sources">
      <h4>Sources :</h4>
      <ul>
        {distinct.map((s, i) => (
          <li key={i} className="source-item">
            <span className="pdf-icon" aria-hidden="true">📕</span>
            <span className="source-main">
              <strong>{s.title}</strong> — Segment {s.chunkIndex} · pertinence {Math.round(s.score * 100)} %
              <button type="button" className="link-btn" onClick={() => onOpenDocument(s.documentId)}>
                Voir le document →
              </button>
              <button type="button" className="link-btn muted" onClick={() => setOpen(open === i ? null : i)}>
                {open === i ? 'Masquer l’extrait' : 'Afficher l’extrait'}
              </button>
            </span>
            {open === i && <p className="source-excerpt">« {s.excerpt} »</p>}
          </li>
        ))}
      </ul>
    </div>
  );
}
