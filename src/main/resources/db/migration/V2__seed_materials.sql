-- 기본 소재 분류 (CMS 에서 수정 가능)
insert into materials (code, name_ko, name_en, sort_order, created_at, updated_at) values
    ('ITY',       'ITY',    'ITY',       10, current_timestamp, current_timestamp),
    ('SILK',      '실크',   'Silk',      20, current_timestamp, current_timestamp),
    ('COTTON',    '면',     'Cotton',    30, current_timestamp, current_timestamp),
    ('POLYESTER', '폴리',   'Polyester', 40, current_timestamp, current_timestamp),
    ('RAYON',     '레이온', 'Rayon',     50, current_timestamp, current_timestamp),
    ('LINEN',     '린넨',   'Linen',     60, current_timestamp, current_timestamp),
    ('KNIT',      '니트',   'Knit',      70, current_timestamp, current_timestamp),
    ('OTHER',     '기타',   'Others',    99, current_timestamp, current_timestamp);
