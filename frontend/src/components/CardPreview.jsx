// Renders a digital business card. Used for the live editor preview,
// the dashboard thumbnails and the public share page.

const isHttpUrl = (value) => typeof value === 'string' && /^https?:\/\/\S+$/i.test(value);

const initials = (name = '') =>
  name
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part[0]?.toUpperCase() ?? '')
    .join('') || '?';

const prettyUrl = (url) => url.replace(/^https?:\/\//i, '').replace(/\/$/, '');

function Row({ label, children }) {
  return (
    <li className="card-row">
      <span className="card-row-label">{label}</span>
      <span className="card-row-value">{children}</span>
    </li>
  );
}

export default function CardPreview({ card, avatarPreview, compact = false }) {
  const color = /^#[0-9a-fA-F]{6}$/.test(card.themeColor || '') ? card.themeColor : '#2563eb';
  const avatar = avatarPreview || card.avatarUrl;

  return (
    <article className={`bizcard ${compact ? 'bizcard-compact' : ''}`} style={{ '--accent': color }}>
      <div className="bizcard-banner" />
      <div className="bizcard-body">
        <div className="bizcard-avatar">
          {avatar ? <img src={avatar} alt={`${card.fullName || 'Card owner'} profile`} /> : <span>{initials(card.fullName)}</span>}
        </div>
        <h2 className="bizcard-name">{card.fullName || 'Your name'}</h2>
        {(card.jobTitle || card.company) && (
          <p className="bizcard-role">
            {[card.jobTitle, card.company].filter(Boolean).join(' · ')}
          </p>
        )}
        {card.location && <p className="bizcard-location">{card.location}</p>}
        {!compact && card.bio && <p className="bizcard-bio">{card.bio}</p>}

        {!compact && (
          <ul className="card-rows">
            {card.email && (
              <Row label="Email"><a href={`mailto:${card.email}`}>{card.email}</a></Row>
            )}
            {card.phone && (
              <Row label="Phone"><a href={`tel:${card.phone.replace(/[^\d+]/g, '')}`}>{card.phone}</a></Row>
            )}
            {isHttpUrl(card.website) && (
              <Row label="Website"><a href={card.website} target="_blank" rel="noopener noreferrer">{prettyUrl(card.website)}</a></Row>
            )}
            {isHttpUrl(card.linkedin) && (
              <Row label="LinkedIn"><a href={card.linkedin} target="_blank" rel="noopener noreferrer">{prettyUrl(card.linkedin)}</a></Row>
            )}
            {isHttpUrl(card.github) && (
              <Row label="GitHub"><a href={card.github} target="_blank" rel="noopener noreferrer">{prettyUrl(card.github)}</a></Row>
            )}
          </ul>
        )}
      </div>
    </article>
  );
}
