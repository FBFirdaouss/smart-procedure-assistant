import SearchHistory from '../components/SearchHistory';

export default function HistoryPage({ conversations, onOpen }) {
  return (
    <section className="page">
      <h2>Historique</h2>
      <p className="page-sub">Retrouvez vos anciennes recherches. Cliquez sur une recherche pour rouvrir la conversation.</p>
      <div className="card-block">
        <SearchHistory conversations={conversations} onOpen={onOpen} />
      </div>
    </section>
  );
}
