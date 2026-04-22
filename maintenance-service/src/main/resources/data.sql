INSERT INTO workers (first_name, last_name, speciality) VALUES
('Marko', 'Marković', 'Električar'),
('Jelena', 'Jovanović', 'Higijeničar');

INSERT INTO maintenance_tasks (task_name, estimated_duration_hours) VALUES
('Generalno čišćenje', 3),
('Popravka klime', 4);

INSERT INTO work_orders (unit_id, worker_id, task_id, status, scheduled_for, completion_date, notes) VALUES
(1, 1, 2, 'PENDING', TIMESTAMP '2026-08-12 09:00:00', NULL, 'Proveriti kvar klime u cabin jedinici'),
(2, 2, 1, 'IN_PROGRESS', TIMESTAMP '2026-08-13 10:00:00', NULL, 'Redovno čišćenje šatora');

INSERT INTO maintenance_logs (work_order_id, unit_id, task_performed, worker_name, completed_at, notes) VALUES
(99, 1, 'Popravka osvetljenja', 'Marko Marković', TIMESTAMP '2026-07-02 15:30:00', 'Zamenjeni kablovi i osigurač');
