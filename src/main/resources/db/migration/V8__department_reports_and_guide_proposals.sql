create table department_reports (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    event_id bigint not null,
    department_id bigint not null,
    title varchar(180) not null,
    summary text not null,
    outcomes text not null,
    challenges text not null,
    recommendations text not null,
    created_by bigint not null,
    created_at timestamp not null default current_timestamp,
    constraint fk_report_event foreign key (event_id) references events(id),
    constraint fk_report_department foreign key (department_id) references event_departments(id),
    constraint fk_report_creator foreign key (created_by) references accounts(id)
);

create table report_task_evidence (
    id bigint primary key auto_increment,
    report_id bigint not null,
    task_public_id varchar(36) not null,
    task_title varchar(180) not null,
    task_status varchar(30) not null,
    unique (report_id, task_public_id),
    constraint fk_evidence_report foreign key (report_id) references department_reports(id)
);

create table guide_change_proposals (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    source_report_id bigint not null,
    proposed_content text not null,
    reason text not null,
    proposal_status varchar(30) not null,
    created_by bigint not null,
    created_at timestamp not null default current_timestamp,
    constraint fk_guide_proposal_report foreign key (source_report_id) references department_reports(id),
    constraint fk_guide_proposal_creator foreign key (created_by) references accounts(id)
);

create index idx_reports_event_department on department_reports(event_id, department_id);
create index idx_guide_proposals_report on guide_change_proposals(source_report_id);
