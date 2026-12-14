import { Activity, BarChart3, Boxes, KeyRound, LayoutDashboard, Network, Settings, ShieldCheck } from 'lucide-react'
import type { ReactNode } from 'react'
import { useState } from 'react'
import type { FormEvent } from 'react'
import { getAccessToken, login, logout } from './api/auth'

const navigation = [
  { label: 'Overview', icon: LayoutDashboard, active: true },
  { label: 'APIs', icon: Boxes },
  { label: 'API keys', icon: KeyRound },
  { label: 'Analytics', icon: BarChart3 },
]

function App() {
  const [authenticated, setAuthenticated] = useState(Boolean(getAccessToken()))

  if (!authenticated) {
    return <LoginPage onSuccess={() => setAuthenticated(true)} />
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand"><span className="brand-mark"><Network size={18} /></span><span>Nexus<span className="brand-accent">Gate</span></span></div>
        <p className="eyebrow">CONTROL PLANE</p>
        <nav>{navigation.map(({ label, icon: Icon, active }) => <a className={active ? 'nav-item active' : 'nav-item'} href={`#${label.toLowerCase()}`} key={label}><Icon size={18} />{label}</a>)}</nav>
        <div className="sidebar-bottom"><a className="nav-item" href="#security"><ShieldCheck size={18} />Security</a><a className="nav-item" href="#settings"><Settings size={18} />Settings</a><div className="user-card"><div className="avatar">CL</div><div><strong>Chamidulakshan</strong><small>Administrator</small></div><span className="status-dot" /></div></div>
      </aside>

      <main className="main-content">
        <header className="topbar"><div><p className="breadcrumb">Workspace / Overview</p><h1>Good morning, Chamidu</h1></div><div className="topbar-actions"><span className="environment"><span className="status-dot" />Development</span><button className="icon-button" aria-label="Activity"><Activity size={18} /></button><button className="avatar large profile-button" onClick={() => { logout(); setAuthenticated(false) }} aria-label="Sign out">CL</button></div></header>
        <section className="welcome-row"><div><p className="section-kicker">PLATFORM OVERVIEW</p><h2>Your API platform at a glance.</h2><p className="muted">Monitor traffic, manage access and keep your services moving through one secure control plane.</p></div><button className="primary-button"><span>+</span> Register API</button></section>

        <section className="metric-grid"><Metric label="Total APIs" value="12" change="+2 this month" icon={<Boxes size={20} />} /><Metric label="Requests today" value="84.2K" change="+18.4% vs yesterday" icon={<Activity size={20} />} /><Metric label="Avg. latency" value="126 ms" change="-8.2% vs last week" icon={<BarChart3 size={20} />} /><Metric label="Gateway health" value="99.98%" change="All systems operational" icon={<ShieldCheck size={20} />} /></section>

        <section className="content-grid"><div className="panel traffic-panel"><div className="panel-header"><div><h3>Request traffic</h3><p className="muted">Requests across all APIs</p></div><select defaultValue="7"><option value="7">Last 7 days</option><option value="30">Last 30 days</option></select></div><div className="chart"><div className="chart-y"><span>20k</span><span>15k</span><span>10k</span><span>5k</span><span>0</span></div><div className="chart-body"><div className="grid-line" /><div className="grid-line" /><div className="grid-line" /><div className="grid-line" /><svg viewBox="0 0 700 180" preserveAspectRatio="none" className="line-chart"><defs><linearGradient id="fill" x1="0" x2="0" y1="0" y2="1"><stop offset="0%" stopColor="#62e6c4" stopOpacity=".28" /><stop offset="100%" stopColor="#62e6c4" stopOpacity="0" /></linearGradient></defs><path d="M0 140 C45 120 60 130 100 105 S160 125 200 90 S260 110 300 80 S355 93 400 62 S460 78 500 48 S560 72 600 35 S660 50 700 20 V180 H0 Z" fill="url(#fill)" /><path d="M0 140 C45 120 60 130 100 105 S160 125 200 90 S260 110 300 80 S355 93 400 62 S460 78 500 48 S560 72 600 35 S660 50 700 20" fill="none" stroke="#62e6c4" strokeWidth="3" /></svg><div className="chart-x"><span>Mon</span><span>Tue</span><span>Wed</span><span>Thu</span><span>Fri</span><span>Sat</span><span>Sun</span></div></div></div></div><div className="panel activity-panel"><div className="panel-header"><div><h3>Recent activity</h3><p className="muted">Latest platform events</p></div><a href="#activity" className="link">View all</a></div><ActivityRow title="Orders API deployed" detail="2 minutes ago" type="success" /><ActivityRow title="API key rotated" detail="18 minutes ago" type="info" /><ActivityRow title="Rate limit reached" detail="42 minutes ago" type="warning" /><ActivityRow title="Payments API updated" detail="1 hour ago" type="success" /></div></section>
      </main>
    </div>
  )
}

function LoginPage({ onSuccess }: { onSuccess: () => void }) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setLoading(true)
    try {
      await login(email, password)
      onSuccess()
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Unable to sign in')
    } finally {
      setLoading(false)
    }
  }

  return <div className="auth-shell"><div className="auth-glow" /><div className="auth-card"><div className="brand auth-brand"><span className="brand-mark"><Network size={18} /></span><span>Nexus<span className="brand-accent">Gate</span></span></div><p className="section-kicker">CONTROL PLANE</p><h1>Welcome back.</h1><p className="muted auth-copy">Sign in to manage your APIs, traffic and access policies.</p><form onSubmit={handleSubmit} className="auth-form"><label>Email address<input type="email" value={email} onChange={(event) => setEmail(event.target.value)} placeholder="you@example.com" required autoComplete="email" /></label><label>Password<input type="password" value={password} onChange={(event) => setPassword(event.target.value)} placeholder="Enter your password" required minLength={8} autoComplete="current-password" /></label>{error && <p className="form-error">{error}</p>}<button className="primary-button auth-button" disabled={loading}>{loading ? 'Signing in…' : 'Sign in'}</button></form><p className="auth-footer">NexusGate API Management Platform</p></div></div>
}

function Metric({ label, value, change, icon }: { label: string; value: string; change: string; icon: ReactNode }) { return <div className="metric-card"><div className="metric-icon">{icon}</div><p className="muted">{label}</p><strong>{value}</strong><small className="change">{change}</small></div> }
function ActivityRow({ title, detail, type }: { title: string; detail: string; type: string }) { return <div className="activity-row"><span className={`activity-dot ${type}`} /><div><strong>{title}</strong><small>{detail}</small></div></div> }

export default App
