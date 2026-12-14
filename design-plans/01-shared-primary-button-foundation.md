# Restore consistent primary-button layout across EVENTRA

Written against: unavailable (repository has no Git metadata)

## Evidence chain

- Surface: `/login`, `/`, `/committee`, and every React screen rendering `primary-button`
- Problem: `frontend/src/features/auth/auth.css` globally assigns `width: 100%` and `margin-top: 1.5rem` to `.primary-button`, although those layout values belong to the login card. Application buttons inherit the login layout. `.fit-button` only resets width and therefore leaves the login margin on page-heading and form actions.
- Design evidence: `DESIGN.md` requires clear operational dashboards with low cognitive load; `frontend/src/styles/global.css` owns shared button and layout classes; `frontend/src/features/auth/auth.css` owns the login composition.
- Owner: `frontend/src/styles/global.css` for the shared button appearance; `frontend/src/features/auth/auth.css` for login-only sizing and spacing.
- Scope and affected surfaces: login, event dashboard, proposal forms, committee management, task creation, attendance, inventory, reports, administration, and public check-in.
- Uncertainty: No visual-regression framework exists, so spacing must be checked manually at representative desktop and mobile widths.

## Design decision

Move the reusable primary-button appearance into the global stylesheet and scope full-width/login spacing to `.auth-card .primary-button`. Make `.fit-button` explicitly reset both width and top margin. This retains EVENTRA's existing forest/sage/cream identity while preventing one surface's composition rules from leaking into all other workflows.

## Reuse

- Existing tokens: `--forest-700`, `--forest-900`, `--radius-sm`, `--cream-50`
- Existing variants: `.primary-button`, `.fit-button`
- Exemplar: `.public-card .primary-button` in `frontend/src/styles/global.css` already applies full width at the composition level.

No new component or dependency is required.

## Changes

1. `frontend/src/styles/global.css`
   - Change: define the shared `.primary-button`, hover, and disabled appearance here without layout-specific width or top margin.
   - Change: update `.fit-button` to set `width: auto`, `margin-top: 0`, and `justify-self: start`.
   - Preserve: current colors, font weight, focus outline, disabled feedback, padding, and radius.
   - Verify: primary actions in page headings and forms align with adjacent content without an inherited 1.5rem top gap.
2. `frontend/src/features/auth/auth.css`
   - Change: replace the global `.primary-button` layout declarations with `.auth-card .primary-button { width: 100%; margin-top: 1.5rem; }`.
   - Preserve: the login submit button remains full width and separated from the password field.
   - Verify: login appearance remains unchanged while non-login actions no longer inherit login layout.
3. `frontend/src/app/layout/AppShell.test.tsx` and representative feature tests
   - Change: retain existing behavior tests; add no brittle class-string assertions unless a test is needed to protect the intended variant assignment.
   - Preserve: keyboard landmarks, event scope, sign-out, and feature behavior.
   - Verify: tests continue to exercise the same actions after the CSS ownership correction.

## Scope

- Inherit: all current and future `.primary-button` consumers receive the shared visual appearance.
- Verify: Login, Dashboard/Create Event, Committee/Create Department, Task/Create Task, and public check-in submit action.
- Exclude: brand recoloring, typography replacement, navigation redesign, new icons, and functional workflow changes.

## Validation

- Product: sign in, create a draft event, open Committee, and inspect create actions; expected result is unchanged behavior with deliberate, locally owned button sizing.
- Interface: inspect `/login`, `/`, and `/committee` at 1440px, 768px, and 320px widths; check default, hover, focus-visible, and disabled states.
- System: confirm `auth.css` no longer owns a global `.primary-button` appearance and no parallel button class is introduced.
- Repository: `Set-Location frontend; npm test -- --run; npm run lint; npm run build` → all tests, lint, and production build pass.

## Stop conditions

- Stop if another stylesheet or runtime theme is proven to be the authoritative button owner, or if moving the shared rule changes a deliberately documented surface exception.

## Design documentation

- After acceptance and validation: update `DESIGN.md` to record that shared button appearance belongs to global styles and full-width behavior belongs to the consuming composition.
