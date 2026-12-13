export default function FeedbackButtons({ given, onFeedback }) {
  return (
    <div className="feedback">
      {given === undefined ? (
        <>
          <span>Cette réponse vous est-elle utile ?</span>
          <button type="button" aria-label="Utile" onClick={() => onFeedback(true)}>👍</button>
          <button type="button" aria-label="Pas utile" onClick={() => onFeedback(false)}>👎</button>
        </>
      ) : (
        <span className="feedback-done">Merci pour votre retour {given ? '👍' : '👎'}.</span>
      )}
    </div>
  );
}
