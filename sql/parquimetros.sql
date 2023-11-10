# Creo de la Base de Datos
CREATE DATABASE parquimetros;

# selecciono la base de datos sobre la cual voy a hacer modificaciones
USE parquimetros;

#---------------
# Creacion de tablas:

CREATE TABLE Conductores(
	DNI INT UNSIGNED NOT NULL,
	nombre VARCHAR(45) NOT NULL,
	apellido VARCHAR(45) NOT NULL,
	direccion VARCHAR(45) NOT NULL,
	telefono VARCHAR(45),
	registro INT UNSIGNED NOT NULL,

 	CONSTRAINT pk_DNI
	 PRIMARY KEY (DNI)
) ENGINE=InnoDB;

CREATE TABLE Automoviles(
	patente VARCHAR(6) NOT NULL,
	marca VARCHAR(45) NOT NULL,
	modelo VARCHAR(45) NOT NULL,
	color VARCHAR(45) NOT NULL,
	DNI INT UNSIGNED NOT NULL,

	CONSTRAINT FK_Automoviles_DNI 
 		FOREIGN KEY (DNI) REFERENCES Conductores (DNI),
	
	CONSTRAINT pk_patente
		PRIMARY KEY (patente)
 
) ENGINE=InnoDB;

CREATE TABLE Tipos_tarjeta(
	tipo VARCHAR(45) NOT NULL,
	descuento Decimal(3,2) UNSIGNED NOT NULL,

	CONSTRAINT Check_Descuento CHECK(descuento>=0 AND descuento<=1),

	CONSTRAINT pk_Tipo_tarjetas
		PRIMARY KEY (tipo)

) ENGINE=InnoDB;

CREATE TABLE Tarjetas(
	id_tarjeta INT UNSIGNED AUTO_INCREMENT NOT NULL,
	saldo Decimal(5,2) NOT NULL,
	tipo VARCHAR(45) NOT NULL,
	patente VARCHAR(6) NOT NULL,

	CONSTRAINT FK_Tarjetas_patente
		FOREIGN KEY (patente) REFERENCES Automoviles(patente),

	CONSTRAINT FK_Tarjetas_tipo
		FOREIGN KEY (tipo) REFERENCES Tipos_tarjeta(tipo),

	CONSTRAINT pk_Tarjetas
		PRIMARY KEY (id_tarjeta)
) ENGINE=InnoDB;

CREATE TABLE Recargas(
	id_tarjeta INT UNSIGNED AUTO_INCREMENT NOT NULL,
	fecha DATE NOT NULL,
	hora TIME NOT NULL,
	saldo_anterior Decimal(5,2) NOT NULL,
	saldo_posterior Decimal(5,2) NOT NULL,

	CONSTRAINT Check_hora_Recarga CHECK(hora<='23:59:59'),

	CONSTRAINT FK_Recargas_id_tarjeta
		FOREIGN KEY (id_tarjeta) REFERENCES Tarjetas(id_tarjeta),

	CONSTRAINT pk_Recargas_idTarj_fecha_hora
		PRIMARY KEY (id_tarjeta, fecha, hora)
) ENGINE=InnoDB;

CREATE TABLE Inspectores(
	legajo INT UNSIGNED NOT NULL,
	dni INT UNSIGNED NOT NULL,
	nombre VARCHAR(45) NOT NULL,
	apellido VARCHAR(45) NOT NULL,
	password VARCHAR(32) NOT NULL,

	CONSTRAINT pk_InspectorLegajo
		PRIMARY KEY (legajo)

) ENGINE=InnoDB;

CREATE TABLE Ubicaciones(
	calle VARCHAR(45) NOT NULL,
	altura INT UNSIGNED NOT NULL,
	tarifa Decimal(5,2) UNSIGNED NOT NULL,

	CONSTRAINT pk_Ubicaciones_calle_altura
		PRIMARY KEY (calle, altura)

) ENGINE=InnoDB;

CREATE TABLE Parquimetros(
	id_parq INT UNSIGNED NOT NULL,
	numero INT UNSIGNED NOT NULL,
	calle VARCHAR(45) NOT NULL,
	altura INT UNSIGNED NOT NULL,

	CONSTRAINT FK_Parquimetros_Calle_Altura
		FOREIGN KEY (calle, altura) REFERENCES Ubicaciones(calle, altura),

	CONSTRAINT pk_Parquimetro
		PRIMARY KEY (id_parq)
) ENGINE=InnoDB;

CREATE TABLE Estacionamientos(
	id_tarjeta INT UNSIGNED NOT NULL,
	id_parq INT UNSIGNED NOT NULL,
	fecha_ent DATE NOT NULL,
	hora_ent TIME NOT NULL,
	fecha_sal DATE,
	hora_sal TIME,

	CONSTRAINT Check_horaEnt_Estacionamientos CHECK(hora_ent<='23:59:59'),
	CONSTRAINT Check_horaSal_Estacionamientos CHECK(hora_sal<='23:59:59'),

	CONSTRAINT FK_Estacionamiento_idTarjeta
		FOREIGN KEY (id_tarjeta) REFERENCES Tarjetas(id_tarjeta),
	 
	CONSTRAINT FK_Estacionamiento_idParque
		FOREIGN KEY (id_parq) REFERENCES Parquimetros(id_parq),

	CONSTRAINT pk_Estacionamiento
		PRIMARY KEY (id_parq, fecha_ent, hora_ent)

) ENGINE=InnoDB;

CREATE TABLE Accede(
	legajo INT UNSIGNED NOT NULL,
	id_parq INT UNSIGNED NOT NULL,
	fecha DATE NOT NULL,
	hora TIME NOT NULL,

	CONSTRAINT Check_hora_Accede CHECK(hora<='23:59:59'),

	CONSTRAINT FK_Accede_legajo
		FOREIGN KEY (legajo) REFERENCES Inspectores(legajo),

	CONSTRAINT FK_Accede_idParq
		FOREIGN KEY (id_parq) REFERENCES Parquimetros(id_parq),
	
	CONSTRAINT pk_Accede
		PRIMARY KEY (id_parq, fecha, hora)
) ENGINE=InnoDB;

CREATE TABLE Asociado_con(
	id_asociado_con INT UNSIGNED AUTO_INCREMENT NOT NULL,
	legajo INT UNSIGNED NOT NULL,
	calle VARCHAR(45) NOT NULL,
	altura INT UNSIGNED NOT NULL,
	dia enum('do','lu','ma','mi','ju','vi','sa') NOT NULL,
	turno enum('m','t') NOT NULL,

	CONSTRAINT FK_AsociadoCon_legajo
		FOREIGN KEY (legajo) REFERENCES Inspectores(legajo),

	CONSTRAINT FK_AsociadoCon_Calle_Altura
		FOREIGN KEY (calle, altura) REFERENCES Ubicaciones(calle, altura),

	CONSTRAINT pk_AsociadoCOn
		PRIMARY KEY (id_asociado_con)
) ENGINE=InnoDB;

CREATE TABLE Multa(
	numero INT UNSIGNED AUTO_INCREMENT NOT NULL,
	fecha DATE NOT NULL,
	hora TIME NOT NULL,
	patente VARCHAR(6) NOT NULL,
	id_asociado_con INT UNSIGNED NOT NULL,

	CONSTRAINT Check_hora_Multa CHECK(hora<='23:59:59'),

	CONSTRAINT FK_Multa_patente
		FOREIGN KEY (patente) REFERENCES Automoviles(patente),

	CONSTRAINT FK_Multa_idAsociadoCon
		FOREIGN KEY (id_asociado_con) REFERENCES Asociado_con(id_asociado_con),

	CONSTRAINT pk_Multa
		PRIMARY KEY (numero)
) ENGINE=InnoDB;

#-------------------
#Vista especifica para usuario inspector:
#Ve calle, altura, fecha y hora de entrada y patente de todos los automoviles con estacionamientos abiertos.

CREATE VIEW estacionados AS
SELECT parq.calle, parq.altura, est.fecha_ent, est.hora_ent, patente
FROM (Parquimetros as parq JOIN Estacionamientos as est ON parq.id_parq = est.id_parq )
	 JOIN Tarjetas ON est.id_tarjeta = Tarjetas.id_tarjeta
WHERE est.fecha_sal IS NULL AND est.hora_sal IS NULL;


#-------------------
#Creacion de Usuarios:

#---Usuario admin con privilegios para:
# + Controlar el total de la base de datos 
CREATE USER 'admin'@'localhost' IDENTIFIED BY 'admin';

GRANT 
	ALL PRIVILEGES
	ON parquimetros.* 
	TO 'admin'@'localhost' 
	WITH GRANT OPTION;


#---Usuario venta con privilegios para 
# + Agregar tarjetas a la BD y actualizar saldo.
# + Ingresar cada recarga a la base de datos
CREATE USER 'venta'@'%' IDENTIFIED BY 'venta';

GRANT 
	INSERT, UPDATE  
	ON parquimetros.Tarjetas 
	TO 'venta'@'%';

GRANT 
	SELECT  
	ON parquimetros.Tipos_tarjeta 
	TO 'venta'@'%';


#---Usuario Inspector con privilegios para:
# + Validar numero de legajo y password de inspector
# + Validar patente existente en base de datos.
# + Consultar sobre vista estacionados.
# + Cargar multas.
# + Cargar accesos a parquimetros por parte de los inspectores.
CREATE USER 'inspector'@'%' IDENTIFIED BY 'inspector';

GRANT
	SELECT
	ON parquimetros.Inspectores
	TO 'inspector'@'%';

GRANT
	SELECT
	ON parquimetros.Asociado_con
	TO 'inspector'@'%';

GRANT
	SELECT
	ON parquimetros.Parquimetros
	TO 'inspector'@'%';

GRANT
	SELECT
	ON parquimetros.Ubicaciones
	TO 'inspector'@'%';

GRANT
	SELECT
	ON parquimetros.Automoviles
	TO 'inspector'@'%';

GRANT	
	SELECT
	ON parquimetros.estacionados
	TO 'inspector'@'%';

GRANT
	INSERT
	ON parquimetros.Multa
	TO 'inspector'@'%';

GRANT
	INSERT
	ON parquimetros.Accede
	TO 'inspector'@'%';

#---Usuario parquimetro con privilegios para 
# + Agregar tarjetas a la BD y actualizar saldo.
# + Ingresar cada recarga a la base de datos
CREATE USER 'parquimetro'@'%' IDENTIFIED BY 'parq';

GRANT
	SELECT
	ON parquimetros.Automoviles
	TO 'parquimetro'@'%';
GRANT
	SELECT
	ON parquimetros.Tarjetas
	TO 'parquimetro'@'%';

GRANT
	SELECT
	ON parquimetros.Tipos_tarjeta
	TO 'parquimetro'@'%';

GRANT
	SELECT
	ON parquimetros.Conductores
	TO 'parquimetro'@'%';

GRANT 
	SELECT 
	ON parquimetros.Ubicaciones
	TO 'parquimetro'@'%';

GRANT
	SELECT
	ON parquimetros.Parquimetros
	TO 'parquimetro'@'%';

DELIMITER !
CREATE PROCEDURE conectarse(
	IN id_tarjeta INTEGER, 
	IN id_parq INTEGER
)
BEGIN
	DECLARE minDifDate FLOAT;
	DECLARE minDifTime FLOAT;
	DECLARE tiempo FLOAT;
	DECLARE dateEntrada DATE;
	DECLARE timeEntrada TIME;
	DECLARE dateActual DATE;
	DECLARE timeActual TIME;
	START TRANSACTION;
	#Verifica si existe o no un estacionamiento abierto con id_tarjeta y id_parq:
	IF EXISTS( SELECT * FROM estacionamientos WHERE estacionamientos.id_tarjeta=id_tarjeta AND estacionamientos.id_parq=id_parq AND fecha_sal IS NULL AND hora_sal IS NULL ) THEN
		SELECT 'tiene open' as result;
	ELSE
		SELECT 'tiene close' as result;
	END IF;
	COMMIT;
END !
DELIMITER ;

GRANT 
	EXECUTE 
	ON PROCEDURE conectarse 
	TO 'parquimetro'@'%';
