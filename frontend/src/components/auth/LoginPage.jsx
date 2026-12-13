import { useState } from 'react';

export default function LoginPage({ onLogin, backendUp }) {
  const [email, setEmail] = useState('agent.sc@company.local');
  const [password, setPassword] = useState('agent123');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError('');
    try {
      await onLogin(email, password);
    } catch (err) {
      setError(err.message === 'Failed to fetch'
        ? 'Backend injoignable : démarrez-le sur http://localhost:8080 (mvn spring-boot:run).'
        : err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="login-wrap">
      <form className="login-card" onSubmit={submit}>
        <h1>Smart Procedure Assistant</h1>
        <p className="login-sub">Assistant intelligent pour les agents du service client</p>
        <p className={backendUp ? 'ok' : 'ko'}>
          Backend : {backendUp === null ? 'vérification…' : backendUp ? 'en ligne' : 'hors ligne'}
        </p>
        <label>
          Adresse électronique
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        </label>
        <label>
          Mot de passe
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        </label>
        {error && <p className="error">{error}</p>}
        <button type="submit" disabled={busy}>
          {busy ? 'Connexion…' : 'Se connecter'}
        </button>
        <div className="demo-accounts">
          <strong>Comptes de démonstration</strong>
          <span>Administrateur : admin@company.local / admin123</span>
          <span>Service Client : agent.sc@company.local / agent123</span>
          <span>Ressources Humaines : agent.rh@company.local / agent123</span>
          <span>Informatique : agent.info@company.local / agent123</span>
          <span>Finance : agent.fin@company.local / agent123</span>
        </div>
      </form>
    </div>
  );
}
