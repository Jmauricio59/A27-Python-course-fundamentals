-- DML - Datos iniciales (idempotente: se puede ejecutar varias veces sin duplicar datos)

-- Empleado semilla (usuario: admin | contraseña: admin123, hash BCrypt)
INSERT INTO employee (full_name, employee_number, birth_date, phone, username, password_hash, role)
VALUES ('Empleado Demo', 'EMP-001', '1995-05-20', '5512345678', 'admin',
        '$2a$10$aiVFSzPZ/Fhu8xbkKbSN8unXAIHWhcA.rsQ.mvFB.MVR4pMpJH7aO', 'EMPLOYEE')
ON CONFLICT (username) DO NOTHING;

INSERT INTO vehicle_category (name, description, daily_rate) VALUES
 ('Económico', 'Auto compacto de bajo consumo', 450.00),
 ('Sedán',     'Auto familiar de 4 puertas',    700.00),
 ('SUV',       'Camioneta amplia',             1100.00)
ON CONFLICT (name) DO NOTHING;

INSERT INTO vehicle (plate, brand, model, year, color, category_id, status)
SELECT v.plate, v.brand, v.model, v.year, v.color, c.id, v.status
FROM (VALUES
 ('ABC-123', 'Nissan',    'March',    2022, 'Blanco', 'Económico', 'AVAILABLE'),
 ('DEF-456', 'Chevrolet', 'Aveo',     2021, 'Gris',   'Económico', 'AVAILABLE'),
 ('GHI-789', 'Toyota',    'Corolla',  2023, 'Negro',  'Sedán',     'AVAILABLE'),
 ('JKL-012', 'Honda',     'Civic',    2022, 'Rojo',   'Sedán',     'FAULTY'),
 ('MNO-345', 'Toyota',    'RAV4',     2023, 'Azul',   'SUV',       'AVAILABLE'),
 ('PQR-678', 'Kia',       'Sportage', 2022, 'Blanco', 'SUV',       'MAINTENANCE')
) AS v(plate, brand, model, year, color, category, status)
JOIN vehicle_category c ON c.name = v.category
ON CONFLICT (plate) DO NOTHING;

-- Clientes de ejemplo: solo se cargan si la tabla está vacía
INSERT INTO customer (full_name, address, birth_date, phone)
SELECT * FROM (VALUES
 ('Juan Pérez López',    'Av. Reforma 100, CDMX',    DATE '1990-03-15', '5511112222'),
 ('María García Ruiz',   'Calle Hidalgo 45, Edomex', DATE '1988-11-02', '5533334444'),
 ('Carlos Sánchez Mora', 'Blvd. Norte 300, Puebla',  DATE '1993-07-28', '5555556666')
) AS x(full_name, address, birth_date, phone)
WHERE NOT EXISTS (SELECT 1 FROM customer);
