import { useState, type FormEvent } from 'react';
import { AlertCircle, Loader2, Lock, Ticket, User } from 'lucide-react';
import { extractErrorMessage, fetchCurrentUser, setAuthHeader, clearAuthHeader } from '../api/client';
import type { UserSummary } from '../types/ticket';

interface LoginPageProps {
  onLoginSuccess: (user: UserSummary) => void;
}

export function LoginPage({ onLoginSuccess }: LoginPageProps) {
  const [username, setUsername] = useState('alice');
  const [password, setPassword] = useState('agent123');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      setAuthHeader(username.trim(), password);
      const user = await fetchCurrentUser();
      onLoginSuccess(user);
    } catch (err) {
      clearAuthHeader();
      setError(extractErrorMessage(err) || 'Invalid username or password.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-slate-50 px-4">
      <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
        <div className="mb-6 flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-slate-900 text-white">
            <Ticket className="h-6 w-6" />
          </div>
          <div>
            <h1 className="text-lg font-bold text-slate-900">AI Support Ticket Analyzer</h1>
            <p className="text-xs text-slate-500">Sign in with your support agent credentials</p>
          </div>
        </div>

        {error && (
          <div className="mb-4 flex items-start gap-2 rounded-lg border border-red-200 bg-red-50 px-3 py-2.5 text-sm text-red-700">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label htmlFor="username" className="mb-1 block text-xs font-semibold text-slate-700">
              Username
            </label>
            <div className="relative">
              <User className="absolute top-2.5 left-3 h-4 w-4 text-slate-400" />
              <input
                id="username"
                type="text"
                required
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                className="w-full rounded-lg border border-slate-300 py-2 pr-3 pl-9 text-sm text-slate-900 outline-none focus:border-slate-900 focus:ring-1 focus:ring-slate-900"
                placeholder="alice"
              />
            </div>
          </div>

          <div>
            <label htmlFor="password" className="mb-1 block text-xs font-semibold text-slate-700">
              Password
            </label>
            <div className="relative">
              <Lock className="absolute top-2.5 left-3 h-4 w-4 text-slate-400" />
              <input
                id="password"
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="w-full rounded-lg border border-slate-300 py-2 pr-3 pl-9 text-sm text-slate-900 outline-none focus:border-slate-900 focus:ring-1 focus:ring-slate-900"
                placeholder="••••••••"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="flex w-full cursor-pointer items-center justify-center gap-2 rounded-lg bg-slate-900 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-slate-800 disabled:opacity-60"
          >
            {loading && <Loader2 className="h-4 w-4 animate-spin" />}
            {loading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <div className="mt-6 rounded-lg border border-slate-200 bg-slate-50 p-3 text-xs text-slate-600">
          <p className="font-semibold text-slate-700">Demo Seed Accounts (HTTP Basic Auth):</p>
          <p className="mt-1">
            <code className="rounded bg-white px-1.5 py-0.5 font-mono text-slate-800">alice</code> /{' '}
            <code className="rounded bg-white px-1.5 py-0.5 font-mono text-slate-800">agent123</code> (7 tickets)
          </p>
          <p className="mt-0.5">
            <code className="rounded bg-white px-1.5 py-0.5 font-mono text-slate-800">bob</code> /{' '}
            <code className="rounded bg-white px-1.5 py-0.5 font-mono text-slate-800">agent123</code> (1 ticket)
          </p>
        </div>
      </div>
    </div>
  );
}
