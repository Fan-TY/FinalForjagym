INSERT INTO administradores (correo, nombre, apellido, dni, telefono, password) VALUES
    ('admin@forjagym.com', 'Rosa', 'Medina', '87654321', '999777666', '$2a$10$KNpdg.0DJWiQUaA/AkdMiOzOdmanS4f6bykTUqaaX8KSFU1DsLWHG'),
    ('turno.manana@forjagym.com', 'Luis', 'Paredes', '40111222', '987100001', '$2a$10$pvK5lgj4LEwyQwr0KLIpWe9fUVcQXlOIHBh1huaAksqI2Q0.UHAOW'),
    ('turno.tarde@forjagym.com', 'Marta', 'Quispe', '40333444', '987100002', '$2a$10$2n3clF7h3t2lpA5HCvKeiekt7wUirxoZ2TygRQNPXQqZvoYvuHbSK'),
    ('turno.noche@forjagym.com', 'Diego', 'Rojas', '40555666', '987100003', '$2a$10$DFk7C7.tQUzpLSzsmPzjXOxQ5j30q/xx0/5OWsJt4NTu/kZ80Uq7a'),
    ('turno.partido@forjagym.com', 'Elena', 'Salas', '40777888', '987100004', '$2a$10$/lBiB7YfOdnfXVvmppblHeV4GPdSixF7APffC0iY7xj66.zIYBfhq'),
    ('turno.finsemana@forjagym.com', 'Jorge', 'Vargas', '40999000', '987100005', '$2a$10$.B2pv9ccRZuC7ZW5Lhjrj.OEIIpfmML5OuGRHTG.tq8tip2ERaNuS');

INSERT INTO horarios_admin (administrador_id, dia_semana, hora_inicio, hora_fin)
SELECT a.id, d.dia, '00:00:00', '23:59:00'
FROM administradores a
CROSS JOIN (VALUES ('MONDAY'), ('TUESDAY'), ('WEDNESDAY'), ('THURSDAY'), ('FRIDAY'), ('SATURDAY'), ('SUNDAY')) AS d(dia)
WHERE a.correo = 'admin@forjagym.com';

INSERT INTO horarios_admin (administrador_id, dia_semana, hora_inicio, hora_fin)
SELECT a.id, d.dia, '06:00:00', '14:00:00'
FROM administradores a
CROSS JOIN (VALUES ('MONDAY'), ('TUESDAY'), ('WEDNESDAY'), ('THURSDAY'), ('FRIDAY')) AS d(dia)
WHERE a.correo = 'turno.manana@forjagym.com';

INSERT INTO horarios_admin (administrador_id, dia_semana, hora_inicio, hora_fin)
SELECT a.id, d.dia, '14:00:00', '22:00:00'
FROM administradores a
CROSS JOIN (VALUES ('MONDAY'), ('TUESDAY'), ('WEDNESDAY'), ('THURSDAY'), ('FRIDAY')) AS d(dia)
WHERE a.correo = 'turno.tarde@forjagym.com';

INSERT INTO horarios_admin (administrador_id, dia_semana, hora_inicio, hora_fin)
SELECT a.id, d.dia, '18:00:00', '23:59:00'
FROM administradores a
CROSS JOIN (VALUES ('MONDAY'), ('TUESDAY'), ('WEDNESDAY'), ('THURSDAY'), ('FRIDAY'), ('SATURDAY')) AS d(dia)
WHERE a.correo = 'turno.noche@forjagym.com';

INSERT INTO horarios_admin (administrador_id, dia_semana, hora_inicio, hora_fin)
SELECT a.id, d.dia, '06:00:00', '12:00:00'
FROM administradores a
CROSS JOIN (VALUES ('MONDAY'), ('WEDNESDAY'), ('FRIDAY')) AS d(dia)
WHERE a.correo = 'turno.partido@forjagym.com';

INSERT INTO horarios_admin (administrador_id, dia_semana, hora_inicio, hora_fin)
SELECT a.id, d.dia, '16:00:00', '20:00:00'
FROM administradores a
CROSS JOIN (VALUES ('MONDAY'), ('WEDNESDAY'), ('FRIDAY')) AS d(dia)
WHERE a.correo = 'turno.partido@forjagym.com';

INSERT INTO horarios_admin (administrador_id, dia_semana, hora_inicio, hora_fin)
SELECT a.id, d.dia, '08:00:00', '16:00:00'
FROM administradores a
CROSS JOIN (VALUES ('SATURDAY'), ('SUNDAY')) AS d(dia)
WHERE a.correo = 'turno.finsemana@forjagym.com';


INSERT INTO categorias (nombre, descripcion) VALUES
    ('Pesas', 'Entrenamiento con pesas para ganar fuerza y masa muscular'),
    ('Clases Grupales', 'Clases dirigidas de cardio, funcional y baile con instructor');


INSERT INTO planes (administrador_id, categoria_id, nombre, precio, duracion_dias, estado_plan)
SELECT a.id, c.id, 'Pesas Mensual', 120.00, 30, 'activo'
FROM administradores a
CROSS JOIN categorias c
WHERE a.correo = 'admin@forjagym.com' AND c.nombre = 'Pesas';

INSERT INTO planes (administrador_id, categoria_id, nombre, precio, duracion_dias, estado_plan)
SELECT a.id, c.id, 'Clases Total', 90.00, 30, 'activo'
FROM administradores a
CROSS JOIN categorias c
WHERE a.correo = 'admin@forjagym.com' AND c.nombre = 'Clases Grupales';

INSERT INTO beneficios (plan_id, descripcion)
SELECT p.id, b.descripcion
FROM planes p
CROSS JOIN (VALUES ('Acceso a la sala de pesas'), ('Rutina personalizada de fuerza'), ('Casillero personal')) AS b(descripcion)
WHERE p.nombre = 'Pesas Mensual';

INSERT INTO beneficios (plan_id, descripcion)
SELECT p.id, b.descripcion
FROM planes p
CROSS JOIN (VALUES ('Clases grupales ilimitadas'), ('Acceso a la zona de cardio'), ('Seguimiento mensual con entrenador')) AS b(descripcion)
WHERE p.nombre = 'Clases Total';

-- TARJETAS


INSERT INTO tarjetas (numero, numero_enmascarado, cvv, titular, saldo, estado, tipo_tarjeta, fecha_expiracion) VALUES
    ('4111111111111111', '1111', '123', NULL, 1000.00, 'inactivo', 'VISA', '2030-12-01'),
    ('4222222222222222', '2222', '456', NULL, 300.00, 'inactivo', 'VISA', '2030-06-01'),
    ('5555444433332222', '2222', '789', NULL, 50.00, 'inactivo', 'BCP', '2029-09-01'),
    ('4000123456789010', '9010', '321', NULL, 500.00, 'inactivo', 'VISA', '2029-03-01'),
    ('4532015112830366', '0366', '654', NULL, 800.00, 'inactivo', 'VISA', '2031-01-01'),
    ('5100111122223333', '3333', '987', NULL, 150.00, 'inactivo', 'BCP', '2028-11-01'),
    ('5200828282828210', '8210', '159', NULL, 2000.00, 'inactivo', 'BCP', '2031-08-01');