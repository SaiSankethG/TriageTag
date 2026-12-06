-- V13: visitor count for the public pages (6 Dec 2026). One row per UTC day and page, holding a counter.
-- Nothing about the visitor is stored: no IP, no cookie, no user agent. The page's script counts one visit per
-- browser, page and day (it remembers that in localStorage), so reloads don't count again.
CREATE TABLE site_visit (
    day    date        NOT NULL,                                       -- UTC day
    page   varchar(20) NOT NULL CHECK (page IN ('home', 'reports', 'guide')),
    visits bigint      NOT NULL,
    PRIMARY KEY (day, page)
);
