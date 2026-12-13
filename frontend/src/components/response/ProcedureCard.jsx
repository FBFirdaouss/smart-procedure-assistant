import ProcedureSteps from './ProcedureSteps';
import SourceViewer from './SourceViewer';
import FeedbackButtons from '../FeedbackButtons';

export default function ProcedureCard({
  result, documentsById, onOpenDocument, onSave, isSaved, feedbackGiven, onFeedback,
}) {
  if (!result) return null;

  if (result.clarificationQuestion) {
    return (
      <section className="procedure-card clarification">
        <h3>⚡ Réponse de l’assistant IA</h3>
        <p className="clarif-title">Précisions nécessaires avant de vous proposer une procédure</p>
        <p>{result.clarificationQuestion}</p>
        <p className="hint">Ajoutez ces précisions dans la barre de recherche ci-dessus, puis cliquez sur « Analyser ».</p>
      </section>
    );
  }

  const topSource = result.sources?.[0];
  const topDoc = topSource ? documentsById?.[topSource.documentId] : null;
  const title = topDoc?.title || topSource?.title || 'Procédure proposée';

  return (
    <section className="procedure-card">
      <h3 className="card-kicker">⚡ Réponse de l’assistant IA</h3>
      <div className="procedure-title-row">
        <span className="check-icon" aria-hidden="true">✓</span>
        <strong>{title}</strong>
        <span className="grounded-badge">🛡️ Basée sur vos documents</span>
      </div>

      <div className="procedure-grid">
        <div>
          <h4>Étapes à suivre :</h4>
          <ProcedureSteps steps={result.steps} />
          {(!result.steps || result.steps.length === 0) && <p className="answer-text">{result.answer}</p>}
          <p className="confidence-line">
            Indice de confiance : {Math.round((result.confidence || 0) * 100)} %
          </p>
        </div>
        <div className="procedure-side">
          <h4>Informations complémentaires :</h4>
          {topDoc ? (
            <ul className="meta-list">
              {topDoc.department && <li><b>Département :</b> {topDoc.department}</li>}
              {topDoc.category && <li><b>Catégorie :</b> {topDoc.category}</li>}
              {topDoc.clientType && <li><b>Type de client :</b> {topDoc.clientType}</li>}
            </ul>
          ) : (
            <p className="hint">Basée sur {result.sources?.length || 0} passage(s) des documents internes.</p>
          )}
          <SourceViewer sources={result.sources} onOpenDocument={onOpenDocument} />
          {topSource && (
            <button type="button" className="save-btn" onClick={() => onSave(topSource.documentId)} disabled={isSaved}>
              {isSaved ? '✓ Enregistrée dans Mes procédures' : '🔖 Enregistrer dans Mes procédures'}
            </button>
          )}
        </div>
      </div>

      <div className="card-footer">
        <FeedbackButtons given={feedbackGiven} onFeedback={onFeedback} />
      </div>
    </section>
  );
}
