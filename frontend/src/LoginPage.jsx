
import { useState } from 'react';
import './LoginPage.css';

function LoginPage({ onLogin }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');

  function handleLogin(event) {
    event.preventDefault();

    if (!email.trim() || !password.trim()) {
      setError('Please fill in all fields.');
      return;
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      setError('Please enter a valid email address.');
      return;
    }

    setError('');
    onLogin();
  }

  return (
    <div className="login-wrapper">

      <header className="login-header">
        <div className="login-brand">
          <div className="login-brand-icon">N</div>
          <span>northstar<span className="login-dot">.</span></span>
        </div>

        <div className="login-secure">
          <span>●</span> SECURE CUSTOMER PORTAL
        </div>
      </header>

      <main className="login-main">

        <div className="login-intro">
          <span className="login-tag">WELCOME TO NORTHSTAR</span>
          <h1>Your financial journey starts here.</h1>
          <p>
            Access your account and manage your credit card
            application with confidence.
          </p>
        </div>

        <section className="login-panel">

          <div className="login-panel-heading">
            <div className="login-user-icon">N</div>
            <h2>Welcome back</h2>
            <p>Enter your details to continue.</p>
          </div>

          <form onSubmit={handleLogin}>

            <div className="login-field">
              <label htmlFor="login-email">Email address</label>

              <input
                id="login-email"
                type="email"
                placeholder="Enter your email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                autoComplete="email"
              />
            </div>

            <div className="login-field">
              <label htmlFor="login-password">Password</label>

              <div className="login-password-wrapper">
                <input
                  id="login-password"
                  type={showPassword ? 'text' : 'password'}
                  placeholder="Enter your password"
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  autoComplete="current-password"
                />

                <button
                  type="button"
                  className="login-show-btn"
                  onClick={() => setShowPassword(!showPassword)}
                >
                  {showPassword ? 'Hide' : 'Show'}
                </button>
              </div>
            </div>

            {error && (
              <div className="login-error">
                {error}
              </div>
            )}

            <button type="submit" className="login-submit-btn">
              Sign in <span>→</span>
            </button>

          </form>

          <div className="login-divider">
            <span>SECURE ACCESS</span>
          </div>

          <p className="login-security-note">
            Your information is protected with secure
            application technology.
          </p>

        </section>

      </main>

      <footer className="login-bottom">
        <span>© 2026 Northstar Financial</span>
        <span>Secure · Simple · Reliable</span>
      </footer>

    </div>
  );
}

export default LoginPage;
