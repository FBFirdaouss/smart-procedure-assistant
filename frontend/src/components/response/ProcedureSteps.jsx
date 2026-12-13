export default function ProcedureSteps({ steps }) {
  if (!steps?.length) return null;
  return (
    <ol className="procedure-steps">
      {steps.map((step, i) => (
        <li key={i}><span className="step-num">{i + 1}</span><span>{step}</span></li>
      ))}
    </ol>
  );
}
