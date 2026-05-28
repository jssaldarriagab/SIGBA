CREATE DATABASE IF NOT EXISTS `sigba` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `sigba`;

DROP TABLE IF EXISTS `autores`;
CREATE TABLE `autores` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `autores` WRITE;
INSERT INTO `autores` VALUES (1,'Gabriel García Márquez'),(2,'Dan Brown'),(3,'Yuval Noah Harari'),(4,'J.K. Rowling'),(5,'George Orwell');
UNLOCK TABLES;

DROP TABLE IF EXISTS `categorias`;
CREATE TABLE `categorias` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `categorias` WRITE;
INSERT INTO `categorias` VALUES (1,'Novela'),(2,'Misterio'),(3,'Ciencia'),(4,'Fantasía'),(5,'Distopía');
UNLOCK TABLES;

DROP TABLE IF EXISTS `editoriales`;
CREATE TABLE `editoriales` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `editoriales` WRITE;
INSERT INTO `editoriales` VALUES (1,'Sudamericana'),(2,'Doubleday'),(3,'Debate'),(4,'Salamandra'),(5,'Secker & Warburg');
UNLOCK TABLES;

DROP TABLE IF EXISTS `ejemplares`;
CREATE TABLE `ejemplares` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `codigo_barras` varchar(255) DEFAULT NULL,
  `estado` varchar(255) NOT NULL,
  `libro_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `codigo_barras` (`codigo_barras`),
  KEY `fk_ejemplar_libro` (`libro_id`),
  CONSTRAINT `fk_ejemplar_libro` FOREIGN KEY (`libro_id`) REFERENCES `libros` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `ejemplares` WRITE;
INSERT INTO `ejemplares` VALUES (1,'L1-001','DISPONIBLE',1),(2,'L1-002','DISPONIBLE',1),(3,'L1-003','DISPONIBLE',1),(4,'L2-001','PRESTADO',2),(5,'L2-002','DISPONIBLE',2),(6,'L3-001','PRESTADO',3),(7,'L3-002','DISPONIBLE',3),(8,'L4-001','DISPONIBLE',4),(9,'L4-002','DISPONIBLE',4),(10,'L5-001','DISPONIBLE',5),(11,'L5-002','DISPONIBLE',5);
UNLOCK TABLES;

DROP TABLE IF EXISTS `favoritos`;
CREATE TABLE `favoritos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `usuario_id` bigint NOT NULL,
  `libro_id` bigint NOT NULL,
  `fecha_agregado` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_favorito_usuario` (`usuario_id`),
  KEY `fk_favorito_libro` (`libro_id`),
  CONSTRAINT `fk_favorito_libro` FOREIGN KEY (`libro_id`) REFERENCES `libros` (`id`),
  CONSTRAINT `fk_favorito_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `favoritos` WRITE;
INSERT INTO `favoritos` VALUES (1,2,4,'2026-04-08 19:22:31'),(2,3,5,'2026-04-08 19:22:31'),(3,2,1,'2026-04-09 00:25:34'),(5,2,2,'2026-04-09 00:34:04'),(6,2,5,'2026-04-09 00:34:08');
UNLOCK TABLES;

DROP TABLE IF EXISTS `idiomas`;
CREATE TABLE `idiomas` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `idiomas` WRITE;
INSERT INTO `idiomas` VALUES (1,'Español'),(2,'Inglés');
UNLOCK TABLES;

DROP TABLE IF EXISTS `libros`;
CREATE TABLE `libros` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `titulo` varchar(255) NOT NULL,
  `isbn` varchar(255) DEFAULT NULL,
  `anio` int DEFAULT NULL,
  `sinopsis` text,
  `portada_url` varchar(500) DEFAULT NULL,
  `calificacion_promedio` double DEFAULT '0',
  `autor_id` bigint NOT NULL,
  `editorial_id` bigint NOT NULL,
  `categoria_id` bigint NOT NULL,
  `idioma_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_isbn_libro` (`isbn`),
  KEY `fk_libro_autor` (`autor_id`),
  KEY `fk_libro_editorial` (`editorial_id`),
  KEY `fk_libro_categoria` (`categoria_id`),
  KEY `fk_libro_idioma` (`idioma_id`),
  CONSTRAINT `fk_libro_autor` FOREIGN KEY (`autor_id`) REFERENCES `autores` (`id`),
  CONSTRAINT `fk_libro_categoria` FOREIGN KEY (`categoria_id`) REFERENCES `categorias` (`id`),
  CONSTRAINT `fk_libro_editorial` FOREIGN KEY (`editorial_id`) REFERENCES `editoriales` (`id`),
  CONSTRAINT `fk_libro_idioma` FOREIGN KEY (`idioma_id`) REFERENCES `idiomas` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `libros` WRITE;
INSERT INTO `libros` VALUES (1,'Cien años de soledad','978-8497592208',1967,'La historia de la familia Buendía a lo largo de siete generaciones en el pueblo ficticio de Macondo.','https://covers.openlibrary.org/b/isbn/9788497592208-L.jpg',4.8,1,1,1,1),(2,'El código Da Vinci','978-0307474278',2003,'El catedrático Robert Langdon se ve envuelto en una conspiración milenaria tras un asesinato en el Louvre.','https://covers.openlibrary.org/b/isbn/9780307474278-L.jpg',4.2,2,2,2,1),(3,'Sapiens: De animales a dioses','978-8499926223',2011,'Un recorrido por la historia de la humanidad, desde la evolución de las especies hasta la era del capitalismo.','https://covers.openlibrary.org/b/isbn/9788499926223-L.jpg',4.9,3,3,3,1),(4,'Harry Potter y la piedra filosofal','978-8478884451',1997,'Un niño descubre que es un mago y comienza su educación en el Colegio Hogwarts de Magia y Hechicería.','https://covers.openlibrary.org/b/isbn/9788478884451-L.jpg',4.7,4,4,4,1),(5,'1984','978-0451524935',1949,'Una visión aterradora de un mundo dominado por el Gran Hermano y la vigilancia constante.','https://covers.openlibrary.org/b/isbn/9780451524935-L.jpg',4.8,5,5,5,2);
UNLOCK TABLES;

DROP TABLE IF EXISTS `notificaciones`;
CREATE TABLE `notificaciones` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `usuario_id` bigint NOT NULL,
  `mensaje` varchar(500) NOT NULL,
  `fecha_envio` datetime DEFAULT NULL,
  `leida` tinyint(1) DEFAULT '0',
  `tipo` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_notificacion_usuario` (`usuario_id`),
  CONSTRAINT `fk_notificacion_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `notificaciones` WRITE;
UNLOCK TABLES;

DROP TABLE IF EXISTS `prestamos`;
CREATE TABLE `prestamos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `estado` varchar(255) NOT NULL,
  `fecha_devolucion_esperada` date NOT NULL,
  `fecha_devolucion_real` date DEFAULT NULL,
  `fecha_prestamo` date NOT NULL,
  `multa` double DEFAULT NULL,
  `renovaciones` int NOT NULL DEFAULT '0',
  `ejemplar_id` bigint NOT NULL,
  `usuario_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_prestamo_ejemplar` (`ejemplar_id`),
  KEY `fk_prestamo_usuario` (`usuario_id`),
  CONSTRAINT `fk_prestamo_ejemplar` FOREIGN KEY (`ejemplar_id`) REFERENCES `ejemplares` (`id`),
  CONSTRAINT `fk_prestamo_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `prestamos` WRITE;
INSERT INTO `prestamos` VALUES (11,'ACTIVO','2026-05-15',NULL,'2026-04-30',0,0,4,5),(12,'ACTIVO','2026-04-29',NULL,'2026-04-14',0,0,6,5);
UNLOCK TABLES;

DROP TABLE IF EXISTS `resenas`;
CREATE TABLE `resenas` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `usuario_id` bigint NOT NULL,
  `libro_id` bigint NOT NULL,
  `calificacion` int NOT NULL,
  `comentario` text,
  `fecha_creacion` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_resena_usuario` (`usuario_id`),
  KEY `fk_resena_libro` (`libro_id`),
  CONSTRAINT `fk_resena_libro` FOREIGN KEY (`libro_id`) REFERENCES `libros` (`id`),
  CONSTRAINT `fk_resena_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `resenas` WRITE;
INSERT INTO `resenas` VALUES (1,2,1,5,'Una obra maestra absoluta. Cada página es magia pura.','2026-04-08 19:22:31'),(2,3,1,4,'Excelente libro, aunque un poco denso al principio.','2026-04-08 19:22:31'),(3,2,3,5,'Increíble perspectiva de nuestra historia.','2026-04-08 19:22:31');
UNLOCK TABLES;

DROP TABLE IF EXISTS `reservas`;
CREATE TABLE `reservas` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `usuario_id` bigint NOT NULL,
  `libro_id` bigint NOT NULL,
  `fecha_reserva` datetime DEFAULT NULL,
  `estado` varchar(50) NOT NULL,
  `posicion_cola` int DEFAULT NULL,
  `fecha_estimada_disponibilidad` date DEFAULT NULL,
  `fecha_fin` date DEFAULT NULL,
  `fecha_inicio` date DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_reserva_usuario` (`usuario_id`),
  KEY `fk_reserva_libro` (`libro_id`),
  CONSTRAINT `fk_reserva_libro` FOREIGN KEY (`libro_id`) REFERENCES `libros` (`id`),
  CONSTRAINT `fk_reserva_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `reservas` WRITE;
INSERT INTO `reservas` VALUES (1,5,1,'2026-04-13 23:20:22','CANCELADA',1,'2026-04-28',NULL,NULL),(2,5,1,'2026-04-13 23:37:35','CANCELADA',NULL,NULL,'2026-05-14','2026-04-29'),(3,5,1,'2026-04-13 23:38:04','CANCELADA',NULL,NULL,'2026-05-15','2026-04-30'),(4,5,2,'2026-04-13 23:45:06','CANCELADA',NULL,NULL,'2026-05-14','2026-04-29'),(5,5,2,'2026-04-14 20:22:49','COMPLETADA',NULL,NULL,'2026-05-15','2026-04-30'),(6,5,3,'2026-04-15 00:00:19','COMPLETADA',NULL,NULL,'2026-04-29','2026-04-14'),(7,2,2,'2026-04-15 00:05:59','PENDIENTE',NULL,NULL,'2026-04-29','2026-04-14');
UNLOCK TABLES;

DROP TABLE IF EXISTS `roles`;
CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_nombre_rol` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `roles` WRITE;
INSERT INTO `roles` VALUES (1,'ADMIN'),(2,'USUARIO');
UNLOCK TABLES;

DROP TABLE IF EXISTS `usuarios`;
CREATE TABLE `usuarios` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `correo` varchar(255) NOT NULL,
  `identificacion` varchar(255) NOT NULL,
  `nombre` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `telefono` varchar(255) DEFAULT NULL,
  `rol_id` bigint NOT NULL,
  `activo` bit(1) NOT NULL,
  `reset_token` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_correo_usuario` (`correo`),
  UNIQUE KEY `UK_identificacion_usuario` (`identificacion`),
  KEY `fk_usuario_rol` (`rol_id`),
  CONSTRAINT `fk_usuario_rol` FOREIGN KEY (`rol_id`) REFERENCES `roles` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `usuarios` WRITE;
INSERT INTO `usuarios` VALUES (1,'admin@sigba.com','101010101','Administrador General','$2a$10$Ttg0pC3PBtzL6MiFD1.cnehYHemn7VBlWsqgrtH32rahKt01lY3S.','3001234567',1,_binary '\1',NULL),(2,'estudiante@universidad.edu.co','30303030','Carlos Estudiante','$2a$10$Ttg0pC3PBtzL6MiFD1.cnehYHemn7VBlWsqgrtH32rahKt01lY3S.','3200000000',2,_binary '\1',NULL),(3,'ssaldarriaga070@gmail.com','20222578160','Jhoan Saldarriaga','$2a$10$GdZJFqrg6gEGBnR6qL/if.lu9Zbcpbm9XCJzhS.MdH0Vt4.ONfYYG','3100000000',1,_binary '\1','75484e57-9fea-41c9-892c-6960569edb5f'),(4,'test@correo.com','11111','Test User','$2a$10$2m5K4mCn6.uzBdFdAxhr4OpLFbfNDleI5z1Usr7fGMfoCcZmz3Gd.','1234567890',2,_binary '\1',NULL),(5,'pruebausuario@sigba.com','123456789','Prueba','$2a$10$jCEaE7nDfLJEBsRmEbdijuZT4BhXgT6yeYdZIJOkoyM0ASts42qOm','123456789',2,_binary '\1',NULL);
UNLOCK TABLES;
