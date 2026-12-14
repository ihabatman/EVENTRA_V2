create index idx_events_status_date on events(status, proposed_date);
create index idx_event_assignments_event_account_active on event_assignments(event_id, account_id, active);
