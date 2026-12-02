=========================================
  CLUB DEPORTIVO - Gestion de Reservas
  VERSION A: Canchas en su propia tabla + mantenimiento
=========================================

Esta es la OPCION A del sprint extra (la otra version es la de clientes/socios).
Usa su propia base de datos (club_deportivo_canchas), asi que se puede
tener instalada junto a la otra sin que se pisen.

REQUISITOS
- Java JDK 17 o superior
- Maven
- MySQL / XAMPP corriendo

PASO 1: Crear la base de datos
--------------------------------
Con MySQL prendido en XAMPP, entra a phpMyAdmin (http://localhost/phpmyadmin).
  1. Pestaña "Bases de datos": crear una base llamada  club_deportivo_canchas
  2. Hacer click en esa base (a la izquierda) para entrar
  3. Pestaña "Importar" -> elegir sql/club_deportivo_canchas.sql -> Importar
Tienen que aparecer 2 tablas: canchas (12 filas) y reservas (4 filas).

PASO 2: Compilar y ejecutar
--------------------------------
    mvn clean package
    java -jar target/ClubDeportivoCanchas-jar-with-dependencies.jar
(o en NetBeans: Open Project -> Clean and Build)

La conexion (src/main/java/com/clubdeportivo/conexion/ConexionDB.java) ya esta
configurada para XAMPP: usuario root sin contraseña.

ESTRUCTURA
--------------------------------
pom.xml
sql/club_deportivo_canchas.sql                  -> las 2 tablas y los datos
src/main/resources/logo.png                      -> escudo UAR
src/main/java/com/clubdeportivo/
    Main.java                                   -> arranca el programa
    conexion/ConexionDB.java                    -> conexion a la base
    modelo/Cancha.java                          -> clase Cancha
    modelo/Reserva.java                         -> clase Reserva
    dao/CanchaDAO.java                          -> trae canchas y cambia su estado
    dao/ReservaDAO.java                         -> CRUD de reservas + join con canchas
    vista/VentanaPrincipal.java                 -> formulario + tabla + botones

LAS DOS TABLAS (relacionadas)
--------------------------------
canchas : idcancha, tipo, nombre, precio (por hora), estado (Disponible / En mantenimiento)
reservas: idreserva, idcancha (clave foranea a canchas), cliente, fecha, hora

QUE SE PUEDE HACER
--------------------------------
- AGREGAR: elegir cancha (el desplegable trae las canchas de la base), escribir
  cliente, fecha y hora, y apretar "Agregar".
- MODIFICAR: click en una fila de la tabla (carga los datos), cambiar y "Modificar".
- ELIMINAR: seleccionar una fila y "Eliminar" (pide confirmacion).
- CONSULTAR DISPONIBILIDAD: dice DISPONIBLE, RESERVADA o EN MANTENIMIENTO, sin guardar nada.
- CAMBIAR MANTENIMIENTO: pone la cancha elegida en mantenimiento, o la vuelve a
  dejar disponible.
- FILTRAR: por Cliente, Cancha o Fecha. "Quitar Filtro" muestra todas.

REGLAS DE NEGOCIO
--------------------------------
1. No se puede reservar una cancha que esta EN MANTENIMIENTO (sprint extra).
2. No se puede reservar una cancha que ya esta reservada en esa fecha y hora.
Ademas, el precio ya no esta escrito en el codigo: sale de la tabla canchas.

VALIDACIONES
--------------------------------
- Cliente no vacio (maximo 30 letras)
- Fecha con formato dd/mm/aaaa
- Hora con formato HH:mm

PARA PROBAR RAPIDO
--------------------------------
- La cancha "Tenis - Cancha Tenis 2" viene en mantenimiento: al intentar reservarla avisa.
- Futbol 5 Cancha 1 + 20/12/2026 + 18:00 -> Agregar. Repetirlo con otro cliente:
  avisa que ya esta reservada.
- "Cambiar Mantenimiento" sobre cualquier cancha y despues intentar reservarla.
