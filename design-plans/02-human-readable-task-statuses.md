# Present task statuses as readable interface language

Written against: unavailable (repository has no Git metadata)

## Evidence chain

- Surface: `/committee`, Task board filter and per-task status selector
- Problem: the selectors display API enum values such as `NOT_STARTED` and `IN_PROGRESS`, while the same filter uses the human-readable label “All statuses.”
- Design evidence: `DESIGN.md` requires clear operational dashboards with low cognitive load; `frontend/src/features/tasks/TaskBoard.tsx` is the rendered owner of both status selectors.
- Owner: `frontend/src/features/tasks/TaskBoard.tsx`
- Scope and affected surfaces: task-board filter and every task-card status selector.
- Uncertainty: None. The API values remain unchanged; only visible option text changes.

## Design decision

Introduce one typed display-label map beside the existing `statuses` array and use it for both selectors. Keep enum values in each `<option value>` so filtering and status mutations continue using the backend contract.

## Reuse

- Existing type: `TaskStatus` from `frontend/src/features/tasks/taskApi.ts`
- Existing owner: the `statuses` array in `frontend/src/features/tasks/TaskBoard.tsx`
- Exemplar: the existing “All statuses” option demonstrates sentence-style interface language.

No new formatter utility is needed because this correction is limited to the closed `TaskStatus` set.

## Changes

1. `frontend/src/features/tasks/TaskBoard.tsx`
   - Change: add `const statusLabels: Record<TaskStatus, string>` with `Not started`, `In progress`, `Blocked`, and `Completed`.
   - Change: render `<option value={status}>{statusLabels[status]}</option>` in the filter and task-card selectors.
   - Preserve: enum values, filter state, mutation payloads, selected values, labels, and empty-filter messaging.
   - Verify: the UI never exposes underscores while network-facing values remain unchanged.
2. `frontend/src/features/tasks/TaskBoard.test.tsx`
   - Change: assert that “Not started” and “In progress” are visible option labels.
   - Change: select the readable “In progress” option and verify the callback/filter still operates on `IN_PROGRESS`.
   - Preserve: the existing task visibility assertion.
   - Verify: presentation and API-value behavior are protected independently.

## Scope

- Inherit: both status selectors in the task board.
- Verify: empty board, filtered board, all four task states, and status-change callback.
- Exclude: priority labels, backend enum names, database values, history records, status colors, and new workflow states.

## Validation

- Product: open a populated task board, filter by “In progress,” then change a task status; expected result is readable copy with the same saved backend state.
- Interface: verify all four labels in both selectors and ensure the selected option remains stable after data refresh.
- System: confirm there is one task-status label map and no duplicate string replacement logic.
- Repository: `Set-Location frontend; npm test -- --run src/features/tasks/TaskBoard.test.tsx; npm run lint; npm run build` → focused test, lint, and production build pass.

## Stop conditions

- Stop if the backend begins supplying localized status labels or a current shared enum-label owner is discovered elsewhere in the rendered task path.

## Design documentation

- After acceptance and validation: none; this is an interface-copy correction within the existing low-cognitive-load goal.
