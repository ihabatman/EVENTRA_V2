create table inventory_items (
 id bigint primary key auto_increment, public_id varchar(36) not null unique, owner_name varchar(160) not null,
 item_name varchar(160) not null, quantity_available integer not null, qr_reference varchar(120), active boolean not null default true,
 created_by bigint not null, created_at timestamp not null default current_timestamp,
 constraint fk_inventory_item_creator foreign key(created_by) references accounts(id)
);
create table borrow_requests (
 id bigint primary key auto_increment, public_id varchar(36) not null unique, event_id bigint not null, department_id bigint not null,
 item_id bigint not null, quantity integer not null, purpose varchar(1000) not null, requester_account_id bigint not null,
 request_status varchar(30) not null, created_at timestamp not null default current_timestamp, version bigint not null default 0,
 constraint fk_borrow_event foreign key(event_id) references events(id), constraint fk_borrow_department foreign key(department_id) references event_departments(id),
 constraint fk_borrow_item foreign key(item_id) references inventory_items(id), constraint fk_borrow_requester foreign key(requester_account_id) references accounts(id)
);
create table borrow_decisions (
 id bigint primary key auto_increment, public_id varchar(36) not null unique, request_id bigint not null unique,
 decision varchar(20) not null, reason varchar(1000) not null, decided_by bigint not null, decided_at timestamp not null default current_timestamp,
 constraint fk_borrow_decision_request foreign key(request_id) references borrow_requests(id), constraint fk_borrow_decider foreign key(decided_by) references accounts(id)
);
create index idx_borrow_event_department on borrow_requests(event_id,department_id,request_status);
