-- Demo data around Tiaret. Re-runnable; replaces demo bins. Run after the app has started at least once:
--   sqlite3 ~/.kerbside/kerbside.db < seed.sql
.bail on
PRAGMA foreign_keys=ON;
BEGIN;
DELETE FROM bins WHERE api_key LIKE 'demo-%';
INSERT OR IGNORE INTO zones VALUES('Centre'),('Transport'),('Parks'),('Old Town'),('Leisure'),('Education'),('Medical');
INSERT OR IGNORE INTO drivers(name,phone) VALUES('Amira',''),('Karim',''),('Yacine',''),('Lina',''),('Samir','');
WITH s(i,n,z,t) AS (VALUES
(0,'Central Market','Centre','General'),
(1,'Railway Station','Transport','Recycling'),
(2,'City Park Gate','Parks','Organic'),
(3,'Riverside Walk','Parks','General'),
(4,'Old Town Square','Old Town','Glass'),
(5,'Harbour Road','Leisure','General'),
(6,'University Campus','Education','Paper'),
(7,'Hospital Entrance','Medical','Hazardous'),
(8,'Shopping Mall','Centre','Recycling'),
(9,'Sports Stadium','Leisure','General'),
(10,'Bus Terminal','Transport','Paper'),
(11,'Library Square','Education','Glass'),
(12,'Central Market North','Centre','General'),
(13,'Railway Station North','Transport','Recycling'),
(14,'City Park Gate North','Parks','Organic'),
(15,'Riverside Walk North','Parks','General'),
(16,'Old Town Square North','Old Town','Glass'),
(17,'Harbour Road North','Leisure','General'),
(18,'University Campus North','Education','Paper'),
(19,'Hospital Entrance North','Medical','Hazardous'),
(20,'Shopping Mall North','Centre','Recycling'),
(21,'Sports Stadium North','Leisure','General'),
(22,'Bus Terminal North','Transport','Paper'),
(23,'Library Square North','Education','Glass'),
(24,'Central Market South','Centre','General'),
(25,'Railway Station South','Transport','Recycling'),
(26,'City Park Gate South','Parks','Organic'),
(27,'Riverside Walk South','Parks','General'),
(28,'Old Town Square South','Old Town','Glass'),
(29,'Harbour Road South','Leisure','General'))
INSERT INTO bins(name,zone,type,lat,lng,capacity_l,api_key,created_at)
SELECT n,z,t, 35.371+((i*7)%31-15)*0.0009, 1.317+((i*11)%31-15)*0.0011, 240, 'demo-'||i, (strftime('%s','now')-2592000)*1000 FROM s;
-- 30 days of hourly readings; each bin fills at its own rate and empties when full
WITH RECURSIVE h(h) AS (SELECT 0 UNION ALL SELECT h+1 FROM h WHERE h<719)
INSERT INTO readings(bin_id,fill,ts)
SELECT b.id, (h*(1+b.id%3) + b.id*17)%96, (strftime('%s','now')-(719-h)*3600)*1000 FROM bins b, h WHERE b.api_key LIKE 'demo-%';
-- a completed pickup each time a bin emptied
INSERT INTO pickups(bin_id,driver,status,created_at,done_at)
SELECT bin_id, CASE (bin_id+ts/3600000)%5 WHEN 0 THEN 'Amira' WHEN 1 THEN 'Karim' WHEN 2 THEN 'Yacine' WHEN 3 THEN 'Lina' ELSE 'Samir' END,
  'DONE', ts-(30+bin_id*3)*60000, ts
FROM (SELECT bin_id, ts, fill, LAG(fill) OVER (PARTITION BY bin_id ORDER BY ts) prev FROM readings) r
WHERE fill<prev AND bin_id IN (SELECT id FROM bins WHERE api_key LIKE 'demo-%');
INSERT INTO pickups(bin_id,driver,status,created_at)
SELECT b.id, CASE b.id%3 WHEN 0 THEN 'Amira' WHEN 1 THEN 'Karim' ELSE 'Lina' END, 'OPEN', (strftime('%s','now')-1800)*1000
FROM bins b WHERE b.api_key LIKE 'demo-%' ORDER BY (SELECT fill FROM readings WHERE bin_id=b.id ORDER BY ts DESC LIMIT 1) DESC LIMIT 3;
COMMIT;
