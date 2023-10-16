package parquimetros.modelo.inspector.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import parquimetros.modelo.beans.InspectorBean;
import parquimetros.modelo.beans.InspectorBeanImpl;
import parquimetros.modelo.inspector.exception.InspectorNoAutenticadoException;
import parquimetros.utils.Mensajes;

public class DAOInspectorImpl implements DAOInspector {

	private static Logger logger = LoggerFactory.getLogger(DAOInspectorImpl.class);
	
	private Connection conexion;
	
	public DAOInspectorImpl(Connection c) {
		this.conexion = c;
	}

	@Override
	public InspectorBean autenticar(String legajo, String password) throws InspectorNoAutenticadoException, Exception {
		/** 
		 * TODO Código que autentica que exista en la B.D. un legajo de inspector y que el password corresponda a ese legajo
		 *      (recuerde que el password guardado en la BD está encriptado con MD5) 
		 *      En caso exitoso deberá retornar el inspectorBean.
		 *      Si la autenticación no es exitosa porque el legajo no es válido o el password es incorrecto
		 *      deberá generar una excepción InspectorNoAutenticadoException 
		 *      y si hubo algún otro error deberá producir y propagar una Exception.
		 *      
		 *      Importante: Para acceder a la B.D. utilice la propiedad this.conexion (de clase Connection) 
		 *      que se inicializa en el constructor.      
		 */
		logger.info("Se verifica el inspector con legajo: "+legajo);
		InspectorBean inspector;
		//Realizo consulta Sql:
		String sql="SELECT * FROM Inspectores WHERE legajo=? AND password=md5(?)";
		PreparedStatement stmt =this.conexion.prepareStatement(sql);
		stmt.setString(1, legajo);
		stmt.setString(2, password);
		ResultSet inspectorResultado= stmt.executeQuery();
		inspector= null;
		if(inspectorResultado.next())
		{//Si se encontro un inspector con legajo y password dados, se procede a crear respectivo bean.
			logger.info("Hay inspector con legajo"+legajo);
			inspector= new InspectorBeanImpl();
			inspector.setLegajo(Integer.parseInt(legajo));
			inspector.setDNI(inspectorResultado.getInt("dni"));
			inspector.setNombre(inspectorResultado.getString("nombre"));
			inspector.setApellido(inspectorResultado.getString("apellido"));
			inspector.setPassword(inspectorResultado.getString("password"));
		}else
		{//Si no existe inspector con legajo y contrasena dada, se realiza una exeption:
			throw new InspectorNoAutenticadoException(Mensajes.getMessage("DAOInspectorImpl.autenticar.inspectorNoAutenticado"));
		}	
		return inspector;
	}	


}
