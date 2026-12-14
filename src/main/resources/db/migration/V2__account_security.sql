create table account_roles (
    account_id bigint not null,
    role_name varchar(40) not null,
    primary key (account_id, role_name),
    constraint fk_account_roles_account foreign key (account_id) references accounts(id)
);

create index idx_accounts_status_email on accounts(account_status, email);
