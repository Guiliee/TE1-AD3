// 4.Crea un programa Java que consulte la cantidad de asistentes a un evento específico utilizando 
// la función almacenada obtener_numero_asistentes. La función recibe como parámetro el código del 
// evento y devuelve el número de asistentes a dicho evento. 

package TareaEvaluacion;

import java.sql.*;
import java.util.Scanner;

public class Ejercicio4 {
	
	private static Scanner teclado= new Scanner(System.in);
	private static final String url = "jdbc:mysql://localhost:3306/dbeventos?serverTimezone=UTC";
	private static final String user = "dbeventos";
	private static final String password = "dbeventos";
	
	//Método main del programa
	public static void main(String[] args) {
		
		try (Connection c= DriverManager.getConnection(url,user,password)){
			
			//Mostramos lista de eventos
			mostrarEventos(c);
			
			//Elegimos el evento 
			System.out.println("Introduce el ID del evento para consultar la cantidad de asistentes: ");
			int evento = teclado.nextInt();
			
			//Llamamos al procedimiento
			CallableStatement cs = c.prepareCall("{call obtener_numero_asistentes(?,?)}");
			
			//Definimos los parametros
			cs.setInt(1, evento);
			cs.registerOutParameter(2, java.sql.Types.INTEGER);
			
			//Ejecutamos
			cs.execute();
			
			int asistentes = cs.getInt(2);
			System.out.println("El numero de asistentes para el evento seleccionado es: " + asistentes);
			
			
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (Exception e) {
         System.err.println("Error de conexion: " + e.getMessage());
     }
			
	}
	
	//Método para mostrar la lista de eventos
		public static void mostrarEventos(Connection c) throws SQLException {
			Statement sLista = c.createStatement();
			ResultSet rsLista = sLista.executeQuery("SELECT \r\n"
					+ " id_evento, \r\n"
					+ "	nombre_evento \r\n"
					+ "FROM eventos \r\n"
					+ "GROUP BY id_evento, nombre_evento;");
			
			System.out.println("Lista de eventos:");
			
			while(rsLista.next()) {
				System.out.print(rsLista.getInt(1) + ". ");
				System.out.println(rsLista.getString(2));
			}
			
			System.out.println();
		}
}
