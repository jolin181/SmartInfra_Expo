import { useState, useEffect } from 'react';
import { Building2 } from 'lucide-react';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import Login from './components/auth/Login';
import Register from './components/auth/Register';
import OfficialDashboard from './components/official/OfficialDashboard';
import CitizenDashboard from './components/citizen/CitizenDashboard';
import ChatWidget from './components/shared/ChatWidget';
import { Loader2 } from 'lucide-react';

function AppContent() {
  const { user, loading } = useAuth();
  const [showRegister, setShowRegister] = useState(false);
  const [showSplash, setShowSplash] = useState(true);
  const [fadeOut, setFadeOut] = useState(false);

  // display a splash screen at startup and fade it to reveal login
  useEffect(() => {
    const t1 = setTimeout(() => setFadeOut(true), 2000);
    const t2 = setTimeout(() => setShowSplash(false), 2500);
    return () => {
      clearTimeout(t1);
      clearTimeout(t2);
    };
  }, []);

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center" style={{ background: '#EDF4FF' }}>
        <div className="text-center">
          <Loader2 className="w-12 h-12 text-emerald-500 animate-spin mx-auto mb-4" />
          <p className="text-slate-400">Loading SmartInfra...</p>
        </div>
      </div>
    );
  }

  if (showSplash) {
    return (
      <div
        className={`fixed inset-0 flex flex-col items-center justify-center z-50 ${
          fadeOut ? 'opacity-0 scale-95' : 'opacity-100 scale-100'
        }`}
        style={{
          background: 'linear-gradient(160deg, #FFFFFF 0%, #EDF4FF 50%, #E0EEFF 100%)',
          transition: 'all 0.7s cubic-bezier(0.22, 1, 0.36, 1)',
        }}
      >
        <Building2 className="w-20 h-20 text-emerald-500 mb-4 animate-pulse" />
        <h1 className="text-6xl font-extrabold tracking-wide" style={{ color: '#007AFF', textShadow: '0 4px 24px rgba(0,122,255,0.2)' }}>
          SmartInfra
        </h1>
      </div>
    );
  }

  if (!user) {
    return showRegister ? (
      <Register onToggle={() => setShowRegister(false)} />
    ) : (
      <Login onToggle={() => setShowRegister(true)} />
    );
  }

  if (user.role === 'official' || user.role === 'superadmin') {
    return (
      <>
        <OfficialDashboard />
        <ChatWidget />
      </>
    );
  }

  return (
    <>
      <CitizenDashboard />
      <ChatWidget />
    </>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  );
}
