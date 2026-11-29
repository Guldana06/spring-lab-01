create table app_user (
                          id            bigserial primary key,
                          username      varchar(60)  not null unique,
                          password_hash varchar(100) not null,
                          enabled       boolean      not null default true
);

create table user_role (
                           user_id bigint      not null references app_user (id),
                           role    varchar(20) not null,
                           primary key (user_id, role)
);

create table tasks (
                       id         bigserial primary key,
                       title      varchar(255) not null,
                       completed  boolean      not null default false,
                       created_at timestamp
);

insert into app_user (username, password_hash) values
                                                   ('user',  '$2a$10$8cu7wrtaqqiuMHIvivBfzenf/.LmSXWW/iobBXe/rbreL4L6zNQMK'),
                                                   ('admin', '$2a$10$3UXI7gthZvE2EYaGFOGrvucJIML2/KchT0sVnFjF0MVhWzkX5lesm');

insert into user_role (user_id, role)
select id, 'USER' from app_user;

insert into user_role (user_id, role)
select id, 'ADMIN' from app_user where username = 'admin';