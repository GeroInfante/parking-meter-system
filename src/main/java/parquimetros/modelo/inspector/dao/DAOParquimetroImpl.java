package parquimetros.modelo.inspector.dao;

import java.sql.Connection;
import java.sql.ResultSet;
//import java.sql.SQLException;
import java.sql.Statement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import parquimetros.modelo.beans.InspectorBean;
import parquimetros.modelo.beans.InspectorBeanImpl;
import parquimetros.modelo.beans.ParquimetroBean;
import parquimetros.modelo.beans.UbicacionBean;
import parquimetros.modelo.beans.UbicacionBeanImpl;
import parquimetros.modelo.inspector.dao.datosprueba.DAOParquimetrosDatosPrueba;

public class DAOParquimetroImpl implements DAOParquimetro {

	private static Logger logger = LoggerFactory.getLogger(DAOParquimetroImpl.class);
	
	private Connection conexion;
	
	public DAOParquimetroImpl(Connection c) {
		this.conexion = c;
	}

	@Override
	public UbicacionBean recuperarUbicacion(ParquimetroBean parquimetro) throws Exception {
		/**
		 * TODO Recuperar  de la B.D. la ubicación de un parquimetro a patir de su ID
		 * 
		 *      Importante: Para acceder a la B.D. utilice la propiedad this.conexion (de clase Connection) 
		 *      que se inicializa en el constructor.   
		 */		
		UbicacionBean ubicacion=null;//Ubicacion a retornar.
		//Realiza consulta SQL:
		String sql="SELECT calle, altura, tarifa FROM (Parquimetros NATURAL JOIN Ubicaciones) WHERE id_parq="+parquimetro.getId();
		Statement stmt= this.conexion.createStatement();
		ResultSet ubicacionResultado= stmt.executeQuery(sql);
		if(ubicacionResultado.next())
		{//Si se encontro una ubicacion con el parquimetro dado, se crea el bean a retornar:
			ubicacion = new UbicacionBeanImpl();
			ubicacion.setCalle(ubicacionResultado.getString("calle"));
			ubicacion.setAltura(ubicacionResultado.getInt("altura"));
			ubicacion.setTarifa(ubicacionResultado.getDouble("tarifa"));
		}
		/*
		//Datos estáticos de prueba. Quitar y reemplazar por código que recupera los datos reales.
		UbicacionBean ubicacion = DAOParquimetrosDatosPrueba.obtenerUbicacion(parquimetro.getId());
		//Fin datos de prueba 
		 */
		return ubicacion;
		
	}



}
