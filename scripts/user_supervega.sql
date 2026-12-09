-- 1. Ubicarse en la base de datos conectable de la aplicación
ALTER SESSION SET CONTAINER = XEPDB1;

-- 2. Eliminar el usuario si ya existe (permite volver a ejecutar el script)
BEGIN
EXECUTE IMMEDIATE 'DROP USER bodega CASCADE';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -1918 THEN RAISE; END IF;  -- ORA-01918: el usuario no existe
END;
/

-- 3. Crear el usuario con espacio en el tablespace USERS
CREATE USER bodega IDENTIFIED BY bodega
    DEFAULT TABLESPACE users
    TEMPORARY TABLESPACE temp
    QUOTA UNLIMITED ON users;

-- 4. Permisos mínimos: conectarse y crear sus tablas
GRANT CREATE SESSION  TO bodega;
GRANT DROP ANY TABLE TO bodega;
GRANT DROP ANY SEQUENCE TO bodega;
GRANT CREATE TABLE, CREATE SEQUENCE, CREATE TRIGGER TO bodega;
GRANT UNLIMITED TABLESPACE TO bodega;
