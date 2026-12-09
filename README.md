# AulaLab - Sistema de Gestión de Solicitudes de Talleres

Aplicación de escritorio desarrollada en **Java 21**, **JavaFX** y **MySQL** para gestionar solicitudes de talleres científicos (`TallerQuimica` y `TallerRobotica`) asociadas a instituciones educativas.

## Integrantes del Equipo
- **Integrante 1:** Joan Escalona


## Funcionalidades Principales
- **Gestión visual:** Tabla principal con código, tipo de taller, institución, estado y cálculo dinámico de tarifas mediante polimorfismo.
- **Búsqueda y filtrado:** Filtro combinado por código de solicitud (`LAB-0001`), nombre de institución y tipo de taller.
- **Formulario modal:** Creación y edición habilitando únicamente los atributos específicos del taller seleccionado, con opción de asociar una institución existente o registrar una nueva (`ENT-0001`).
- **Reglas de negocio y persistencia:** Validación de formatos, cálculo de costos según parámetros, control de cupos activos (máximo 10 de Química y 8 de Robótica) y almacenamiento en MySQL con patrón DAO y repositorio.

## Estructura del Proyecto
- `cl.duoc.aulalab.madel`: Entidades (`Institucion`, `ReservaTaller`, `TallerQuimica`, `TallerRobotica`) e interfaz `Resumen`.
- `cl.duoc.aulalab.dao`: Interfaz `ReservaTallerDAO`, implementación `ReservaTallerMYSQLDAO` y `ReservaRepository`.
- `cl.duoc.aulalab.conexion`: Conexión JDBC a MySQL (`ConexionBD`).
- `cl.duoc.aulalab.controller`: Controladores de vistas (`MainController`, `FormularioController`).
- `resources/cl/duoc/aulalab/view`: Vistas FXML (`main-view.fxml`, `formulario-view.fxml`) y hoja de estilos (`estilos.css`).

## Base de Datos y Ejecución
1. Ejecutar el script `aulalab.sql` en MySQL Workbench para crear la base de datos `aulalab`, sus tablas y registros iniciales.
2. Ejecutar el proyecto con Maven:
   ```bash
   mvn javafx:run