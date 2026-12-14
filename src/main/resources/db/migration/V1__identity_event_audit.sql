create table accounts (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    email varchar(254) not null unique,
    display_name varchar(120) not null,
    password_hash varchar(255) not null,
    account_status varchar(30) not null,
    force_password_change boolean not null default true,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp
);

create table events (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    title varchar(150) not null,
    venue varchar(150) not null,
    proposed_date date not null,
    status varchar(30) not null,
    created_by bigint,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp,
    constraint fk_events_created_by foreign key (created_by) references accounts(id)
);

create table event_assignments (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    event_id bigint not null,
    account_id bigint not null,
    assignment_role varchar(40) not null,
    active boolean not null default true,
    assigned_at timestamp not null default current_timestamp,
    unique (event_id, account_id, assignment_role),
    constraint fk_event_assignments_event foreign key (event_id) references events(id),
    constraint fk_event_assignments_account foreign key (account_id) references accounts(id)
);

create table audit_events (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    actor_account_id bigint,
    event_id bigint,
    action_type varchar(80) not null,
    resource_type varchar(80) not null,
    resource_public_id varchar(36),
    outcome varchar(30) not null,
    occurred_at timestamp not null default current_timestamp,
    constraint fk_audit_actor foreign key (actor_account_id) references accounts(id),
    constraint fk_audit_event foreign key (event_id) references events(id)
);

create index idx_event_assignments_account_active on event_assignments(account_id, active);
create index idx_audit_events_event_time on audit_events(event_id, occurred_at);

