import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api, qrUrl, vcardUrl } from '../api.js';
import CardPreview from '../components/CardPreview.jsx';

export default function PublicCard() {
  const { slug } = useParams();
  const [card, setCard] = useState(null);
  const [error, setError] = useState(null);
  const [copied, setCopied] = useState(false);

  useEffect(() => {
    let cancelled = false;
    setCard(null);
    setError(null);
    api.getPublicCard(slug)
      .then((data) => {
        if (cancelled) return;
        setCard(data);
        document.title = `${data.fullName} — CardCraft`;
      })
      .catch((err) => { if (!cancelled) setError(err); });
    return () => { cancelled = true; };
  }, [slug]);

  if (error) {
    return (
      <main className="container narrow center">
        <h1>{error.status === 404 ? 'Card not found' : 'Something went wrong'}</h1>
        <p className="muted">
          {error.status === 404
            ? 'This card may have been deleted, or the link is incorrect.'
            : error.message}
        </p>
        <Link className="btn" to="/">Go to CardCraft</Link>
      </main>
    );
  }
  if (!card) return <main className="container narrow center"><p className="muted">Loading card…</p></main>;

  const pageUrl = window.location.href;

  const share = async () => {
    if (navigator.share) {
      try {
        await navigator.share({ title: `${card.fullName} — digital business card`, url: pageUrl });
        return;
      } catch {
        // The user dismissed the share sheet; fall through to copying the link.
      }
    }
    try {
      await navigator.clipboard.writeText(pageUrl);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      window.prompt('Copy this link:', pageUrl);
    }
  };

  return (
    <main className="container public">
      <CardPreview card={card} />

      <div className="public-actions">
        <a className="btn btn-block" href={vcardUrl(card.slug)}>Save to contacts</a>
        <button type="button" className="btn btn-ghost btn-block" onClick={share}>
          {copied ? 'Link copied!' : 'Share this card'}
        </button>
      </div>

      <section className="panel qr">
        <img src={qrUrl(card.slug, 320)} alt={`QR code that opens ${card.fullName}'s digital business card`} width="200" height="200" />
        <p className="muted">Scan to open this card on any phone.</p>
        <a className="link" href={qrUrl(card.slug, 1024)} download={`cardcraft-qr-${card.slug}.png`}>
          Download QR code (PNG)
        </a>
      </section>

      <p className="muted center small">
        Made with <Link to="/">CardCraft</Link>
      </p>
    </main>
  );
}
