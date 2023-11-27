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

# Doy permiso de seleccionar sobre siguientes tablas para poder
#  realizar las respectivas consultas en la elaboracion de los metodos recuperarTarjetas, recuperarUbicaciones y recuperarParquimetros.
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
	DECLARE minuteDifDate FLOAT;
	DECLARE minuteDifTime FLOAT;
	DECLARE tiempo FLOAT;
	DECLARE dateEntrada DATE;
	DECLARE timeEntrada TIME;
	DECLARE dateActual DATE;
	DECLARE timeActual TIME;
	DECLARE saldoActual Decimal(5,2);
	DECLARE saldoNuevo FLOAT;
	DECLARE tarifaTarjeta Decimal(5,2) UNSIGNED;
	DECLARE descuentoTarjeta Decimal(3,2) UNSIGNED;
	
	#Variables para error:
	DECLARE codigo_SQL CHAR(5) DEFAULT '00000';
	DECLARE codigo_MYSQL INT DEFAULT 0;
	DECLARE mensaje_error TEXT;
	DECLARE EXIT HANDLER FOR SQLEXCEPTION
		BEGIN # Si se produce una SQLEXCEPTION, se retrocede la transacción con ROLLBACK
			GET DIAGNOSTICS CONDITION 1 codigo_MYSQL= MYSQL_ERRNO,codigo_SQL= RETURNED_SQLSTATE,mensaje_error= MESSAGE_TEXT;
			SELECT 'SQLEXCEPTION!, transacción abortada' AS resultado,codigo_MySQL, codigo_SQL, mensaje_error;
			ROLLBACK;
		END;

	START TRANSACTION;
	SELECT CURDATE() INTO dateActual;
	SELECT CURRENT_TIME() INTO timeActual;
	#Verifica si existe o no  id_tarjeta y id_parq en base de datos:

	IF EXISTS(SELECT * FROM Tarjetas WHERE Tarjetas.id_tarjeta= id_tarjeta) AND EXISTS(SELECT * FROM Parquimetros WHERE Parquimetros.id_parq= id_parq)
	THEN
		#Obtengo saldo de tarjeta;
		SELECT saldo INTO saldoActual FROM Tarjetas WHERE Tarjetas.id_tarjeta = id_tarjeta; 

		#Obtengo el descuento asociado a la tarjeta:
		SELECT descuento INTO descuentoTarjeta FROM tarjetas NATURAL JOIN tipos_tarjeta WHERE tarjetas.id_tarjeta= id_tarjeta;
		
		IF EXISTS( SELECT * FROM estacionamientos WHERE estacionamientos.id_tarjeta=id_tarjeta AND fecha_sal IS NULL AND hora_sal IS NULL ) 
		THEN
			#Obtengo tarifa del parquimetro correspondiente a donde se registro el estacionamiento:
			SELECT tarifa INTO tarifaTarjeta FROM estacionamientos NATURAL JOIN parquimetros NATURAL JOIN Ubicaciones WHERE estacionamientos.id_tarjeta=id_tarjeta AND fecha_sal IS NULL AND hora_sal IS NULL;

			#Bloqueo para que ninguna otra transaccion pueda utilizar la tupla de respectivo estacionamiento a :
			SELECT fecha_ent, hora_ent INTO dateEntrada, timeEntrada FROM estacionamientos WHERE estacionamientos.id_tarjeta=id_tarjeta AND fecha_sal IS NULL AND hora_sal IS NULL FOR UPDATE;

			#Bloqueo saldo de tarjeta ya que luego se actualizara:
			SELECT saldo INTO saldoActual FROM Tarjetas WHERE Tarjetas.id_tarjeta = id_tarjeta FOR UPDATE ; 

			#Calculo tiempo que estuvo estacionado:
			SELECT CAST(DATEDIFF(dateActual, dateEntrada) AS FLOAT) * 1440 INTO minuteDifDate;
			SELECT CAST(TIME_TO_SEC(TIMEDIFF(timeActual, timeEntrada)) AS FLOAT) / 60 INTO minuteDifTime;
			SET tiempo = minuteDifDate + minuteDifTime;

			#Calculo nuevo saldo   :
			SET saldoNuevo = saldoActual - (tiempo * tarifaTarjeta * ( 1- descuentoTarjeta));
			#EN caso que el saldo nuevo sea menor a -999.99 no se podria ingresar a la base de datos, de ello se deja el menor saldo posible ingresable.
			IF( saldoNuevo < -999.99) THEN 
				SET saldoNuevo=-999.99;
			END IF;
			#En caso de que el float posea mas de 2 digitos decimales, los redondeo.
			SET saldoNuevo=round(saldoNuevo, 2);

			#actualizo saldo de tarjeta y horario, fecha de salida del estacionamiento.
			UPDATE Tarjetas SET saldo=saldoNuevo WHERE tarjetas.id_Tarjeta=id_Tarjeta;
			UPDATE estacionamientos SET fecha_sal= dateActual, hora_sal= timeActual WHERE estacionamientos.id_tarjeta=id_tarjeta AND fecha_sal IS NULL AND hora_sal IS NULL;

			SELECT 'cierre' AS operacion, tiempo, saldoNuevo AS saldo, dateEntrada AS fecha_Entrada, timeEntrada AS hora_Entrada, dateActual AS fecha_Salida, timeActual AS hora_Salida;
		ELSE # SI no tiene estacionamiento abierto:
			#Verifica que el saldo sea mayor a 0 para poder abrir un estacionamiento:
			IF saldoActual > 0
			THEN
				#determino la tarifa del parquimetro con el cual se conecto:
				SELECT tarifa INTO tarifaTarjeta FROM Parquimetros NATURAL JOIN Ubicaciones WHERE Parquimetros.id_parq= id_parq;

				INSERT INTO Estacionamientos VALUES(id_tarjeta, id_parq, dateActual, timeActual, NULL, NULL); #Saldo es mayor que 0 por ende abre estacionamiento.
				
				#calculo tiempo que tiene disponible:
				set tiempo = saldoActual / (tarifaTarjeta * (1 - descuentoTarjeta));

				#Muestra tabla por consola de exito al abrir estacionamiento:
				SELECT 'apertura' AS operacion, 'exito' AS resultado, tiempo AS tiempo_Disponible, dateActual AS fecha_ent, timeActual AS hora_ent; 

			ELSE #El saldo actual es menor o igual a cero por lo cual no se puede abrir un estacionamiento:
				#Muestra tabla por consola de falla al realizar operacion de apertura; 
				SELECT 'apertura' AS operacion, 'fallido' AS resultado;

			END IF;
		END IF;
	ELSE # NO existen tarjeta ni/o el parquimetro indicado.
		IF NOT EXISTS(SELECT * FROM Tarjetas WHERE Tarjetas.id_tarjeta=id_Tarjeta) THEN
			SELECT 'ERROR: id_Tarjeta invalido' AS ERROR, '2' AS NUM_ERR;
			ROLLBACK;
		ELSE
			IF NOT EXISTS(SELECT * FROM Parquimetros WHERE Parquimetros.id_parq=id_parq) THEN
				SELECT 'ERROR: id_Parq invalido' AS ERROR, '3' AS NUM_ERR;
				ROLLBACK;
			END IF;
		END IF;
	END IF;	
COMMIT;
END !
DELIMITER ;

#Doy permiso para que el usuario parquimetro pueda ejecutar el procedimiento "conectarse"
GRANT 
	EXECUTE 
	ON PROCEDURE conectarse 
	TO 'parquimetro'@'%';

#Trigger para llevar traza de las recargas de tarjetas realizadas:
#1->Activa cuando se actualiza el saldo de tarjeta (luego)
#2->Guarda en tabla recargas la informacion: idTarjeta, fecha y hora actual, saldo ant y saldopost a recarga.

DELIMITER !
CREATE TRIGGER recargas_update
AFTER UPDATE ON tarjetas
FOR EACH ROW
BEGIN
	IF NEW.saldo > OLD.saldo THEN #Si el nuevo saldo es mayor al anterior se realizo una recarga, por ello agrega tupla en tabla de recargas.
		INSERT INTO recargas(id_tarjeta, fecha, hora, saldo_anterior, saldo_posterior) VALUES(OLD.id_tarjeta, CURDATE(), CURRENT_TIME(), OLD.saldo, NEW.saldo);
	END IF;
END !
DELIMITER ;
