import { useState } from 'react';
import { changePassword } from '../services/searchService';

export default function SettingsPage({ agent, departments, onApplyPrefs, onLogout }) {
  const [prefDepartment, setPrefDepartment] = useState(localStorage.getItem('pref_department') || '');
  const [prefClientType, setPrefClientType] = useState(localStorage.getItem('pref_clientType') || '');
  const [prefMsg, setPrefMsg] = useState('');

  const [current, setCurrent] = useState('');
  const [next, setNext] = useState('');
  const [pwdMsg, setPwdMsg] = useState('');
  const [pwdError, setPwdError] = useState('');

  function savePrefs(e) {
    e.preventDefault();
    localStorage.setItem('pref_department', prefDepartment);
    localStorage.setItem('pref_clientType', prefClientType);
    onApplyPrefs({ department: prefDepartment, clientType: prefClientType });
    setPrefMsg('Préférences enregistrées et appliquées à la Recherche IA.');
  }

  async function submitPassword(e) {
    e.preventDefault();
    setPwdMsg('');
    setPwdError('');
    try {
      await changePassword(current, next);
      setPwdMsg('Mot de passe modifié. Utilisez-le lors de votre prochaine connexion.');
      setCurrent('');
      setNext('');
    } catch (err) {
      setPwdError(err.message);
    }
  }

  return (
    <section className="page">
      <h2>Paramètres</h2>
      <p className="page-sub">Gérez votre profil et vos préférences de recherche.</p>

      <div className="settings-grid">
        <div className="card-block">
          <h3>Profil</h3>
          <ul className="meta-list">
            <li><b>Nom :</b> {agent.name}</li>
            <li><b>Adresse électronique :</b> {agent.email}</li>
            <li><b>Département :</b> {agent.department}</li>
            <li><b>Rôle :</b> {agent.role}</li>
          </ul>
          <button type="button" className="secondary-btn" onClick={onLogout}>Se déconnecter</button>
        </div>

        <div className="card-block">
          <h3>Changer le mot de passe</h3>
          <form onSubmit={submitPassword} className="upload-form">
            <input type="password" placeholder="Mot de passe actuel" value={current}
              onChange={(e) => setCurrent(e.target.value)} required />
            <input type="password" placeholder="Nouveau mot de passe (6 caractères min.)" value={next}
              onChange={(e) => setNext(e.target.value)} required />
            <button type="submit">Modifier le mot de passe</button>
          </form>
          {pwdMsg && <p className="ok-msg">{pwdMsg}</p>}
          {pwdError && <p className="error">{pwdError}</p>}
        </div>

        <div className="card-block">
          <h3>Préférences de recherche</h3>
          <p className="hint">Ces filtres seront appliqués par défaut sur la page Recherche IA.</p>
          <form onSubmit={savePrefs} className="upload-form">
            <label>Département par défaut
              <select value={prefDepartment} onChange={(e) => setPrefDepartment(e.target.value)}>
                <option value="">Tous</option>
                {departments.map((d) => <option key={d} value={d}>{d}</option>)}
              </select>
            </label>
            <label>Type de client par défaut
              <select value={prefClientType} onChange={(e) => setPrefClientType(e.target.value)}>
                <option value="">Tous</option>
                <option>Particulier</option>
                <option>Employé</option>
                <option>Entreprise</option>
              </select>
            </label>
            <button type="submit">Enregistrer les préférences</button>
          </form>
          {prefMsg && <p className="ok-msg">{prefMsg}</p>}
        </div>
      </div>
    </section>
  );
}
