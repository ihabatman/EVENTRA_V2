# Standardize the Logistics department name

Written against: unavailable (repository has no Git metadata)

## Evidence chain

- Surface: `/committee`, Program Director department controls
- Problem: the quick action is labelled “Logistic,” but it creates and detects the department name “Logistics,” producing “Logistic added” beside a “Logistics” department card.
- Design evidence: the contradiction exists within the same task in `frontend/src/features/committee/CommitteePage.tsx`; existing department data and tests use “Logistics.”
- Owner: `commonDepartments` in `frontend/src/features/committee/CommitteePage.tsx`
- Scope and affected surfaces: Logistics quick-add button and its disabled/added state.
- Uncertainty: None for the interface correction. Existing backend/default-template records already use “Logistics.”

## Design decision

Use “Logistics” as both the visible label and submitted department name. This aligns the action, disabled state, card heading, existing default template, and stored name without changing API behavior.

## Reuse

- Existing name: `Logistics` in the common-department value, default template, test fixtures, and department cards.
- Existing owner: `commonDepartments` in `frontend/src/features/committee/CommitteePage.tsx`
- Exemplar: Taskforce, Protocol, Welfare, and Technical already use the same visible and submitted name.

No new naming abstraction is required.

## Changes

1. `frontend/src/features/committee/CommitteePage.tsx`
   - Change: set the first common-department entry to `{ label: 'Logistics', name: 'Logistics' }`.
   - Preserve: duplicate detection, submitted API value, button disabled state, ordering, and role-based visibility.
   - Verify: an absent department shows “Add Logistics”; an existing department shows “Logistics added.”
2. `frontend/src/features/committee/CommitteePage.test.tsx`
   - Change: add coverage for the absent and existing Logistics states.
   - Change: verify clicking “Add Logistics” submits `Logistics`.
   - Preserve: Taskforce/custom creation, appointment, assignment, and protected removal tests.
   - Verify: button text and callback payload cannot diverge again.

## Scope

- Inherit: Program Director department quick actions.
- Verify: event with no departments, event with existing Logistics, and default-template output.
- Exclude: renaming existing database records, changing the backend default template, other department names, portfolio governance, and proposal committee-arrangement copy.

## Validation

- Product: open Committee as a Program Director for events with and without Logistics; expected result is consistent “Logistics” terminology and no duplicate quick-add action.
- Interface: verify button labels, disabled state, department card heading, and accessible names.
- System: confirm the visible label and submitted value have one spelling in the common-department definition.
- Repository: `Set-Location frontend; npm test -- --run src/features/committee/CommitteePage.test.tsx; npm run lint; npm run build` → focused test, lint, and production build pass.

## Stop conditions

- Stop if an approved project document explicitly requires the singular department name “Logistic”; resolve that terminology decision before changing stored or visible names.

## Design documentation

- After acceptance and validation: record “Logistics” as the canonical department label in `DESIGN.md` only if the project team wants department terminology governed there.
