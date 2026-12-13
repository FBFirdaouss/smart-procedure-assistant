import { useState } from 'react';
import { searchProcedure } from '../services/searchService';

/** État de la recherche intelligente : chargement, résultat, erreur. */
export function useSearch() {
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);

  async function submit(payload) {
    setLoading(true);
    setError(null);
    setResult(null);
    try {
      setResult(await searchProcedure(payload));
    } catch (e) {
      setError(e.message === 'Failed to fetch'
        ? 'Backend injoignable : démarrez-le sur http://localhost:8080 (mvn spring-boot:run).'
        : e.message);
    } finally {
      setLoading(false);
    }
  }

  return { loading, result, error, submit };
}
