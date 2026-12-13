import { useEffect, useState } from 'react';
import { getDocument } from '../../services/searchService';

/** Fenêtre de consultation du document source (texte intégral). */
export default function DocumentViewer({ documentId, onClose }) {
  const [doc, setDoc] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    let cancelled = false;
    getDocument(documentId)
      .then((d) => { if (!cancelled) setDoc(d); })
      .catch((e) => { if (!cancelled) setError(e.message); });
    return () => { cancelled = true; };
  }, [documentId]);

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h3>{doc ? `📕 ${doc.title}` : 'Chargement du document…'}</h3>
          <button type="button" onClick={onClose} aria-label="Fermer">✕</button>
        </div>
        {error && <p className="error">{error}</p>}
        {doc && (
          <>
            <p className="hint">
              {[doc.department, doc.category, doc.clientType, doc.fileName].filter(Boolean).join(' · ')}
            </p>
            <pre className="doc-text">{doc.text}</pre>
          </>
        )}
      </div>
    </div>
  );
}
