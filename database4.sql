-- Creación de la base de datos
CREATE DATABASE IF NOT EXISTS hstestdb4;

-- Crear un usuario para poder manipular la base de datos
CREATE USER IF NOT EXISTS 'hsdb'@'localhost' IDENTIFIED BY 'hsdbpass';
GRANT ALL PRIVILEGES ON hstestdb4.* TO 'hsdb'@'localhost' WITH GRANT OPTION;

-- Seleccionar la base de datos
USE hstestdb4;

-- Crear una tabla para los HTML
CREATE TABLE IF NOT EXISTS HTML (
	uuid CHAR(36) NOT NULL,
	content TEXT NOT NULL,
	
    PRIMARY KEY(uuid)
);

-- Crear una tabla para los XML
CREATE TABLE IF NOT EXISTS XML (
	uuid CHAR(36) NOT NULL,
	content TEXT NOT NULL,
	
    PRIMARY KEY(uuid)
);

-- Crear una tabla para los XSD
CREATE TABLE IF NOT EXISTS XSD (
	uuid CHAR(36) NOT NULL,
	content TEXT NOT NULL,
	
    PRIMARY KEY(uuid)
);

-- Crear una tabla para los XSLT
CREATE TABLE IF NOT EXISTS XSLT (
	uuid CHAR(36) NOT NULL,
	content TEXT NOT NULL,
	xsd CHAR(36) NOT NULL,
	
    PRIMARY KEY(uuid)
);