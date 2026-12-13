export default function SearchBar({ value, onChange, onSubmit, loading }) {
  return (
    <form
      className="searchbar"
      onSubmit={(e) => { e.preventDefault(); onSubmit(); }}
    >
      <span className="searchbar-icon" aria-hidden="true">💬</span>
      <input
        type="text"
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder="Exemple : Un client souhaite résilier son abonnement avant la fin de son engagement…"
        aria-label="Décrivez la situation du client"
      />
      <button type="submit" disabled={loading || !value.trim()}>
        {loading ? 'Analyse…' : '🔍 Analyser'}
      </button>
    </form>
  );
}
