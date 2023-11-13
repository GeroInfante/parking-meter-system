package parquimetros.modelo.parquimetro;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.ResultSetMetaData;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import parquimetros.modelo.ModeloImpl;
import parquimetros.modelo.beans.AutomovilBean;
import parquimetros.modelo.beans.AutomovilBeanImpl;
import parquimetros.modelo.beans.ConductorBean;
import parquimetros.modelo.beans.ConductorBeanImpl;
import parquimetros.modelo.beans.ParquimetroBean;
import parquimetros.modelo.beans.ParquimetroBeanImpl;
import parquimetros.modelo.beans.TarjetaBean;
import parquimetros.modelo.beans.TarjetaBeanImpl;
import parquimetros.modelo.beans.TipoTarjetaBean;
import parquimetros.modelo.beans.TipoTarjetaBeanImpl;
import parquimetros.modelo.beans.UbicacionBean;
import parquimetros.modelo.beans.UbicacionBeanImpl;
import parquimetros.modelo.inspector.dao.datosprueba.DAOParquimetrosDatosPrueba;
import parquimetros.modelo.inspector.dao.datosprueba.DAOUbicacionesDatosPrueba;
import parquimetros.modelo.parquimetro.dao.datosprueba.DAOTarjetasDatosPrueba;
import parquimetros.modelo.parquimetro.dto.EntradaEstacionamientoDTOImpl;
import parquimetros.modelo.parquimetro.dto.EstacionamientoDTO;
import parquimetros.modelo.parquimetro.dto.SalidaEstacionamientoDTOImpl;
import parquimetros.modelo.parquimetro.exception.ParquimetroNoExisteException;
import parquimetros.modelo.parquimetro.exception.SinSaldoSuficienteException;
import parquimetros.modelo.parquimetro.exception.TarjetaNoExisteException;
import parquimetros.utils.Fechas;
import parquimetros.utils.Mensajes;

public class ModeloParquimetroImpl extends ModeloImpl implements ModeloParquimetro {

	private static Logger logger = LoggerFactory.getLogger(ModeloParquimetroImpl.class);
	
	@Override
	public ArrayList<TarjetaBean> recuperarTarjetas() throws Exception {
		logger.info(Mensajes.getMessage("ModeloParquimetroImpl.recuperarTarjetas.logger"));
		/** 
		 * TODO Debe retornar una lista de UbicacionesBean con todas las tarjetas almacenadas en la B.D. 
		 *      Deberia propagar una excepción si hay algún error en la consulta.
		 *      
		 *      Importante: Para acceder a la B.D. utilice la propiedad this.conexion (de clase Connection) 
		 *      que se hereda al extender la clase ModeloImpl. 
		 */
		ArrayList<TarjetaBean> tarjetas = new ArrayList<TarjetaBean>();
		
		//Realizo la consulta:
		String sql="SELECT id_tarjeta, saldo, tipo, descuento, patente, marca, modelo, color, nombre, apellido FROM Tarjetas NATURAL JOIN Tipos_tarjeta NATURAL JOIN AUtomoviles NATURAL JOIN Conductores";
		Statement stmt= this.conexion.createStatement();
		ResultSet tablaTarjetas= stmt.executeQuery(sql);
		//Varibles utilizadas para crear beans:
		String tipo, patente, marca, modelo, color, apellido, nombre;
		double descuento, saldo;
		int idTarjeta;

		while(tablaTarjetas.next())
		{//Para cada una de las tarjetas recuperadas se crea respectivo bean y se agrega a la lista de TarjetasBean:
			//Asigno valores obtenidos de tabla para cada una de las variables:
			idTarjeta= tablaTarjetas.getInt("id_tarjeta");
			saldo=tablaTarjetas.getDouble("saldo");

			tipo= tablaTarjetas.getString("tipo");
			descuento=tablaTarjetas.getDouble("descuento");

			patente=tablaTarjetas.getString("patente");
			marca=tablaTarjetas.getString("marca");
			modelo=tablaTarjetas.getString("modelo");
			color=tablaTarjetas.getString("color");

			nombre=tablaTarjetas.getString("nombre");
			apellido=tablaTarjetas.getString("apellido");

			//Creo bean de Tipos_tarjeta:
			TipoTarjetaBean tipoBean= new TipoTarjetaBeanImpl();
			tipoBean.setDescuento(descuento);
			tipoBean.setTipo(tipo);

			//Creo bean de Conductor con solo nombre y apellido.
			ConductorBean conductor= new ConductorBeanImpl();
			conductor.setNombre(nombre);
			conductor.setApellido(apellido);
			
			//Creo bean de Automovil:
			AutomovilBean automovil= new AutomovilBeanImpl();
			automovil.setPatente(patente);
			automovil.setMarca(marca);
			automovil.setModelo(modelo);
			automovil.setColor(color);
			automovil.setConductor(conductor);

			//Creo la tarjeta:
			TarjetaBean tarjeta= new TarjetaBeanImpl();
			tarjeta.setId(idTarjeta);
			tarjeta.setSaldo(saldo);
			tarjeta.setTipoTarjeta(tipoBean);
			tarjeta.setAutomovil(automovil);
			
			//Agrego la tarjeta a la lista de tarjetas:
			tarjetas.add(tarjeta);

		}
		return tarjetas;
	}
	
	/*
	 * Atención: Este codigo de recuperarUbicaciones (como el de recuperarParquimetros) es igual en el modeloParquimetro 
	 *           y en modeloInspector. Se podría haber unificado en un DAO compartido. Pero se optó por dejarlo duplicado
	 *           porque tienen diferentes permisos ambos usuarios y quizas uno estaría tentado a seguir agregando metodos
	 *           que van a resultar disponibles para ambos cuando los permisos de la BD no lo permiten.
	 */	
	@Override
	public ArrayList<UbicacionBean> recuperarUbicaciones() throws Exception {
		
		logger.info(Mensajes.getMessage("ModeloParquimetroImpl.recuperarUbicaciones.logger"));
		
		/** 
		 * TODO Debe retornar una lista de UbicacionesBean con todas las ubicaciones almacenadas en la B.D. 
		 *      Deberia propagar una excepción si hay algún error en la consulta.
		 *      
		 *      Importante: Para acceder a la B.D. utilice la propiedad this.conexion (de clase Connection) 
		 *      que se hereda al extender la clase ModeloImpl. 
		 */
		ArrayList<UbicacionBean> ubicaciones = new ArrayList<UbicacionBean>();

		//Realizo consulta sql:
		String sql="SELECT * FROM Ubicaciones";
		Statement stmt= this.conexion.createStatement();
		ResultSet tablaUbicaciones= stmt.executeQuery(sql);

		UbicacionBean ubicacion=null;

		//Agrego todas las tuplas de la tabla en la lista a retornar:
		while(tablaUbicaciones.next())
		{
			//Creo el bean asociado a la ubiacacion en tabla.
			ubicacion= new UbicacionBeanImpl();
			ubicacion.setCalle(tablaUbicaciones.getString("calle"));
			ubicacion.setAltura(tablaUbicaciones.getInt("altura"));
			ubicacion.setTarifa(tablaUbicaciones.getDouble("tarifa"));
			//Agrego la ubicacion a la lista de ubicaciones a retornar.
			ubicaciones.add(ubicacion);
		}
		stmt.close();
		return ubicaciones;
	}

	@Override
	public ArrayList<ParquimetroBean> recuperarParquimetros(UbicacionBean ubicacion) throws Exception {
		logger.info(Mensajes.getMessage("ModeloParquimetroImpl.recuperarParquimetros.logger"));
		
		/** 
		 * TODO Debe retornar una lista de ParquimetroBean con todos los parquimetros que corresponden a una ubicación.
		 * 		 
		 *      Debería propagar una excepción si hay algún error en la consulta.
		 *      
		 *      Importante: Para acceder a la B.D. utilice la propiedad this.conexion (de clase Connection) 
		 *      que se hereda al extender la clase ModeloImpl. 
		 */
		ArrayList<ParquimetroBean> parquimetros = new ArrayList<ParquimetroBean>();//Lista con parquimetros en ubicacion dada.

		//Realizo la consulta en SQL:
		String sql="SELECT * FROM Parquimetros WHERE calle=? AND altura=?";		
		PreparedStatement stmt= this.conexion.prepareStatement(sql);
		stmt.setString(1, ubicacion.getCalle());
		stmt.setInt(2, ubicacion.getAltura());
		ResultSet parquimetrosEnUbicacion= stmt.executeQuery();

		ParquimetroBean parquimetro=null;

		while(parquimetrosEnUbicacion.next())
		{
			//Creo el bean respectivo al parquimetro recuperado en tabla de parquimetros asociados a la ubicacion pasada por parametro.
			parquimetro= new ParquimetroBeanImpl();
			parquimetro.setId(parquimetrosEnUbicacion.getInt("id_parq"));
			parquimetro.setNumero(parquimetrosEnUbicacion.getInt("numero"));
			parquimetro.setUbicacion(ubicacion);

			parquimetros.add(parquimetro);//Agrego parquimetro a lista de parquimetros en ubicacion dada.

		}
	
		return parquimetros;
	}

	@Override
	public EstacionamientoDTO conectarParquimetro(ParquimetroBean parquimetro, TarjetaBean tarjeta)
			throws SinSaldoSuficienteException, ParquimetroNoExisteException, TarjetaNoExisteException, Exception {

		logger.info(Mensajes.getMessage("ModeloParquimetroImpl.conectarParquimetro.logger"),parquimetro.getId(),tarjeta.getId());
		
		/**
		 * TODO Invoca al stored procedure conectar(...) que se encarga de realizar en una transacción la apertura o cierre 
		 *      de estacionamiento segun corresponda.
		 *      
		 *      Segun la infromacion devuelta por el stored procedure se retorna un objeto EstacionamientoDTO o
		 *      dependiendo del error se produce la excepción correspondiente:
		 *       SinSaldoSuficienteException, ParquimetroNoExisteException, TarjetaNoExisteException     
		 *  
		 */
		//-----------------------Codigo real------------------------
		String sql= "CALL conectarse(?,?)";
		PreparedStatement stmt= this.conexion.prepareStatement(sql);
		stmt.setInt(1, tarjeta.getId());
		stmt.setInt(2, parquimetro.getId());
		ResultSet resultado= stmt.executeQuery();
		
		String tiempo;
		String horaEntrada;
		String fechaEntrada;
		EstacionamientoDTO estacionamiento=null;

		if(resultado.next())
		{//Si se obtuvo una tabla como resultado de la consulta:
			//Ya que existen varios tipos de salida, obtengo el metadata del resultado:
			ResultSetMetaData meta =  resultado.getMetaData();
			int cantColumnas=meta.getColumnCount();//Seugn la cantidad de columnas, caracteriza lo que ocurrio como resultado del procedimiento:
			switch (cantColumnas) {
				case 2:// Con 2 columnas puede suceder fallo de tarjeta o de parquimetro por id incorrecto | apertura con saldo insuficiente:
					if(meta.getColumnName(1).equals("ERROR"))//Si la primer columna de tabla se llama ERROR trata de id invalidos
					{
						int numError= resultado.getInt("NUM_ERR");
						if(numError==2)//Trata de id_tarjeta invalido:
							throw new TarjetaNoExisteException("Tarjeta no existe");
						else
							if(numError==3)//Trata de id_parquimetro invalido:
								throw new ParquimetroNoExisteException("Parquimetro no existe");	
					}else
					{//Si no trata de la tabla correspondiente a error, trata de tabla correspondiente a intento de apertura con saldo insuficiente:
						throw new SinSaldoSuficienteException("Saldo insuficiente para iniciar estacionamiento");			
					}					
					break;
				case 5: //Con 5 columnas trata de una apertura de estacionamiento exitosa:
					//Creo el DTO respectivo a una entrada al estacionamiento:
					tiempo= resultado.getString("tiempo_Disponible");
					fechaEntrada= Fechas.convertirDateAString(resultado.getDate("fecha_ent"));
					horaEntrada= resultado.getTime("hora_ent").toString();
					estacionamiento= new EntradaEstacionamientoDTOImpl(tiempo, fechaEntrada, horaEntrada);
					break;
				case 7: //Con 7 columnas trata de un cierre de estacionamiento:
					//Creo el DTO respectivo a un cierre de estacionamiento.
					tiempo= resultado.getString("tiempo");
					fechaEntrada= Fechas.convertirDateAString(resultado.getDate("fecha_Entrada"));
					horaEntrada= resultado.getTime("hora_Entrada").toString();
					String fechaSalida= Fechas.convertirDateAString(resultado.getDate("fecha_Salida"));
					String horaSalida= resultado.getTime("hora_Salida").toString();
					String saldoTarjeta= resultado.getString("saldo");
					estacionamiento= new SalidaEstacionamientoDTOImpl(tiempo, saldoTarjeta, fechaEntrada, horaEntrada, fechaSalida, horaSalida);
					break;
				
				case 4: //Caso de error por SQL:
					throw new Exception("Error en la ejecucion del procedimiento conectarse");
			}
		}else
		{
			throw new Exception("No se pudo ejecutar el procedimiento conectarse");
		} 
		return estacionamiento;
		//Fin datos estáticos de prueba
		
	}

}
