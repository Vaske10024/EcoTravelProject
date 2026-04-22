CREATE TABLE IF NOT EXISTS workers (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    speciality VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS maintenance_tasks (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    task_name VARCHAR(120) NOT NULL,
    estimated_duration_hours INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS work_orders (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    unit_id BIGINT NOT NULL,
    worker_id BIGINT NOT NULL,
    task_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    scheduled_for TIMESTAMP NOT NULL,
    completion_date TIMESTAMP,
    notes VARCHAR(255),
    CONSTRAINT fk_work_orders_worker FOREIGN KEY (worker_id) REFERENCES workers(id),
    CONSTRAINT fk_work_orders_task FOREIGN KEY (task_id) REFERENCES maintenance_tasks(id)
);

CREATE TABLE IF NOT EXISTS maintenance_logs (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    work_order_id BIGINT NOT NULL,
    unit_id BIGINT NOT NULL,
    task_performed VARCHAR(120) NOT NULL,
    worker_name VARCHAR(150) NOT NULL,
    completed_at TIMESTAMP NOT NULL,
    notes VARCHAR(255)
);
