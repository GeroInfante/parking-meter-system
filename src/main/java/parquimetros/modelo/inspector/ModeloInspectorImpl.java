package parquimetros.modelo.inspector;

import java.sql.Statement;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
			//Agrego la ubicacion a la lista de ubicaciones a retornar.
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
		while(rs.next() & !habilitado)//Ya que para mismo legajo, calle y alturas pueden existir varias tuplas, verificamos que alguna cumpla con que este verificado el inspector para acceder.
		{
			habilitado=chequearDiaTurno(rs);
		}

		if(habilitado)
		{//Si esta habilitado el inspector para un parquimetro en un turno y dia especifico, se agrega a base de datos el acceso del mismo.
			sql= "INSERT INTO Accede VALUES(?, ?, ?, ?)";
			stmt= this.conexion.prepareStatement(sql);
			stmt.setInt(1, inspectorLogueado.getLegajo());
			stmt.setInt(2, parquimetro.getId());
			stmt.setDate(3, obtenerDia());
			stmt.setTime(4, obtenerTiempo());
			stmt.executeUpdate();
		}else
		{//Si no esta habilitado, entonces  produce una excepción ConexionParquimetroException
			throw new ConexionParquimetroException("No se pudo conectar al parquimetro indicado");
		}
	}
	//Metodos asociados:

	private java.sql.Date obtenerDia() throws Exception
	{
		Statement stmtDate= this.conexion.createStatement();
		ResultSet rsDate= stmtDate.executeQuery("SELECT CURDATE() AS fecha");
		rsDate.next();
		java.sql.Date diaActual=rsDate.getDate("fecha");
		return diaActual;
	}

	private Time obtenerTiempo() throws Exception
	{
		Statement stmtTime= this.conexion.createStatement();
		ResultSet rsTime= stmtTime.executeQuery("SELECT CURTIME() AS tiempo");
		rsTime.next();
		Time tiempoActual=rsTime.getTime("tiempo");
		return tiempoActual;
	}

	private int horaActual() throws Exception
	{
		Statement stmtTime= this.conexion.createStatement();
		ResultSet rsTime= stmtTime.executeQuery("SELECT HOUR(CURTIME()) AS hora");
		rsTime.next();
		int horaActual= rsTime.getInt("hora");
		return horaActual;
	}

	private int obtenerNroDia(java.sql.Date dia) throws Exception
	{
		String sql="SELECT DAYOFWEEK(?) AS nroDia";
		PreparedStatement stmtNroDia= this.conexion.prepareStatement(sql);
		stmtNroDia.setDate(1, dia);

		ResultSet rsNroDia= stmtNroDia.executeQuery();
		rsNroDia.next();
		int nroDia=rsNroDia.getInt("nroDia");
		return nroDia;
	}

	private java.sql.Timestamp obtenerDiaTiempo() throws Exception
	{
		Statement stmtDate= this.conexion.createStatement();
		ResultSet rsDate= stmtDate.executeQuery("SELECT NOW() AS fecha");
		rsDate.next();
		java.sql.Timestamp diaActual=rsDate.getTimestamp("fecha");
		return diaActual;
	} 
	/**
	 * @param rs ResultSet asociado a una tupla en asociado_con
	 * @return V si el inspector esta habilitado para acceder a parquimetro en hora y dia Actual
	 * @throws Exception
	 */
	private boolean chequearDiaTurno(ResultSet rs) throws Exception
	{
		int dia=0;
		int horaActual= horaActual();//Obtengo hora actual del servidor.
		int diaActual= obtenerNroDia(obtenerDia());//Obtengo el numero del dia actual del servidor(1 domingo,.., 7 sabado).

		String turno=rs.getString("turno");//Turno asociado a la tupla de asociado_con, rs.

		boolean diaHabilitado=false;
		boolean turnoHabilitado=false;
		String diaCargado= rs.getString("dia");//Dia con letras (do, lu, ma, .., sa) asociado a la tupla de asociado_con, rs.

		switch(diaCargado)//Doy formato a numero con el dia cargado en BD
			{
				case "do": dia=1; break;
				case "lu": dia=2; break;
				case "ma": dia=3; break;
				case "mi": dia=4; break;
				case "ju": dia=5; break;
				case "vi": dia=6; break;
				case "sa": dia=7; break;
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

		String fechaEntrada;//Fecha de entrada al estacionamiento.
		String horaEntrada;//Hora de entrada al estacionamiento.
		String estado;// Estado del estacionamiento, si esta registrado o no.

		if(hayEstacionado.next())
		{//Si existe una tupla en base de datos, entonces hay un automovil con dicha patente en la ubicacion, se lo registra.
			estado = EstacionamientoPatenteDTO.ESTADO_REGISTRADO; //Se guarda estado como registrado
			fechaEntrada=Fechas.convertirDateAString(hayEstacionado.getDate("fecha_ent"));//Fecha de entrada al estacionamiento almacenada en BD.
			horaEntrada=hayEstacionado.getTime("hora_ent").toString();//Hora de entrada al estacionamiento almacenada en BD.
			logger.info("Hora: "+ horaEntrada+" fecha: "+fechaEntrada+" estado: "+estado);

		}else
		{//Si no esta en la base de datos, no esta registrado, se carga fecha y hora de entrada vacias.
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

		PreparedStatement stmtCargaMultas;// PreparedStatement usado para cargar las multas por cada patente no registrada
		PreparedStatement stmtEstacionados;//PreparedStatement usado para obtener los estacionamientos.
		ResultSet rsEstacionado;//Resultado de estacionados.
		Statement stmtMulta;//Statement para obtener el ID de multa recien creada.
		ResultSet multaResultante;//Multa creada.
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

		//Realizo la consulta sql de verificacion con respecto al legajo del inspector, calle y altura de la ubicacion:
		String sql="SELECT * FROM Asociado_con WHERE legajo=? AND calle=? AND altura=?";
		PreparedStatement stmt= this.conexion.prepareStatement(sql);
		stmt.setInt(1, inspectorLogueado.getLegajo());
		stmt.setString(2, ubicacion.getCalle());
		stmt.setInt(3, ubicacion.getAltura());
		ResultSet rs= stmt.executeQuery();

		boolean habilitado=false;

		while(!habilitado && rs.next())//Ya que para mismo legajo, calle y alturas pueden existir varias tuplas, se verifica que cumpla con dia y turno asociado.
		{
			habilitado=chequearDiaTurno(rs);
		}

		if(habilitado)
		{//Si esta habilitado el inspector para el dia y ubicacion dada, se verifican las patentes suministradas:
			logger.info("Habilitado");
			for(String patente: listaPatentes)
			{//Para cada una de las patentes listadas, se determina si esta en tabla estacionados.
				sql="SELECT * FROM estacionados WHERE patente=? AND calle=? AND altura=?";
				stmtEstacionados= this.conexion.prepareStatement(sql);
				stmtEstacionados.setString(1, patente);
				stmtEstacionados.setString(2, ubicacion.getCalle());
				stmtEstacionados.setInt(3, ubicacion.getAltura());
				rsEstacionado=stmtEstacionados.executeQuery();
				
				if(!rsEstacionado.next())
				{//Si no esta en la lista de estacionados, se procede a realizar una multa:
					logger.info("Patente: "+patente);
					//Se obtiene la fecha, hora actual y id_asociado_con para ingresar datos a DB.
					Date date = new Date(obtenerDiaTiempo().getTime());//Creo Objeto Date con tiempo y dia obtenido en base de datos, para luego obtener su string con clase Fechas.

					String diaMulta= Fechas.convertirDateAStringDB(date);
					String horaMulta=Fechas.convertirDateAHoraString(date);
					String id_asociado_con= Integer.toString(rs.getInt("id_asociado_con"));

					//Realizo consulta de update y cargo la multa en la base de datos.
					sql="INSERT INTO Multa(fecha, hora, patente, id_asociado_con) VALUES(?, ?, ?, ?)";
					stmtCargaMultas=this.conexion.prepareStatement(sql);
					stmtCargaMultas.setString(1, diaMulta);
					stmtCargaMultas.setString(2, horaMulta);
					stmtCargaMultas.setString(3, patente);
					stmtCargaMultas.setString(4, id_asociado_con);
					stmtCargaMultas.executeUpdate();//Ejecuto intruccion de insercion de multa.
					stmtCargaMultas.close();
					
					//Se crea el DTO correspondiente a la multa recien creada, para ello se obtiene :
					String altura= Integer.toString(ubicacion.getAltura());//Altura de calle de la ubicacion necesaria para el DTO.
					
					//Se realiza consulta para obtener el id de la multa recien creada:
					sql="select LAST_INSERT_ID()";
					stmtMulta=this.conexion.createStatement();
					multaResultante= stmtMulta.executeQuery(sql);

					multaResultante.next();//Obtengo id de multa recien creada.
					String numeroMulta=Integer.toString( multaResultante.getInt("LAST_INSERT_ID()"));

					diaMulta= Fechas.convertirDateAString(date);//De esta manera en la vista la fecha se ve bien, y en Base de datos esta cargado de la manera nativa del servidor.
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
