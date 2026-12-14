create table visitor_qr_instances (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    event_id bigint not null,
    token_hash varchar(64) not null unique,
    opens_at timestamp not null,
    closes_at timestamp not null,
    qr_status varchar(20) not null,
    created_by bigint not null,
    created_at timestamp not null default current_timestamp,
    constraint fk_visitor_qr_event foreign key (event_id) references events(id),
    constraint fk_visitor_qr_creator foreign key (created_by) references accounts(id)
);

create table visitor_check_in_submissions (
    id bigint primary key auto_increment,
    public_id varchar(36) not null unique,
    qr_instance_id bigint not null,
    submitted_at timestamp not null default current_timestamp,
    constraint fk_visitor_submission_qr foreign key (qr_instance_id) references visitor_qr_instances(id)
);

create index idx_visitor_qr_event_status on visitor_qr_instances(event_id, qr_status);
create index idx_visitor_submissions_qr_time on visitor_check_in_submissions(qr_instance_id, submitted_at);
