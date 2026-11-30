-- =====================================================================
-- Справки за период (ФИ-17, ФИ-18, ФИ-19) — заявки за ReportDao (Студент А)
-- :from и :to са параметри; периодът е [from, to), т.е. to НЕ е включено.
-- За период 01.12–31.12 подайте from = 2026-12-01, to = 2027-01-01.
-- Проверени върху PostgreSQL 16 с тестови данни.
-- =====================================================================

-- ФИ-17 Наличности на сортове грозде
SELECT v.id,
       v.name,
       v.category,
       COALESCE(SUM(m.quantity_kg) FILTER (WHERE m.moved_at <  :from), 0)                                         AS opening_kg,
       COALESCE(SUM(m.quantity_kg) FILTER (WHERE m.moved_at >= :from AND m.moved_at < :to AND m.quantity_kg > 0), 0) AS incoming_kg,
       COALESCE(-SUM(m.quantity_kg) FILTER (WHERE m.moved_at >= :from AND m.moved_at < :to AND m.quantity_kg < 0), 0) AS outgoing_kg,
       COALESCE(SUM(m.quantity_kg) FILTER (WHERE m.moved_at <  :to), 0)                                           AS closing_kg
FROM grape_variety v
LEFT JOIN grape_movement m ON m.variety_id = v.id
GROUP BY v.id, v.name, v.category
ORDER BY v.name;

-- ФИ-18 Наличност на видове бутилки
SELECT t.id,
       t.volume_ml,
       COALESCE(SUM(m.quantity) FILTER (WHERE m.moved_at <  :from), 0)                                      AS opening,
       COALESCE(SUM(m.quantity) FILTER (WHERE m.moved_at >= :from AND m.moved_at < :to AND m.quantity > 0), 0) AS incoming,
       COALESCE(-SUM(m.quantity) FILTER (WHERE m.moved_at >= :from AND m.moved_at < :to AND m.quantity < 0), 0) AS outgoing,
       COALESCE(SUM(m.quantity) FILTER (WHERE m.moved_at <  :to), 0)                                        AS closing
FROM bottle_type t
LEFT JOIN bottle_movement m ON m.bottle_type_id = t.id
GROUP BY t.id, t.volume_ml
ORDER BY t.volume_ml DESC;

-- ФИ-19 Наличности на бутилирани вина (по вид вино и вид бутилка)
-- Няма изписване на бутилирано вино в заданието, затова: наличност = бутилирано до датата.
SELECT w.id    AS wine_type_id,
       w.name  AS wine_name,
       t.volume_ml,
       COALESCE(SUM(bi.bottle_count) FILTER (WHERE b.bottled_at <  :from), 0)                         AS opening_bottles,
       COALESCE(SUM(bi.bottle_count) FILTER (WHERE b.bottled_at >= :from AND b.bottled_at < :to), 0) AS bottled_in_period,
       COALESCE(SUM(bi.bottle_count) FILTER (WHERE b.bottled_at <  :to), 0)                           AS closing_bottles
FROM bottling b
JOIN bottling_item    bi ON bi.bottling_id = b.id
JOIN bottle_type      t  ON t.id = bi.bottle_type_id
JOIN production_batch pb ON pb.id = b.batch_id
JOIN wine_type        w  ON w.id = pb.wine_type_id
GROUP BY w.id, w.name, t.volume_ml
ORDER BY w.name, t.volume_ml DESC;
