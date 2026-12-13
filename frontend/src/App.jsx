import { useEffect, useMemo, useState } from 'react';
import Sidebar from './components/layout/Sidebar';
import Header from './components/layout/Header';
import LoginPage from './components/auth/LoginPage';
import SearchBar from './components/search/SearchBar';
import SearchFilters from './components/search/SearchFilters';
import ChatInterface from './components/chat/ChatInterface';
import SearchHistory from './components/SearchHistory';
import DocumentViewer from './components/documents/DocumentViewer';
import DocumentsPage from './pages/DocumentsPage';
import MyProceduresPage from './pages/MyProceduresPage';
import HistoryPage from './pages/HistoryPage';
import SettingsPage from './pages/SettingsPage';
import {
  checkHealth, clearToken, deleteDocument, getConversation, getToken,
  listConversations, listDepartments, listDocuments, listSaved,
  login as apiLogin, me, saveProcedure, searchProcedure, sendFeedback,
  unsaveProcedure, uploadDocument,
} from './services/searchService';

const EXAMPLES = [
  'Un client souhaite résilier son abonnement avant la fin de son engagement.',
  'Un employé demande un congé parental pour la naissance de son enfant.',
  'Un client a déposé une réclamation et conteste la première réponse.',
  'Un employé a oublié son mot de passe et ne peut plus se connecter.',
];

export default function App() {
  const [agent, setAgent] = useState(null);
  const [checking, setChecking] = useState(true);
  const [backendUp, setBackendUp] = useState(null);
  const [page, setPage] = useState('recherche');

  // Recherche IA
  const [input, setInput] = useState('');
  const [messages, setMessages] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [conversationId, setConversationId] = useState(null);
  const [pendingSituation, setPendingSituation] = useState(null);
  const [feedbackGiven, setFeedbackGiven] = useState({});
  const [department, setDepartment] = useState('');
  const [category, setCategory] = useState('');
  const [clientType, setClientType] = useState('');

  // Données
  const [documents, setDocuments] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [conversations, setConversations] = useState([]);
  const [saved, setSaved] = useState([]);
  const [viewerDocId, setViewerDocId] = useState(null);
  const [uploadMsg, setUploadMsg] = useState('');

  const isAdmin = agent?.role === 'ADMIN';
  const documentsById = useMemo(
    () => Object.fromEntries(documents.map((d) => [d.id, d])), [documents]);
  const categories = useMemo(
    () => [...new Set(documents.map((d) => d.category).filter(Boolean))], [documents]);
  const savedIds = useMemo(() => saved.map((s) => s.documentId), [saved]);
  const visibleDocsCount = useMemo(() => (isAdmin
    ? documents.length
    : documents.filter((d) => d.department === agent?.department).length),
  [documents, agent, isAdmin]);

  async function refreshAll() {
    try { setDocuments(await listDocuments()); } catch { /* géré par l’appelant */ }
    try { setDepartments(await listDepartments()); } catch { /* idem */ }
    try { setConversations(await listConversations()); } catch { /* idem */ }
    try { setSaved(await listSaved()); } catch { /* idem */ }
  }

  function applyStoredPrefs() {
    setDepartment(localStorage.getItem('pref_department') || '');
    setClientType(localStorage.getItem('pref_clientType') || '');
  }

  useEffect(() => {
    checkHealth().then(() => setBackendUp(true)).catch(() => setBackendUp(false));
    (async () => {
      if (getToken()) {
        try {
          setAgent(await me());
          applyStoredPrefs();
          refreshAll();
        } catch {
          setAgent(null);
        }
      }
      setChecking(false);
    })();
  }, []);

  async function handleLogin(email, password) {
    const a = await apiLogin(email, password);
    setAgent(a);
    setBackendUp(true);
    applyStoredPrefs();
    refreshAll();
  }

  function logout() {
    clearToken();
    setAgent(null);
    setMessages([]);
    setConversationId(null);
    setPendingSituation(null);
    setPage('recherche');
  }

  async function send(userText) {
    const text = (userText ?? input).trim();
    if (!text || loading) return;
    setError('');
    const situation = pendingSituation ? `${pendingSituation} ; précision : ${text}` : text;
    setMessages((m) => [...m, { role: 'agent', text }]);
    setInput('');
    setLoading(true);
    try {
      const result = await searchProcedure({
        situation,
        userText: text,
        department: department || null,
        category: category || null,
        clientType: clientType || null,
        conversationId,
      });
      setConversationId(result.conversationId || conversationId);
      setPendingSituation(result.clarificationQuestion ? situation : null);
      setMessages((m) => [...m, { role: 'assistant', text: result.answer, result }]);
      try { setConversations(await listConversations()); } catch { /* non bloquant */ }
    } catch (e) {
      setError(e.message === 'Failed to fetch'
        ? 'Backend injoignable : démarrez-le sur http://localhost:8080 (mvn spring-boot:run).'
        : e.message);
      if (e.status === 401) logout();
    } finally {
      setLoading(false);
    }
  }

  async function openConversation(summary) {
    try {
      const history = await getConversation(summary.id);
      setMessages(history.map((m) => ({
        role: m.role === 'agent' ? 'agent' : 'assistant',
        text: m.content,
      })));
      setConversationId(summary.id);
      setPendingSituation(null);
      setFeedbackGiven({});
      setPage('recherche');
    } catch (e) {
      setError(e.message);
    }
  }

  async function giveFeedback(index, useful) {
    try {
      await sendFeedback({ conversationId, useful, comment: '' });
      setFeedbackGiven((f) => ({ ...f, [index]: useful }));
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleSave(documentId) {
    try {
      await saveProcedure(documentId);
      setSaved(await listSaved());
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleRemoveSaved(documentId) {
    try {
      await unsaveProcedure(documentId);
      setSaved(await listSaved());
    } catch (e) {
      setError(e.message);
    }
  }

  async function onUpload(e) {
    e.preventDefault();
    const form = new FormData(e.target);
    setUploadMsg('Indexation en cours…');
    try {
      const doc = await uploadDocument(form);
      setUploadMsg(`Document « ${doc.title} » indexé.`);
      e.target.reset();
      refreshAll();
    } catch (err) {
      setUploadMsg(`Échec : ${err.message}`);
    }
  }

  async function onDelete(id, title) {
    if (!window.confirm(`Supprimer le document « ${title} » et son index ?`)) return;
    try {
      await deleteDocument(id);
      refreshAll();
    } catch (err) {
      setUploadMsg(`Échec : ${err.message}`);
    }
  }

  if (checking) return <p className="checking">Vérification de la session…</p>;
  if (!agent) return <LoginPage onLogin={handleLogin} backendUp={backendUp} />;

  return (
    <div className="app-shell">
      <Sidebar page={page} setPage={setPage} savedCount={saved.length} onLogout={logout} />

      <div className="main-wrap">
        <Header agent={agent} documentsCount={visibleDocsCount} savedCount={saved.length}
          onGoDocuments={() => setPage('documents')} />

        {page === 'recherche' && (
          <div className="recherche-grid">
            <section className="center-col">
              <div className="hero">
                <div>
                  <h1>✨ Trouvez la bonne procédure en quelques secondes</h1>
                  <p>Décrivez la situation du client, notre assistant IA s’occupe du reste.</p>
                </div>
                <div className="hero-robot">
                  <span className="robot-emoji" aria-hidden="true">🤖</span>
                  <span className="speech-bubble">Je vous aide à trouver la procédure adaptée !</span>
                </div>
              </div>

              <SearchBar value={input} onChange={setInput} onSubmit={() => send()} loading={loading} />
              <SearchFilters
                departments={departments} categories={categories}
                department={department} setDepartment={setDepartment}
                category={category} setCategory={setCategory}
                clientType={clientType} setClientType={setClientType}
              />

              {messages.length === 0 && (
                <div className="examples">
                  {EXAMPLES.map((ex) => (
                    <button key={ex} type="button" onClick={() => send(ex)} disabled={loading}>{ex}</button>
                  ))}
                </div>
              )}

              {error && <p className="error">{error}</p>}

              <ChatInterface
                messages={messages} loading={loading} documentsById={documentsById}
                onOpenDocument={setViewerDocId} onSave={handleSave} savedIds={savedIds}
                feedbackGiven={feedbackGiven} onFeedback={giveFeedback}
              />
            </section>

            <aside className="right-col">
              <div className="side-card">
                <h3>💡 Informations utiles</h3>
                <button type="button" onClick={() => setPage('documents')}>🗂️ Procédures par département <span>→</span></button>
                <button type="button" onClick={() => setPage('procedures')}>🔖 Mes procédures enregistrées <span>→</span></button>
                <button type="button" onClick={() => setPage('historique')}>🕘 Historique de mes recherches <span>→</span></button>
                <button type="button" onClick={() => setPage('parametres')}>⚙️ Paramètres et profil <span>→</span></button>
              </div>
              <div className="side-card">
                <div className="side-card-head">
                  <h3>🕘 Historique récent</h3>
                  <button type="button" className="link-btn" onClick={() => setPage('historique')}>Voir tout →</button>
                </div>
                <SearchHistory conversations={conversations} onOpen={openConversation} limit={5} />
              </div>
            </aside>
          </div>
        )}

        {page === 'procedures' && (
          <MyProceduresPage saved={saved} documentsById={documentsById}
            onOpen={setViewerDocId} onRemove={handleRemoveSaved} />
        )}

        {page === 'documents' && (
          <DocumentsPage documents={documents} departments={departments} isAdmin={isAdmin}
            onOpen={setViewerDocId} onUpload={onUpload} onDelete={onDelete} uploadMsg={uploadMsg} />
        )}

        {page === 'historique' && (
          <HistoryPage conversations={conversations} onOpen={openConversation} />
        )}

        {page === 'parametres' && (
          <SettingsPage agent={agent} departments={departments} onLogout={logout}
            onApplyPrefs={({ department: d, clientType: c }) => { setDepartment(d); setClientType(c); }} />
        )}
      </div>

      {viewerDocId && <DocumentViewer documentId={viewerDocId} onClose={() => setViewerDocId(null)} />}
    </div>
  );
}
