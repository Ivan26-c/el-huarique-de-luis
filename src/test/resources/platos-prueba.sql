INSERT INTO categoria (id, nombre) VALUES
(1, 'Ceviches'), (2, 'Combos'), (3, 'Jueves de Parrillas'), (4, 'Bebidas'), (5, 'Parrillas');

INSERT INTO plato (id, categoria_id, nombre, precio, descripcion, imagen_url, etiqueta, especial) VALUES
(1, 1, 'Ceviche Mixto', 38, 'Pescado y mariscos', 'img/ceviche-mixto.jpg', 'Popular', true),
(2, 2, 'Combo Chihuan 2', 13, '', '', '', false),
(3, 3, '2 palos de anticuchos', 10, '', '', '', false),
(4, 3, 'Mostritos', 10, '', '', '', false),
(5, 4, 'Vaso de cebada', 1.50, '', '', '', false),
(6, 5, 'Parrilla Mixta', 55, 'Selección de carnes', 'img/parrilla-mixta.jpg', 'Parrilla', true);

UPDATE plato SET precio_personal = 11, precio_mediana = 16, precio_grande = 21 WHERE id = 1;
UPDATE plato SET imagen_carta = 'img/Combo_Chihuan2.png' WHERE id = 2;
