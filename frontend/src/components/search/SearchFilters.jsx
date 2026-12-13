export default function SearchFilters({
  departments, categories, department, setDepartment,
  category, setCategory, clientType, setClientType,
}) {
  return (
    <div className="filters-row">
      <label className="filter-pill">
        Département :
        <select value={department} onChange={(e) => setDepartment(e.target.value)}>
          <option value="">Tous</option>
          {departments.map((d) => <option key={d} value={d}>{d}</option>)}
        </select>
      </label>
      <label className="filter-pill">
        Type de client :
        <select value={clientType} onChange={(e) => setClientType(e.target.value)}>
          <option value="">Tous</option>
          <option>Particulier</option>
          <option>Employé</option>
          <option>Entreprise</option>
        </select>
      </label>
      <label className="filter-pill">
        Catégorie :
        <select value={category} onChange={(e) => setCategory(e.target.value)}>
          <option value="">Tous</option>
          {categories.map((c) => <option key={c} value={c}>{c}</option>)}
        </select>
      </label>
    </div>
  );
}
