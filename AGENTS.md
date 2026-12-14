# Project Instructions for Codex

## Working method
- Inspect relevant files and existing conventions before editing.
- For unclear features, use available Grill Me skills to resolve important ambiguities. Do not ask already-answered questions.
- For substantial changes, use Superpowers planning/testing methods where available, and make small verifiable increments.
- Use Ponytail principles: prefer reuse and minimal necessary changes, without weakening tests, validation, accessibility, or security.
- Apply Anti-Slop checks to UI, copy and comments; use Dembrandt UX/design-system skills for user-facing changes when available.
- Use Lean REA only for authorized reverse-engineering or unfamiliar binary investigations; label observed, inferred and unknown findings.
- Use Cloudflare Security Audit when requested for a security review. A full audit requires suitable sandboxing and independent validation. Do not report unverified vulnerabilities as confirmed.

## Editing rules
- Do not change unrelated modules or introduce speculative features.
- Preserve existing architecture and naming conventions unless a documented reason warrants change.
- Avoid new libraries without checking existing options and explaining costs.
- Use parameterized database queries; enforce authorization on the server, not only in the UI.
- Never commit secrets, tokens, passwords, or private student data.
- Keep external network access and destructive operations subject to explicit approval.
- Write focused tests for branching logic, validation, role-based actions, and data changes.

## Project defaults (verify against current repository)
- Intended stack: Java backend and MySQL database; web interface and mobile companion application for event-related functionality.
- Role-based access may include participants, committee members, leaders and organizers.
- Business areas may include events, customizable committees, tasks, equipment/inventory borrowing approvals, QR attendance, seating sections, reporting and onboarding.
- These are context hints, not permission to implement every module.

## Every completed task should report
1. What changed and why. 
2. Tests actually run, with results.
3. Tests or audits not run, and why.
4. Security/UX concerns and assumptions.
5. Recommended next small step.

## Precedence
Direct user requirements and documented repository decisions outrank optional style preferences. Never let a skill's brevity or design rules override safety, correctness or academic constraints.
