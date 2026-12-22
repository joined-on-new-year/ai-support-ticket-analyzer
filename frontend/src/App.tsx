import { useEffect, useState } from 'react';
import { Loader2 } from 'lucide-react';
import { clearAuthHeader, fetchCurrentUser, restoreAuthHeader } from './api/client';
import { Navbar } from './components/Navbar';
import { DashboardPage } from './pages/DashboardPage';
import { LoginPage } from './pages/LoginPage';
import { TicketAnalyzerPage } from './pages/TicketAnalyzerPage';
import type { UserSummary } from './types/ticket';

export function App() {
  const [user, setUser] = useState<UserSummary | null>(null);
  const [checkingSession, setCheckingSession] = useState(true);
  const [selectedTicketId, setSelectedTicketId] = useState<number | null>(null);

  useEffect(() => {
    const restore = async () => {
      const header = restoreAuthHeader();
      if (!header) {
        setCheckingSession(false);
        return;
      }
      try {
        const currentUser = await fetchCurrentUser();
        setUser(currentUser);
      } catch {
        clearAuthHeader();
        setUser(null);
      } finally {
        setCheckingSession(false);
      }
    };
    void restore();
  }, []);

  const handleLogout = () => {
    clearAuthHeader();
    setUser(null);
    setSelectedTicketId(null);
  };

  if (checkingSession) {
    return (
      <div className="flex min-h-screen items-center justify-center gap-2 bg-slate-50 text-sm text-slate-600">
        <Loader2 className="h-5 w-5 animate-spin" />
        Restoring session...
      </div>
    );
  }

  if (!user) {
    return <LoginPage onLoginSuccess={(authenticatedUser) => setUser(authenticatedUser)} />;
  }

  return (
    <div className="min-h-screen bg-slate-50">
      <Navbar
        user={user}
        onLogout={handleLogout}
        onGoHome={() => setSelectedTicketId(null)}
      />

      <main className="mx-auto max-w-7xl px-4 py-6 sm:px-6 lg:px-8">
        {selectedTicketId === null ? (
          <DashboardPage onOpenTicket={(id) => setSelectedTicketId(id)} />
        ) : (
          <TicketAnalyzerPage
            ticketId={selectedTicketId}
            onBack={() => setSelectedTicketId(null)}
          />
        )}
      </main>
    </div>
  );
}

export default App;
