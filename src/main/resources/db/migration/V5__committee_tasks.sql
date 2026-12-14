create table event_departments (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    event_id bigint not null,
    name varchar(120) not null,
    template_key varchar(80) not null,
    created_at timestamp not null default current_timestamp,
    unique (event_id, template_key),
    constraint fk_department_event foreign key (event_id) references events(id)
);

create table committee_memberships (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    department_id bigint not null,
    account_id bigint not null,
    membership_role varchar(40) not null,
    appointed_by bigint not null,
    active boolean not null default true,
    appointed_at timestamp not null default current_timestamp,
    unique (department_id, account_id, membership_role),
    constraint fk_membership_department foreign key (department_id) references event_departments(id),
    constraint fk_membership_account foreign key (account_id) references accounts(id),
    constraint fk_membership_actor foreign key (appointed_by) references accounts(id)
);

create table event_tasks (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    event_id bigint not null,
    department_id bigint not null,
    title varchar(180) not null,
    description text not null,
    due_date date not null,
    priority varchar(20) not null,
    task_status varchar(30) not null,
    accountable_account_id bigint not null,
    created_by bigint not null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp,
    constraint fk_task_event foreign key (event_id) references events(id),
    constraint fk_task_department foreign key (department_id) references event_departments(id),
    constraint fk_task_accountable foreign key (accountable_account_id) references accounts(id),
    constraint fk_task_creator foreign key (created_by) references accounts(id)
);

create table task_collaborators (
    task_id bigint not null,
    account_public_id varchar(36) not null,
    primary key (task_id, account_public_id),
    constraint fk_task_collaborator_task foreign key (task_id) references event_tasks(id)
);

create table task_history (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    task_id bigint not null,
    action_type varchar(40) not null,
    from_status varchar(30),
    to_status varchar(30) not null,
    actor_account_id bigint not null,
    occurred_at timestamp not null default current_timestamp,
    constraint fk_task_history_task foreign key (task_id) references event_tasks(id),
    constraint fk_task_history_actor foreign key (actor_account_id) references accounts(id)
);

create index idx_departments_event on event_departments(event_id);
create index idx_tasks_department_status on event_tasks(department_id, task_status);
create index idx_task_history_timeline on task_history(task_id, occurred_at);
