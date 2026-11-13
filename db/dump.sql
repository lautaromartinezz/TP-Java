USE javaDB;

-- Credenciales de prueba: username = legajo, password = '1234'
-- Legajos automaticos por rol:
--   admin     -> 101, 102, ...
--   operario  -> 501, 502, ...
--   monstruo  -> 1001, 1002, ...

INSERT INTO rol (id, nombre, descripcion, legajo_desde, legajo_hasta) VALUES
(1, 'admin', 'Administrador del sistema', 100, 499),
(2, 'operario', 'Operario de planta', 500, 999),
(3, 'monstruo', 'Monstruo asustador', 1000, 9999);

INSERT INTO monster (id, nombre, legajo) VALUES
(1, 'Henry J. Waternoose III', 101),
(2, 'Roz', 501),
(3, 'James P. Sullivan', 1001),
(4, 'Mike Wazowski', 1002),
(5, 'Randall Boggs', 1003),
(6, 'Celia Mae', 1004),
(7, 'Jeff Fungus', 502),
(8, 'George Sanderson', 1005),
(9, 'Pete Ward', 1006),
(10, 'Thaddeus Bile', 1007);

INSERT INTO usuario (id, username, password, id_rol, id_monster) VALUES
(1, '101', '1234', 1, 1),
(2, '501', '1234', 2, 2),
(3, '502', '1234', 2, 7),
(4, '1001', '1234', 3, 3),
(5, '1002', '1234', 3, 4),
(6, '1003', '1234', 3, 5),
(7, '1004', '1234', 3, 6),
(8, '1005', '1234', 3, 8),
(9, '1006', '1234', 3, 9),
(10, '1007', '1234', 3, 10);

INSERT INTO miedo (id, nombre) VALUES
(1, 'Oscuridad'),
(2, 'Truenos'),
(3, 'Payasos'),
(4, 'Fantasmas'),
(5, 'Arañas'),
(6, 'Altura'),
(7, 'Agua'),
(8, 'Perros'),
(9, 'Inyecciones'),
(10, 'Monstruos del placard');

INSERT INTO monster_miedo (id_monster, id_miedo) VALUES
(3, 1),
(3, 8),
(4, 1),
(4, 4),
(5, 5),
(5, 7),
(5, 10),
(6, 1),
(6, 4),
(8, 5),
(8, 9),
(9, 2),
(9, 6);

INSERT INTO puesto (id, nombre, descripcion, ubicacion) VALUES
(1, 'Planta de sustos', 'Planta principal de recoleccion de energia', 'Sector A - Piso 1'),
(2, 'Piso de risas', 'Puesto de recoleccion de energia por risas', 'Sector B - Piso 2'),
(3, 'Sala de reserva', 'Puesto auxiliar para turnos especiales', 'Sector C - Piso 1');

INSERT INTO puerta (id, numero) VALUES
(1, 'A-101'),
(2, 'A-102'),
(3, 'A-103'),
(4, 'B-201'),
(5, 'B-202'),
(6, 'C-301'),
(7, 'D-401');

INSERT INTO nino (id, nombre, fecha_nacimiento, id_puerta) VALUES
(1, 'Boo', '2022-05-14', 1),
(2, 'Mary Gibbs', '2021-11-02', 2),
(3, 'Timmy Thompson', '2020-03-27', 3),
(4, 'Sofia Ramirez', '2019-08-19', 4),
(5, 'Lucas Perez', '2022-01-30', 5),
(6, 'Emma Johnson', '2020-12-05', 6);

INSERT INTO nino_miedo (id_nino, id_miedo) VALUES
(1, 1),
(1, 4),
(2, 2),
(3, 3),
(3, 9),
(4, 5),
(5, 7),
(5, 8),
(6, 10);

INSERT INTO puesto_asignado (id, id_puesto, id_monster, fecha) VALUES
(1, 1, 3, '2026-10-01'),
(2, 2, 4, '2026-10-01'),
(3, 3, 5, '2026-10-01'),
(4, 1, 8, '2026-10-02'),
(5, 2, 6, '2026-10-02'),
(6, 3, 9, '2026-10-02');

INSERT INTO puerta_asignada (id, id_puesto_asignado, id_puerta) VALUES
(1, 1, 5),
(2, 2, 1),
(3, 3, 4),
(4, 3, 6),
(5, 4, 3),
(6, 4, 4),
(7, 5, 1),
(8, 6, 2);

INSERT INTO resultado (id, id_puerta_asignada, fecha, energia_generada) VALUES
(1, 1, '2026-10-01 20:15:00', 850),
(2, 2, '2026-10-01 21:00:00', 990),
(3, 3, '2026-10-01 19:45:00', 700),
(4, 5, '2026-10-02 20:30:00', 980),
(5, 8, '2026-10-02 22:10:00', 640);
