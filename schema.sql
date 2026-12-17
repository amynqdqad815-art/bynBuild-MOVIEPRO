create table series (id uuid primary key default gen_random_uuid(), title text not null, description text default '',
  poster_url text, year int, rating numeric(3,1), created_at timestamptz default now());
create table seasons (id uuid primary key default gen_random_uuid(),
  series_id uuid not null references series on delete cascade, number int not null, unique(series_id, number));
create table episodes (id uuid primary key default gen_random_uuid(),
  season_id uuid not null references seasons on delete cascade, number int not null, title text not null,
  thumb_url text, duration_min int, video_url text not null, subtitle_url text, unique(season_id, number));
alter table series enable row level security;
alter table seasons enable row level security;
alter table episodes enable row level security;
create policy read_series on series for select using (true);
create policy read_seasons on seasons for select using (true);
create policy read_episodes on episodes for select using (true);
grant select on series, seasons, episodes to anon;
