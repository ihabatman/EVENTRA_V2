create table proposals (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    event_id bigint not null unique,
    title varchar(180) not null,
    objectives text not null,
    start_date date not null,
    end_date date not null,
    venue varchar(180) not null,
    attendance_estimate integer not null,
    schedule_summary text not null,
    committee_arrangement text not null,
    budget_summary text not null,
    attachment_name varchar(255),
    attachment_reference varchar(500),
    updated_by bigint not null,
    updated_at timestamp not null default current_timestamp,
    constraint fk_proposal_event foreign key (event_id) references events(id),
    constraint fk_proposal_updated_by foreign key (updated_by) references accounts(id)
);

create table proposal_revisions (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    proposal_id bigint not null,
    revision_number integer not null,
    title varchar(180) not null,
    objectives text not null,
    start_date date not null,
    end_date date not null,
    venue varchar(180) not null,
    attendance_estimate integer not null,
    schedule_summary text not null,
    committee_arrangement text not null,
    budget_summary text not null,
    attachment_name varchar(255),
    attachment_reference varchar(500),
    content_hash varchar(64) not null,
    submitted_by bigint not null,
    submitted_at timestamp not null default current_timestamp,
    unique (proposal_id, revision_number),
    constraint fk_revision_proposal foreign key (proposal_id) references proposals(id),
    constraint fk_revision_submitted_by foreign key (submitted_by) references accounts(id)
);

create index idx_proposal_revisions_timeline on proposal_revisions(proposal_id, revision_number);
