// 1.Crea un programa Java que muestre por pantalla un listado de eventos,
// junto con el número de asistentes, ubicación y dirección. 

package TareaEvaluacion;

import java.sql.*;

public class Ejercicio1 {
	
	public static void main(String[] args) {
			
			String url = "jdbc:mysql://localhost:3306/dbeventos";
		    String user = "dbeventos";
		    String password = "dbeventos";
			
			Connection c= null;
			Statement s=null;
			ResultSet rs=null;
			
			try {
				
				c = DriverManager.getConnection(url,user,password);
				
				s = c.createStatement();
				
				rs = s.executeQuery("SELECT \r\n"
						+ "	e.nombre_evento, \r\n"
						+ "	count(a.dni),\r\n"
						+ " u.nombre,\r\n"
						+ " u.direccion \r\n"
						+ "FROM eventos e\r\n"
						+ "INNER JOIN asistentes_eventos a ON e.id_evento=a.id_evento\r\n"
						+ "INNER JOIN ubicaciones u ON e.id_ubicacion=u.id_ubicacion\r\n"
						+ "GROUP BY e.nombre_evento, u.nombre, u.direccion;");
				
				System.out.printf("%-30s | %-10s | %-35s | %-30s%n",
					    "Evento", "Asistentes", "Ubicación", "Dirección");
				
				System.out.println("-".repeat(110));
				
				while(rs.next()) {
					System.out.printf("%-30s | %-10s | %-35s | %-30s%n",
						    rs.getString(1), rs.getInt(2), rs.getString(3), rs.getString(4));
				}
				
				
			} catch (SQLException e) {
				e.printStackTrace();
			} catch (Exception e) {
	            System.err.println("Error de conexion: " + e.getMessage());
	        }
		}
}
