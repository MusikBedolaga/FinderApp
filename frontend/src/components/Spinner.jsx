export default function Spinner({ label = "Загрузка…" }) {
  return (
    <div className="spinner-wrap" role="status" aria-live="polite">
      <span className="spinner" aria-hidden />
      <span className="spinner-label">{label}</span>
    </div>
  );
}
