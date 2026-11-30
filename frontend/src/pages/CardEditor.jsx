import { useEffect, useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api } from '../api.js';
import CardPreview from '../components/CardPreview.jsx';

const EMPTY = {
  fullName: '',
  jobTitle: '',
  company: '',
  email: '',
  phone: '',
  website: '',
  linkedin: '',
  github: '',
  location: '',
  bio: '',
  themeColor: '#2563eb',
};

const SWATCHES = ['#2563eb', '#0f766e', '#7c3aed', '#be123c', '#c2410c', '#1f2937'];
const MAX_IMAGE_BYTES = 2 * 1024 * 1024;

export default function CardEditor() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();

  const [form, setForm] = useState(EMPTY);
  const [savedCard, setSavedCard] = useState(null);
  const [loading, setLoading] = useState(isEdit);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [avatarFile, setAvatarFile] = useState(null);
  const [avatarPreview, setAvatarPreview] = useState('');
  const fileInput = useRef(null);

  useEffect(() => {
    if (!isEdit) return undefined;
    let cancelled = false;
    api.getCard(id)
      .then((card) => {
        if (cancelled) return;
        setSavedCard(card);
        setForm({ ...EMPTY, ...Object.fromEntries(Object.entries(card).filter(([key]) => key in EMPTY).map(([k, v]) => [k, v ?? ''])) });
      })
      .catch((err) => { if (!cancelled) setError(err.message); })
      .finally(() => { if (!cancelled) setLoading(false); });
    return () => { cancelled = true; };
  }, [id, isEdit]);

  // Free the temporary object URL used for the avatar preview.
  useEffect(() => () => { if (avatarPreview) URL.revokeObjectURL(avatarPreview); }, [avatarPreview]);

  const update = (field) => (event) => setForm((current) => ({ ...current, [field]: event.target.value }));

  const chooseAvatar = (event) => {
    const file = event.target.files?.[0];
    if (!file) return;
    if (!['image/png', 'image/jpeg', 'image/webp'].includes(file.type)) {
      setError('Please choose a PNG, JPEG or WebP image.');
      return;
    }
    if (file.size > MAX_IMAGE_BYTES) {
      setError('The image must be 2 MB or smaller.');
      return;
    }
    setError('');
    setAvatarFile(file);
    setAvatarPreview(URL.createObjectURL(file));
  };

  const submit = async (event) => {
    event.preventDefault();
    setError('');
    setFieldErrors({});
    setBusy(true);
    try {
      let card = isEdit ? await api.updateCard(id, form) : await api.createCard(form);
      if (avatarFile) card = await api.uploadAvatar(card.id, avatarFile);
      navigate('/dashboard', { replace: true, state: { saved: card.id } });
    } catch (err) {
      setError(err.message);
      setFieldErrors(err.details || {});
    } finally {
      setBusy(false);
    }
  };

  if (loading) return <main className="container"><p className="muted">Loading card…</p></main>;

  const fieldError = (name) => fieldErrors[name] && <span className="field-error">{fieldErrors[name]}</span>;
  const previewCard = { ...savedCard, ...form, avatarUrl: savedCard?.avatarUrl };

  return (
    <main className="container">
      <div className="page-head">
        <div>
          <h1>{isEdit ? 'Edit card' : 'New card'}</h1>
          <p className="muted">Your changes appear in the preview as you type.</p>
        </div>
        <Link className="btn btn-ghost" to="/dashboard">Cancel</Link>
      </div>

      <div className="editor">
        <form className="panel form" onSubmit={submit}>
          {error && <div className="alert" role="alert">{error}</div>}

          <label>
            Full name *
            <input value={form.fullName} onChange={update('fullName')} required maxLength={80} />
            {fieldError('fullName')}
          </label>

          <div className="two-col">
            <label>
              Job title
              <input value={form.jobTitle} onChange={update('jobTitle')} maxLength={100} />
              {fieldError('jobTitle')}
            </label>
            <label>
              Company
              <input value={form.company} onChange={update('company')} maxLength={100} />
              {fieldError('company')}
            </label>
          </div>

          <div className="two-col">
            <label>
              Email
              <input type="email" value={form.email} onChange={update('email')} maxLength={120} />
              {fieldError('email')}
            </label>
            <label>
              Phone
              <input type="tel" value={form.phone} onChange={update('phone')} maxLength={25} placeholder="+91 98765 43210" />
              {fieldError('phone')}
            </label>
          </div>

          <label>
            Website
            <input type="url" value={form.website} onChange={update('website')} maxLength={200} placeholder="https://" />
            {fieldError('website')}
          </label>
          <div className="two-col">
            <label>
              LinkedIn
              <input type="url" value={form.linkedin} onChange={update('linkedin')} maxLength={200} placeholder="https://linkedin.com/in/…" />
              {fieldError('linkedin')}
            </label>
            <label>
              GitHub
              <input type="url" value={form.github} onChange={update('github')} maxLength={200} placeholder="https://github.com/…" />
              {fieldError('github')}
            </label>
          </div>

          <label>
            Location
            <input value={form.location} onChange={update('location')} maxLength={100} />
            {fieldError('location')}
          </label>

          <label>
            Short bio
            <textarea value={form.bio} onChange={update('bio')} maxLength={300} rows={3} />
            <span className="hint">{form.bio.length}/300</span>
            {fieldError('bio')}
          </label>

          <fieldset className="swatches">
            <legend>Card color</legend>
            <div className="swatch-row">
              {SWATCHES.map((color) => (
                <button
                  key={color}
                  type="button"
                  className={`swatch ${form.themeColor === color ? 'selected' : ''}`}
                  style={{ background: color }}
                  aria-label={`Use color ${color}`}
                  aria-pressed={form.themeColor === color}
                  onClick={() => setForm((current) => ({ ...current, themeColor: color }))}
                />
              ))}
              <input
                type="color"
                value={form.themeColor}
                onChange={update('themeColor')}
                aria-label="Pick a custom color"
                className="swatch-picker"
              />
            </div>
            {fieldError('themeColor')}
          </fieldset>

          <div className="upload">
            <span className="upload-label">Profile photo</span>
            <input
              ref={fileInput}
              type="file"
              accept="image/png,image/jpeg,image/webp"
              onChange={chooseAvatar}
            />
            <span className="hint">PNG, JPEG or WebP, up to 2 MB. Stored in cloud storage.</span>
          </div>

          <button className="btn btn-block" disabled={busy}>
            {busy ? 'Saving…' : isEdit ? 'Save changes' : 'Create card'}
          </button>
        </form>

        <aside className="preview-col" aria-label="Live preview">
          <h2 className="preview-title">Live preview</h2>
          <CardPreview card={previewCard} avatarPreview={avatarPreview} />
        </aside>
      </div>
    </main>
  );
}
