
import { useState } from 'react';
import LoginPage from './LoginPage.jsx';

const API = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

const initialApplication = {
  name: '',
  email: '',
  phoneNumber: '',
  employmentType: 'SALARIED',
  annualSalary: '',
  documentType: 'PASSPORT',
  documentNumber: '',
  existingCreditCards: '0'
};

async function send(path, body) {
  const response = await fetch(`${API}${path}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });

  const payload = await response.json().catch(() => ({}));

  if (!response.ok) {
    throw new Error(
      payload.message || 'Something went wrong. Please try again.'
    );
  }

  return payload;
}

function App() {
  // Login page state
  const [showApplication, setShowApplication] = useState(false);

  // Application states
  const [form, setForm] = useState(initialApplication);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  // PIN states
  const [pinForm, setPinForm] = useState({
    cardNumber: '',
    initialPin: '',
    documentNumber: '',
    newPin: '',
    confirmationPin: ''
  });

  const [pinDone, setPinDone] = useState(false);

  const update = (event) => {
    setForm({
      ...form,
      [event.target.name]: event.target.value
    });
  };

  const updatePin = (event) => {
    setPinForm({
      ...pinForm,
      [event.target.name]: event.target.value
    });
  };

  // Submit credit card application
  async function submitApplication(event) {
    event.preventDefault();

    setBusy(true);
    setError('');
    setResult(null);
    setPinDone(false);

    const body = {
      ...form,
      annualSalary: Number(form.annualSalary),
      existingCreditCards: Number(form.existingCreditCards)
    };

    try {
      const data = await send('/applications', body);

      setResult(data);

      if (data.oneTimeCardNumber) {
        setPinForm((previous) => ({
          ...previous,
          cardNumber: data.oneTimeCardNumber,
          documentNumber: form.documentNumber
        }));
      }
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  // Change initial PIN
  async function changePin(event) {
    event.preventDefault();

    setBusy(true);
    setError('');

    try {
      await send('/cards/pin/change', pinForm);

      setPinDone(true);
      setResult(null);
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  // Reset application
  const reset = () => {
    setForm(initialApplication);
    setResult(null);
    setError('');
    setPinDone(false);

    setPinForm({
      cardNumber: '',
      initialPin: '',
      documentNumber: '',
      newPin: '',
      confirmationPin: ''
    });
  };

  // Show login page first
  if (!showApplication) {
    return (
      <LoginPage
        onLogin={() => {
          setShowApplication(true);
        }}
      />
    );
  }

  // Existing credit card application page
  return (
    <div className="app-shell">

      <header className="topbar">
        <a className="brand" href="#top">
          <span className="brand-mark">N</span>
          <span>
            northstar
            <span className="brand-dot">.</span>
            <small>FINANCIAL</small>
          </span>
        </a>

        <div className="secure-label">
          <span className="secure-dot" />
          Secure application
        </div>

        <button
          className="secondary"
          type="button"
          onClick={() => setShowApplication(false)}
        >
          Sign out
        </button>
      </header>

      <main id="top">

        <section className="hero">
          <div>
            <div className="eyebrow">
              <span />
              YOUR NEXT CHAPTER, IN MOTION
            </div>

            <h1>
              A card that moves
              <br />
              at <em>your pace.</em>
            </h1>

            <p>
              Apply in minutes. Get a decision right away.
              Set up your card securely from home.
            </p>

            <div className="hero-points">
              <span><b>01</b> Apply online</span>
              <span><b>02</b> Instant decision</span>
              <span><b>03</b> Set your PIN</span>
            </div>
          </div>

          <div className="hero-art" aria-hidden="true">
            <div className="orbit orbit-one" />
            <div className="orbit orbit-two" />

            <div className="hero-card">
              <div className="card-brand">
                northstar<span>•</span>
              </div>

              <div className="chip">
                <i />
                <i />
                <i />
                <i />
              </div>

              <div className="card-numbers">
                •••• &nbsp; •••• &nbsp; •••• &nbsp; 2048
              </div>

              <div className="card-bottom">
                <span>VIRTUAL CREDIT</span>
                <span>VISA</span>
              </div>
            </div>

            <div className="approval-float">
              <span className="check">✓</span>
              <span>
                <strong>Quick decisions</strong>
                <small>Simple and transparent</small>
              </span>
            </div>
          </div>
        </section>

        <div className="content-grid">

          <section className="form-card">

            <div className="section-heading">
              <div>
                <span className="step-label">
                  APPLICATION · STEP 1 OF 2
                </span>

                <h2>Tell us about yourself</h2>

                <p>
                  We’ll use these details to review your application.
                </p>
              </div>

              <div className="step-circle">01</div>
            </div>

            {error && (
              <div className="notice error" role="alert">
                <b>We couldn’t complete that.</b>
                <span>{error}</span>
              </div>
            )}

            {result && (
              <div
                className={`notice ${
                  result.applicationStatus === 'APPROVED'
                    ? 'success'
                    : 'review'
                }`}
                role="status"
              >
                <div className="notice-title">
                  {result.applicationStatus === 'APPROVED'
                    ? 'You’re approved'
                    : 'A little more information needed'}
                </div>

                <p>{result.message}</p>

                <div className="result-grid">
                  <div>
                    <small>Credit score</small>
                    <strong>{result.creditScore}</strong>
                  </div>

                  {result.cardType && (
                    <>
                      <div>
                        <small>Card type</small>
                        <strong>{result.cardType}</strong>
                      </div>

                      <div>
                        <small>Credit limit</small>
                        <strong>
                          ${Number(result.creditLimit).toLocaleString()}
                        </strong>
                      </div>
                    </>
                  )}
                </div>

                {result.oneTimeCardNumber && (
                  <div className="secret-box">
                    <div>
                      <small>Card number · shown once</small>
                      <strong className="mono">
                        {result.oneTimeCardNumber
                          .replace(/(.{4})/g, '$1 ')
                          .trim()}
                      </strong>
                    </div>

                    <div>
                      <small>Initial PIN · shown once</small>
                      <strong className="mono">
                        {result.initialPin}
                      </strong>
                    </div>

                    <p>
                      Keep these details private. You’ll need them
                      with your identity document to set your new PIN.
                    </p>
                  </div>
                )}
              </div>
            )}

            {!result && !pinDone && (
              <form onSubmit={submitApplication}>

                <div className="form-section">
                  <h3>
                    <span>01</span>
                    Personal information
                  </h3>

                  <div className="fields two">

                    <label>
                      Full name
                      <input
                        required
                        maxLength="120"
                        name="name"
                        value={form.name}
                        onChange={update}
                        placeholder="e.g. Rahul Sharma"
                        autoComplete="name"
                      />
                    </label>

                    <label>
                      Email address
                      <input
                        required
                        type="email"
                        name="email"
                        value={form.email}
                        onChange={update}
                        placeholder="you@example.com"
                        autoComplete="email"
                      />
                    </label>

                    <label>
                      Phone number
                      <input
                        required
                        type="tel"
                        name="phoneNumber"
                        value={form.phoneNumber}
                        onChange={update}
                        placeholder="+1 555 0100"
                        autoComplete="tel"
                      />
                    </label>

                    <label>
                      Employment type
                      <select
                        name="employmentType"
                        value={form.employmentType}
                        onChange={update}
                      >
                        <option value="SALARIED">Salaried</option>
                        <option value="SELF_EMPLOYED">Self employed</option>
                        <option value="CONTRACTOR">Contractor</option>
                        <option value="UNEMPLOYED">Unemployed</option>
                      </select>
                    </label>

                  </div>
                </div>

                <div className="form-section">
                  <h3>
                    <span>02</span>
                    Financial details
                  </h3>

                  <div className="fields two">

                    <label>
                      Annual salary <small>USD</small>

                      <div className="input-prefix">
                        <span>$</span>

                        <input
                          required
                          type="number"
                          min="0.01"
                          step="0.01"
                          name="annualSalary"
                          value={form.annualSalary}
                          onChange={update}
                          placeholder="85,000"
                        />
                      </div>
                    </label>

                    <label>
                      Existing credit cards
                      <input
                        required
                        type="number"
                        min="0"
                        max="99"
                        name="existingCreditCards"
                        value={form.existingCreditCards}
                        onChange={update}
                      />
                    </label>

                  </div>
                </div>

                <div className="form-section">
                  <h3>
                    <span>03</span>
                    Identity details
                  </h3>

                  <div className="fields two">

                    <label>
                      Document type
                      <select
                        name="documentType"
                        value={form.documentType}
                        onChange={update}
                      >
                        <option value="PASSPORT">Passport</option>
                        <option value="NATIONAL_ID">National ID</option>
                        <option value="DRIVERS_LICENSE">
                          Driver’s license
                        </option>
                      </select>
                    </label>

                    <label>
                      Document number
                      <input
                        required
                        minLength="4"
                        maxLength="64"
                        name="documentNumber"
                        value={form.documentNumber}
                        onChange={update}
                        placeholder="Enter your document number"
                      />
                    </label>

                  </div>
                </div>

                <div className="form-footer">
                  <span>
                    <span className="lock">⌑</span>
                    Your information is encrypted in transit
                  </span>

                  <button className="primary" disabled={busy}>
                    {busy ? 'Reviewing…' : 'Review my application'}
                    <span>→</span>
                  </button>
                </div>

              </form>
            )}

            {result && (
              <button className="secondary" onClick={reset}>
                Start another application
              </button>
            )}

            {pinDone && (
              <div className="pin-success">
                <div className="success-icon">✓</div>

                <span className="step-label">
                  SETUP COMPLETE
                </span>

                <h2>Your PIN is ready.</h2>

                <p>
                  Your new PIN is saved securely.
                  You can now use your virtual card.
                </p>

                <button className="primary" onClick={reset}>
                  Done <span>→</span>
                </button>
              </div>
            )}

          </section>

          <aside className="side-column">

            <div className="side-card pin-card">
              <div className="side-icon">⌁</div>

              <span className="step-label">
                ALREADY APPROVED?
              </span>

              <h2>
                Set up your
                <br />
                card PIN.
              </h2>

              <p>
                Use your card number, initial PIN and identity
                document to create a new PIN for your first login.
              </p>

              {!pinDone && (
                <form className="pin-form" onSubmit={changePin}>

                  <label>
                    Card number
                    <input
                      required
                      inputMode="numeric"
                      maxLength="16"
                      name="cardNumber"
                      value={pinForm.cardNumber}
                      onChange={updatePin}
                      placeholder="16 digit card number"
                    />
                  </label>

                  <div className="fields two">

                    <label>
                      Initial PIN
                      <input
                        required
                        type="password"
                        inputMode="numeric"
                        maxLength="4"
                        name="initialPin"
                        value={pinForm.initialPin}
                        onChange={updatePin}
                        placeholder="••••"
                      />
                    </label>

                    <label>
                      Document number
                      <input
                        required
                        name="documentNumber"
                        value={pinForm.documentNumber}
                        onChange={updatePin}
                        placeholder="Identity document"
                      />
                    </label>

                    <label>
                      New PIN
                      <input
                        required
                        type="password"
                        inputMode="numeric"
                        maxLength="4"
                        name="newPin"
                        value={pinForm.newPin}
                        onChange={updatePin}
                        placeholder="4 digits"
                      />
                    </label>

                    <label>
                      Confirm new PIN
                      <input
                        required
                        type="password"
                        inputMode="numeric"
                        maxLength="4"
                        name="confirmationPin"
                        value={pinForm.confirmationPin}
                        onChange={updatePin}
                        placeholder="4 digits"
                      />
                    </label>

                  </div>

                  <button className="dark-button" disabled={busy}>
                    {busy ? 'Saving…' : 'Change my PIN'}
                    <span>→</span>
                  </button>

                </form>
              )}

              {pinDone && (
                <p className="pin-inline-success">
                  PIN changed successfully.
                  An audit record has been saved.
                </p>
              )}

            </div>

            <div className="trust-card">
              <div className="trust-icon">✳</div>

              <div>
                <strong>Built around your security</strong>

                <p>
                  Your PIN is stored as a one-way hash.
                  We never write PINs to audit records.
                </p>
              </div>
            </div>

            <div className="rate-card">
              <span>YOUR APPLICATION, AT A GLANCE</span>

              <div className="rate-row">
                <b>500</b>
                <span>Platinum</span>
                <strong>$40,000</strong>
              </div>

              <div className="rate-row">
                <b>300</b>
                <span>Gold</span>
                <strong>$20,000</strong>
              </div>

              <div className="rate-row">
                <b>150</b>
                <span>Visa</span>
                <strong>$10,000</strong>
              </div>

              <div className="rate-row muted">
                <b>50</b>
                <span>Additional documents</span>
                <strong>—</strong>
              </div>

            </div>

          </aside>

        </div>
      </main>

      <footer>
        <span>
          © 2025 Northstar Financial · Demo application
        </span>

        <span>
          Need help?{' '}
          <a href="mailto:support@example.com">
            Contact support
          </a>
        </span>
      </footer>

    </div>
  );
}

export default App;
