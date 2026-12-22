# Frontend Walkthrough

The frontend uses **React 19 + TypeScript + Vite + Tailwind CSS v4 + Axios + Lucide React**.

## Component Tree

```text
App.tsx
├── LoginPage.tsx              (Unauthenticated state; verifies credentials via GET /api/auth/me)
└── Authenticated Shell
    ├── Navbar.tsx             (App title, signed-in agent badge, Sign Out button)
    ├── DashboardPage.tsx      (Screen 1: KPI cards, search, filters, ticket table, Open & Analyze)
    └── TicketAnalyzerPage.tsx (Screen 2: Editable ticket form, matrix preview, Analyze & Reset)
        └── AnalysisResultsPanel.tsx (Screen 3: AI results, priority comparison, confidence, Save)
```

## API Communication (`src/api/client.ts`)
- In development, Vite proxies `/api` requests to `http://localhost:8080/api` (configured in `vite.config.ts`).
- `VITE_API_BASE_URL` can override the API base URL for deployed environments.
- On login, `setAuthHeader(username, password)` encodes HTTP Basic credentials into the Axios `Authorization` header and stores it in `sessionStorage` so refreshing the tab keeps the agent signed in (clearing it on logout).
- `extractErrorMessage(err)` parses backend `ErrorResponse` payloads (including field-level validation `details`) so forms display clear, human-readable banners.

## State Management Pattern
The app intentionally uses simple React hooks (`useState`, `useEffect`, `useMemo`) with no Redux/Zustand overhead — ideal for reproducing quickly in a 4-hour assessment.

- **Screen 1 (`DashboardPage`)**: Fetches assigned tickets once on mount and computes KPI cards (`Total Assigned`, `P1 Critical`, `High Urgency`, `In Progress`) and search/filter views with `useMemo`.
- **Screen 2 (`TicketAnalyzerPage`)**: Loads the selected ticket and any previously saved analysis in parallel via `Promise.all`. Provides:
  - **Analyze Ticket** (`POST /analyze`) → displays unsaved preview in Screen 3.
  - **Save Ticket & AI Analysis** (`POST /save-analysis`) → persists updates + analysis and refreshes ticket status.
  - **Reset Analysis** (`DELETE /analysis`) → clears saved analysis while leaving the original ticket record untouched.
