package parquimetros.modelo.inspector;

import parquimetros.utils.Fechas;

import java.sql.Statement;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import parquimetros.utils.Fechas;
import parquimetros.modelo.ModeloImpl;
import parquimetros.modelo.beans.InspectorBean;
import parquimetros.modelo.beans.ParquimetroBean;
import parquimetros.modelo.beans.ParquimetroBeanImpl;
import parquimetros.modelo.beans.UbicacionBean;
import parquimetros.modelo.beans.UbicacionBeanImpl;
import parquimetros.modelo.inspector.dao.DAOParquimetro;
import parquimetros.modelo.inspector.dao.DAOParquimetroImpl;
import parquimetros.modelo.inspector.dao.DAOInspector;
import parquimetros.modelo.inspector.dao.DAOInspectorImpl;
import parquimetros.modelo.inspector.dao.DAOAutomovil;
import parquimetros.modelo.inspector.dao.DAOAutomovilImpl;
//import parquimetros.modelo.inspector.dao.datosprueba.DAOParquimetrosDatosPrueba;
//import parquimetros.modelo.inspector.dao.datosprueba.DAOUbicacionesDatosPrueba;
import parquimetros.modelo.inspector.dto.EstacionamientoPatenteDTO;
import parquimetros.modelo.inspector.dto.EstacionamientoPatenteDTOImpl;
import parquimetros.modelo.inspector.dto.MultaPatenteDTO;
import parquimetros.modelo.inspector.dto.MultaPatenteDTOImpl;
import parquimetros.modelo.inspector.exception.AutomovilNoEncontradoException;
import parquimetros.modelo.inspector.exception.ConexionParquimetroException;
import parquimetros.modelo.inspector.exception.InspectorNoAutenticadoException;
import parquimetros.modelo.inspector.exception.InspectorNoHabilitadoEnUbicacionException;
import parquimetros.utils.Mensajes;

public class ModeloInspectorImpl extends ModeloImpl implements ModeloInspector {

	private static Logger logger = LoggerFactory.getLogger(ModeloInspectorImpl.class);	
	
	public ModeloInspectorImpl() {
		logger.debug(Mensajes.getMessage("ModeloInspectorImpl.constructor.logger"));
	}

	@Override
	public InspectorBean autenticar(String legajo, String password) throws InspectorNoAutenticadoException, Exception {
		logger.info(Mensajes.getMessage("ModeloInspectorImpl.autenticar.logger"), legajo, password);

		if (legajo==null || legajo.isEmpty() || password==null || password.isEmpty()) {
			throw new InspectorNoAutenticadoException(Mensajes.getMessage("ModeloInspectorImpl.autenticar.parametrosVacios"));
		}
		DAOInspector dao = new DAOInspectorImpl(this.conexion);
		return dao.autenticar(legajo, password);		
	}
	
	@Override
	public ArrayList<UbicacionBean> recuperarUbicaciones() throws Exception {
		
		logger.info(Mensajes.getMessage("ModeloInspectorImpl.recuperarUbicaciones.logger"));
		/** 
		 * TODO Debe retornar una lista de UbicacionesBean con todas las ubicaciones almacenadas en la B.D. 
		 *      Debería propagar una excepción si hay algún error en la consulta. 
		 *      
		 *      Importante: Para acceder a la B.D. utilice la propiedad this.conexion (de clase Connection) 
		 *      que se hereda al extender la clase ModeloImpl.       
		 *      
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
			//Agrego la ubicacion a la tabla de ubicaciones a retornar.
			ubicaciones.add(ubicacion);
		}
		stmt.close();
		return ubicaciones;
	}

	@Override
	public ArrayList<ParquimetroBean> recuperarParquimetros(UbicacionBean ubicacion) throws Exception {
		
		logger.info(Mensajes.getMessage("ModeloInspectorImpl.recuperarParquimetros.logger"),ubicacion.toString());
		
		/** 
		 * TODO Debe retornar una lista de ParquimetroBean con todos los parquimetros que corresponden a una ubicación.
		 * 		Debería propagar una excepción si hay algún error en la consulta.
		 *            
		 *      Importante: Para acceder a la B.D. utilice la propiedad this.conexion (de clase Connection) 
		 *      que se hereda al extender la clase ModeloImpl.      
		 *      
		 */

		ArrayList<ParquimetroBean> parquimetros = new ArrayList<ParquimetroBean>();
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
			//Agrego parquimetro a lista de parquimetros en ubicacion dada.
			parquimetros.add(parquimetro);

		}
		return parquimetros;
	}

	@Override
	public void conectarParquimetro(ParquimetroBean parquimetro, InspectorBean inspectorLogueado) throws ConexionParquimetroException, Exception {
		// es llamado desde Controlador.conectarParquimetro
  
		logger.info(Mensajes.getMessage("ModeloInspectorImpl.conectarParquimetro.logger"),parquimetro.toString());
		
		/** TODO Simula la conexión al parquímetro con el inspector que se encuentra logueado en el momento 
		 *       en que se ejecuta la acción. 
		 *       
		 *       Debe verificar si el inspector está habilitado a acceder a la ubicación del parquímetro 
		 *       en el dia y hora actual, segun la tabla asociado_con. 
		 *       Sino puede deberá producir una excepción ConexionParquimetroException.     
		 *       En caso exitoso se registra su acceso en la tabla ACCEDE y retorna exitosamente.		         
		 *     
		 *       Si hay un error no controlado se produce una Exception genérica.
		 *       
		 *       Importante: Para acceder a la B.D. utilice la propiedad this.conexion (de clase Connection) 
		 *       que se hereda al extender la clase ModeloImpl.
		 *  
		 * @param parquimetro
		 * @throws ConexionParquimetroException
		 * @throws Exception
		 */		
		//Realizo la consulta sql de verificacion:
		String sql="SELECT * FROM Asociado_con WHERE legajo=? AND calle=? AND altura=?";
		PreparedStatement stmt= this.conexion.prepareStatement(sql);
		stmt.setInt(1, inspectorLogueado.getLegajo());
		stmt.setString(2, parquimetro.getUbicacion().getCalle());
		stmt.setInt(3, parquimetro.getUbicacion().getAltura());
		ResultSet rs= stmt.executeQuery();

		boolean habilitado=false;
		while(rs.next() & !habilitado)//Ya que para mismo legajo, calle y alturas pueden existir varias tuplas, verificamos que alguna cumpla que este verificado el inspector para acceder.
		{
			habilitado=chequearDiaTurno(rs);
		}

		if(habilitado)
		{//Si esta habilitado el inspector para un parquimetro en un turno y dia especifico, se agrega a base de datos el acceso del mismo.
			sql= "INSERT INTO Accede VALUES(?, ?, ?, ?)";
			stmt= this.conexion.prepareStatement(sql);
			stmt.setInt(1, inspectorLogueado.getLegajo());
			stmt.setInt(2, parquimetro.getId());
			Date date= new Date();
			stmt.setString(3, Fechas.convertirDateAStringDB(date));
			stmt.setString(4, Fechas.convertirDateAHoraString(date));
			stmt.executeUpdate();
		}else
		{//Si no esta habilitado, entonces  produce una excepción ConexionParquimetroException
			throw new ConexionParquimetroException("No se pudo conectar al parquimetro indicado");
		}
	}
	//Metodo asociado:
	
	/**
	 * @param rs ResultSet asociado a una tupla en asociado_con
	 * @return V si el inspector esta habilitado para acceder a parquimetro en hora y dia Actual
	 * @throws Exception
	 */
	private boolean chequearDiaTurno(ResultSet rs) throws Exception
	{
		int dia=0;
		int horaActual= LocalDateTime.now().getHour();
		int diaActual= LocalDate.now().getDayOfWeek().getValue();
		String turno=rs.getString("turno");
		boolean diaHabilitado=false;
		boolean turnoHabilitado=false;
		String diaCargado= rs.getString("dia");
		switch(diaCargado)//Doy formato a numero con el dia cargado en BD
			{
				case "do": dia=7; break;
				case "lu": dia=1; break;
				case "ma": dia=2; break;
				case "mi": dia=3; break;
				case "ju": dia=4; break;
				case "vi": dia=5; break;
				case "sa": dia=6; break;
			} 

		diaHabilitado= dia == diaActual; 
		if ((turno.equals("m") & horaActual>=8 & horaActual<14 ) || (turno.equals("t") & horaActual>=14 & horaActual<=20 )) turnoHabilitado=true;
		return (diaHabilitado && turnoHabilitado);
	}

	@Override
	public UbicacionBean recuperarUbicacion(ParquimetroBean parquimetro) throws Exception {
		logger.info(Mensajes.getMessage("ModeloInspectorImpl.recuperarUbicacion.logger"),parquimetro.getId());
		UbicacionBean ubicacion = parquimetro.getUbicacion();
		if (Objects.isNull(ubicacion)) {
			DAOParquimetro dao = new DAOParquimetroImpl(this.conexion);
			ubicacion = dao.recuperarUbicacion(parquimetro);
		}			
		return ubicacion; 
	}

	@Override
	public void verificarPatente(String patente) throws AutomovilNoEncontradoException, Exception {
		logger.info(Mensajes.getMessage("ModeloInspectorImpl.verificarPatente.logger"),patente);
		DAOAutomovil dao = new DAOAutomovilImpl(this.conexion);
		dao.verificarPatente(patente); 
	}	
	
	@Override
	public EstacionamientoPatenteDTO recuperarEstacionamiento(String patente, UbicacionBean ubicacion) throws Exception {

		logger.info(Mensajes.getMessage("ModeloInspectorImpl.recuperarEstacionamiento.logger"),patente,ubicacion.getCalle(),ubicacion.getAltura());
		/**
		 * TODO Verifica si existe un estacionamiento abierto registrado la patente en la ubicación, y
		 *	    de ser asi retorna un EstacionamientoPatenteDTO con estado Registrado (EstacionamientoPatenteDTO.ESTADO_REGISTRADO), 
		 * 		y caso contrario sale con estado No Registrado (EstacionamientoPatenteDTO.ESTADO_NO_REGISTRADO).
		 * 
		 *      Importante: Para acceder a la B.D. utilice la propiedad this.conexion (de clase Connection) 
		 *      que se hereda al extender la clase ModeloImpl.
		 */
		///*
		//Realizo consulta para determinar si hay automovil estacionado en la ubicacion:
		String sql="SELECT * FROM estacionados WHERE patente=? AND calle=? AND altura=?";
		PreparedStatement stmt= this.conexion.prepareStatement(sql);
		stmt.setString(1, patente);
		stmt.setString(2, ubicacion.getCalle());
		stmt.setInt(3, ubicacion.getAltura());
		ResultSet hayEstacionado=stmt.executeQuery();
		logger.info("stmt.execute");

		String fechaEntrada;
		String horaEntrada;
		String estado;

		if(hayEstacionado.next())
		{//Si existe una tupla en base de datos, entonces hay un automovil con dicha patente en la ubicacion
			estado = EstacionamientoPatenteDTO.ESTADO_REGISTRADO; //Se guarda estado como registrado
			fechaEntrada=Fechas.convertirDateAString(hayEstacionado.getDate("fecha_ent"));//Fecha de entrada al estacionamiento 
			horaEntrada=hayEstacionado.getTime("hora_ent").toString();//Hora de entrada al estacionamiento.
			logger.info("Hora: "+ horaEntrada+" fecha: "+fechaEntrada+" estado: "+estado);

		}else
		{//Si no esta en la base de datos no esta registrado, se carga fecha y hora de entrada vacias.
			estado = EstacionamientoPatenteDTO.ESTADO_NO_REGISTRADO;
	        fechaEntrada = "";
	        horaEntrada = "";
		}
		return new EstacionamientoPatenteDTOImpl(patente, ubicacion.getCalle(), String.valueOf(ubicacion.getAltura()), fechaEntrada, horaEntrada, estado);
	}
	

	@Override
	public ArrayList<MultaPatenteDTO> generarMultas(ArrayList<String> listaPatentes, 
													UbicacionBean ubicacion, 
													InspectorBean inspectorLogueado) 
									throws InspectorNoHabilitadoEnUbicacionException, Exception {

		logger.info(Mensajes.getMessage("ModeloInspectorImpl.generarMultas.logger"),listaPatentes.size());		

		PreparedStatement stmtCargaMultas;// PreparedStatement que uso para cargar las multas por cada patente no registrada
		PreparedStatement stmtEstacionados;//PreparedStatement usados para obtener los estacionamientos.
		ResultSet rsEstacionado;//Resultado de estacionados.
		PreparedStatement stmtMulta;//PreparedStatement para obtener multa recien creada.
		ResultSet multaResultante;
		/** 
		 * TODO Primero verificar si el inspector puede realizar una multa en esa ubicacion el dia y hora actual 
		 *      segun la tabla asociado_con. Sino puede deberá producir una excepción de 
		 *      InspectorNoHabilitadoEnUbicacionException. 
		 *            
		 * 		Luego para cada una de las patentes suministradas, si no tiene un estacionamiento abierto en dicha 
		 *      ubicación, se deberá cargar una multa en la B.D. 
		 *      
		 *      Debe retornar una lista de las multas realizadas (lista de objetos MultaPatenteDTO).
		 *      
		 *      Importante: Para acceder a la B.D. utilice la propiedad this.conexion (de clase Connection) 
		 *      que se hereda al extender la clase ModeloImpl.      
		 */
		ArrayList<MultaPatenteDTO> multas = new ArrayList<MultaPatenteDTO>();//Lista de Multas creadas.

		//Realizo la consulta sql de verificacion:
		String sql="SELECT * FROM Asociado_con WHERE legajo=? AND calle=? AND altura=?";
		PreparedStatement stmt= this.conexion.prepareStatement(sql);
		stmt.setInt(1, inspectorLogueado.getLegajo());
		stmt.setString(2, ubicacion.getCalle());
		stmt.setInt(3, ubicacion.getAltura());
		ResultSet rs= stmt.executeQuery();

		boolean habilitado=false;
		while(!habilitado && rs.next())//Ya que para mismo legajo, calle y alturas pueden existir varias tuplas, verificamos que alguna cumpla que este verificado el inspector para acceder.
		{
			habilitado=chequearDiaTurno(rs);
		}
		if(habilitado)
		{//Si esta habilitado el inspector para el dia y ubicacion dada, se verifican las patentes suministradas:
			logger.info("Habilitado");
			for(String patente: listaPatentes)
			{//Para cada una de las patentes listadas, determino si esta en tabla estacionados.
				sql="SELECT * FROM estacionados WHERE patente=? AND calle=? AND altura=?";
				stmtEstacionados= this.conexion.prepareStatement(sql);
				stmtEstacionados.setString(1, patente);
				stmtEstacionados.setString(2, ubicacion.getCalle());
				stmtEstacionados.setInt(3, ubicacion.getAltura());
				rsEstacionado=stmtEstacionados.executeQuery();
				if(!rsEstacionado.next())
				{//Si no esta en la lista de estacionados, se procede a realizar una multa:
					logger.info("Patente: "+patente);

					//Obtenemos la fecha, hora actual y id_asociado_con para ingresar datos a DB.
					String diaMulta= Fechas.convertirDateAStringDB(new java.util.Date());
					String horaMulta=Fechas.convertirDateAHoraString(new java.util.Date());
					String id_asociado_con= Integer.toString(rs.getInt("id_asociado_con"));

					//Realizo consulta y cargo la multa en la base de datos.
					sql="INSERT INTO Multa(fecha, hora, patente, id_asociado_con) VALUES(?, ?, ?, ?)";
					stmtCargaMultas=this.conexion.prepareStatement(sql);
					stmtCargaMultas.setString(1, diaMulta);
					stmtCargaMultas.setString(2, horaMulta);
					stmtCargaMultas.setString(3, patente);
					stmtCargaMultas.setString(4, id_asociado_con);
					stmtCargaMultas.executeUpdate();//Ejecuto intruccion de insercion de multa.
					stmtCargaMultas.close();
					//Creo el DTO correspondiente a la multa recien creada:
					
					String altura= Integer.toString(ubicacion.getAltura());//Altura de calle de la ubicacion necesaria para el DTO.
					
					//Obtengo id de la multa recien creada:
					sql="select * from multa WHERE fecha=? AND patente=? AND hora=? AND id_asociado_con=?";
					stmtMulta=this.conexion.prepareStatement(sql);
					stmtMulta.setString(1, diaMulta);
					stmtMulta.setString(2, patente);
					stmtMulta.setString(3, horaMulta);
					stmtMulta.setString(4, id_asociado_con);
					
					logger.info(stmtMulta.toString());

					multaResultante= stmtMulta.executeQuery();
					logger.info("Realizan");

					multaResultante.next();//Obtengo multa recien creada.
					String numeroMulta=Integer.toString( multaResultante.getInt("numero"));
					MultaPatenteDTO multa= new MultaPatenteDTOImpl(numeroMulta, patente, ubicacion.getCalle(), altura, diaMulta, horaMulta, id_asociado_con);
					multas.add(multa);
				}//Si esta en la lista de estacionados, entonces NO se realiza nada.
			}

		}else
		{//Si no esta habilitado, entonces  produce una excepción 
			throw new InspectorNoHabilitadoEnUbicacionException("Inspector no puede realizar la multa en dia y horario.");
		}
		return multas;		
	}
}
