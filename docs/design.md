# Design

## Look and feel

Calm and warm, like a paper ledger rather than a trading terminal. All tokens live in
`frontend/src/styles.css` (`:root`), with a dark set under the dark theme.

| Token | Light | Use |
|---|---|---|
| `--bg` / `--surface` | `#faf9f5` / `#ffffff` | page / cards |
| `--primary` | `#ad5333` (terracotta; was `#c15f3c`, deepened one shade for 4.5:1 text contrast) | main actions, focus ring |
| `--accent` | `#5e8f8a` (teal) | secondary highlights |
| `--good` / `--warn` / `--bad` | `#2e7d4f` / `#a86414` / `#b3261e` | under budget / close / over |
| `--radius` | 16px (10px small) | cards, inputs |

- **Type:** Source Serif 4 for headings and money figures (tabular numbers), the system sans for body text.
- **Motion:** short eased transitions (`--ease`). A `prefers-reduced-motion` block turns them down.
- **Themes:** light and dark (`theme.jsx`).

## Layout

Responsive single-page app. Phones get a bottom tab bar (`--tabbar-h: 64px`) and laptops a sidebar.
It installs as a PWA, and the service worker caches the app shell only, never `/api` responses.

## Key screens (`frontend/src/pages`)

| Screen | Purpose |
|---|---|
| Login / Register | Email + password; register also takes salary and optional profile fields |
| Dashboard | Month at a glance: salary, EMIs, spending, what is left |
| Today | Daily tracker: today's allowance, spent, remaining, day note, UPI pay hand-off |
| Expenses | Log, filter and edit expenses; month summary by category |
| EMIs | Loans with EMI, instalments left and outstanding principal |
| Guidance | Safety profile (savings, dependents, insurance), rules-first allocation, warnings and actions, AI mode note, disclaimer |
| Profile | Salary, risk profile and other profile fields, password |

Screens for portfolio and notifications show *Coming soon* until those services exist.
