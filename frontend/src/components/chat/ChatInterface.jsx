import ProcedureCard from '../response/ProcedureCard';

export default function ChatInterface({
  messages, loading, documentsById, onOpenDocument, onSave, savedIds, feedbackGiven, onFeedback,
}) {
  return (
    <div className="conversation">
      {messages.length === 0 && !loading && (
        <p className="empty-hint">
          Décrivez une situation client ci-dessus, par exemple : « Un client souhaite résilier
          son abonnement avant la fin de son engagement… », puis cliquez sur Analyser.
        </p>
      )}
      {messages.map((m, i) => (
        <div key={i} className={`msg ${m.role}`}>
          <span className="msg-role">{m.role === 'agent' ? 'Agent' : 'Assistant IA'}</span>
          {m.role === 'agent' ? (
            <p className="bubble">{m.text}</p>
          ) : m.result ? (
            <ProcedureCard
              result={m.result}
              documentsById={documentsById}
              onOpenDocument={onOpenDocument}
              onSave={onSave}
              isSaved={m.result.sources?.[0] ? savedIds.includes(m.result.sources[0].documentId) : false}
              feedbackGiven={feedbackGiven[i]}
              onFeedback={(useful) => onFeedback(i, useful)}
            />
          ) : (
            <p className="bubble assistant-plain">{m.text}</p>
          )}
        </div>
      ))}
      {loading && <p className="loading-msg">🔍 Analyse de la situation et recherche dans les documents…</p>}
    </div>
  );
}
