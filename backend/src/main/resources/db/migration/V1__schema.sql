create table articles (
    id             bigserial primary key,
    title          varchar(200) not null,
    slug           varchar(255) unique,
    summary        varchar(500),
    content        text,
    author         varchar(120) not null,
    category       varchar(20)  not null,
    status         varchar(20)  not null,
    featured       boolean      not null default false,
    hero_image_url varchar(500),
    published_at   timestamp,
    version        bigint,
    created_at     timestamp,
    updated_at     timestamp
);

create index idx_articles_category on articles (category);
create index idx_articles_status   on articles (status);
create index idx_articles_published_at on articles (published_at);

create table app_users (
    id       bigserial primary key,
    username varchar(60)  not null unique,
    password varchar(100) not null,
    role     varchar(20)  not null
);
