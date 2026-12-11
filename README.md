# Wagashi - Pastelería y Waffles

## Integrantes

- Carlos Montagne
- Alondra Palavecino

## Descripción del proyecto

Wagashi es una aplicación de escritorio que permite gestionar
los productos y pedidos de una pastelería ficticia dedicada
a la venta de pasteles y waffles.

El sistema permite registrar, consultar, editar y eliminar
productos, calcular sus precios finales y controlar sus
estados de preparación y entrega.

## Tecnologías utilizadas

- Java
- JavaFX
- FXML
- CSS
- Maven
- JDBC
- MariaDB mediante XAMPP
- IntelliJ IDEA
- Git y GitHub

## Funcionalidades

- Registro de pasteles y waffles.
- Creación y selección de pedidos.
- Edición y eliminación de productos.
- Búsqueda en tiempo real.
- Cálculo automático del precio final.
- Control de estados de los productos.
- Validación de datos.
- Persistencia en base de datos.

## Reglas de negocio

- Cada producto posee un código único con formato PROD001.
- Los estados son Pendiente, En preparación y Entregado.
- Los productos entregados no pueden editarse ni eliminarse.
- Cada pedido admite un máximo de cinco productos.
- Se permiten hasta diez productos activos de cada tipo.
- Los productos entregados no cuentan como activos.

## Estructura del proyecto

- model: clases del modelo y lógica de los productos.
- controller: controlador de las interfaces gráficas.
- dao: operaciones de persistencia de datos.
- conexion: conexión JDBC con la base de datos.
- view: archivos FXML y estilos CSS.
- scripts: script SQL (`wagashi_mysql.sql`) y diagrama MER con diccionario de datos (`MER_wagashi_db.pdf`).

## Instrucciones de ejecución

1. Abrir el proyecto en IntelliJ IDEA.
2. Cargar las dependencias de Maven.
3. Iniciar Apache y MySQL desde XAMPP.
4. Abrir phpMyAdmin.
5. Importar el archivo scripts/wagashi_mysql.sql
   en una instalación nueva de la base de datos.
6. Verificar los datos de conexión en ConexionBD.java.
7. Ejecutar la clase Launcher.java.

## Modelo de Datos (3FN)

- **Esquema relacional:** Documentado en `scripts/MER_wagashi_db.pdf` (diagrama y diccionario de datos).
- **Tablas:** `tipo_producto` (catálogo de tipos), `pedido` (datos del cliente y código de pedido) y `producto` (datos comunes y específicos de pasteles y waffles).
- **Integridad transaccional:** El registro conjunto de un pedido nuevo y su producto se ejecuta mediante transacciones JDBC (`commit` / `rollback`).

## Configuración de la base de datos

- Base de datos: wagashi_db
- Servidor: localhost
- Puerto: 3306
- Usuario: root

La configuración corresponde al entorno local de desarrollo.

## Asignatura

Programación Orientada a Objetos - DSY1102

Evaluación Final Transversal - Duoc UC
