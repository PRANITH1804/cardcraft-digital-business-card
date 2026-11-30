import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import CardPreview from '../components/CardPreview.jsx';

export default function Dashboard() {
  const [cards, setCards] = useState(null);
  const [error, setError] = useState('');
  const [copiedId, setCopiedId] = useState(null);

  useEffect(() => {
    let cancelled = false;
    api.listCards()
      .then((data) => { if (!cancelled) setCards(data); })
      .catch((err) => { if (!cancelled) setError(err.message); });
    return () => { cancelled = true; };
  }, []);

  const remove = async (card) => {
    if (!window.confirm(`Delete the card for "${card.fullName}"? Its share link and QR code will stop working.`)) return;
    try {
      await api.deleteCard(card.id);
      setCards((current) => current.filter((c) => c.id !== card.id));
    } catch (err) {
      setError(err.message);
    }
  };

  const copyLink = async (card) => {
    try {
      await navigator.clipboard.writeText(card.shareUrl);
      setCopiedId(card.id);
      setTimeout(() => setCopiedId(null), 1800);
    } catch {
      window.prompt('Copy this link:', card.shareUrl);
    }
  };

  return (
    <main className="container">
      <div className="page-head">
        <div>
          <h1>Your cards</h1>
          <p className="muted">Create, edit and share your digital business cards.</p>
        </div>
        <Link className="btn" to="/cards/new">+ New card</Link>
      </div>

      {error && <div className="alert" role="alert">{error}</div>}
      {!cards && !error && <p className="muted">Loading your cards…</p>}

      {cards && cards.length === 0 && (
        <div className="panel empty">
          <h2>No cards yet</h2>
          <p className="muted">Create your first digital business card — it takes about a minute.</p>
          <Link className="btn" to="/cards/new">Create a card</Link>
        </div>
      )}

      {cards && cards.length > 0 && (
        <div className="grid">
          {cards.map((card) => (
            <section key={card.id} className="grid-item">
              <CardPreview card={card} compact />
              <div className="item-actions">
                <Link className="btn btn-small" to={`/cards/${card.id}/edit`}>Edit</Link>
                <Link className="btn btn-small btn-ghost" to={`/c/${card.slug}`} target="_blank">View</Link>
                <button type="button" className="btn btn-small btn-ghost" onClick={() => copyLink(card)}>
                  {copiedId === card.id ? 'Copied!' : 'Copy link'}
                </button>
                <button type="button" className="btn btn-small btn-danger" onClick={() => remove(card)}>Delete</button>
              </div>
            </section>
          ))}
        </div>
      )}
    </main>
  );
}
