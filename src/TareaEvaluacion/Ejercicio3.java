//3.Crea un programa que permita registrar un asistente a un evento. Se pedirá el dni. 
//Se mostrará en consola el listado de eventos, cada uno con un número y se le pedirá al usuario 
//que elija el evento. Si el dni no se encuentra en la BD se guarda en la tabla de asistentes. 
//Si el evento ya alcanzó su capacidad máxima (basado en la ubicación), el programa debe negar la entrada. 
//Se debe controlar que el dni tenga formato de 8 números y una letra seguido.

package TareaEvaluacion;

import java.sql.*;
import java.util.*;

public class Ejercicio3 {
	
	private static Scanner teclado= new Scanner(System.in);
	private static final String url = "jdbc:mysql://localhost:3306/dbeventos";
	private static final String user = "dbeventos";
	private static final String password = "dbeventos";
	
	//Método main del programa
	public static void main(String[] args) {
		
		
		try (Connection c= DriverManager.getConnection(url,user,password)){
			
			//Pedimos dni y nombre
			String dni= pedirDNI();
			String nombre = obtenerNombreAsistente(c, dni);
			
			//Mostramos tabla de eventos
			mostrarEventos(c);
			
			//Elegimos el evento 
			System.out.println("Elige el numero del evento al que quiere asistir: ");
			int evento = teclado.nextInt();
			
			//Comprobamos la capacidad del evento y registramos al asistente
			comprobarYRegistrarEvento(c, dni, nombre, evento);
			
			
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (Exception e) {
         System.err.println("Error de conexion: " + e.getMessage());
     }
		
		teclado.close();
	}
	
	//Método para pedir el dni
	public static String pedirDNI() {
		String dni;
		do {
			System.out.println("Introduce el DNI del asistente: ");
			dni = teclado.nextLine().toUpperCase();
			
			//Validamos formato del dni antes de continuar
			if(!dni.matches("\\d{8}[A-Z]")) {
			    System.out.println("DNI no válido. Debe tener 8 números y una letra mayúscula al final.");
			}
		} while (!dni.matches("\\d{8}[A-Z]"));
		return dni;
	}
	
	//Método para pedir el nombre
	public static String obtenerNombreAsistente(Connection c, String dni) throws SQLException{
		
		//Consultamos nombre
		Statement sNom = c.createStatement();
		ResultSet rsNom = sNom.executeQuery("SELECT NOMBRE FROM ASISTENTES WHERE DNI='" + dni + "'");
		
		//Si existe el dni, dará el nombre
		String nombre;
		
		if (rsNom.next()) {
			nombre = rsNom.getString(1); 
		    System.out.println("Estas realizando la reserva para: " + nombre);
		//Si no existe, pedirá le nombre y lo registrará en la tabla	
		} else {
			System.out.println("No se encontró un asistente con el dni proporcionado");
			System.out.println("Introduce el nombre del asistente: ");
			nombre = teclado.nextLine();
			
			PreparedStatement sNuevoAsis=c.prepareStatement("INSERT INTO ASISTENTES (DNI,NOMBRE) VALUES (?,?)");
			sNuevoAsis.setString(1, dni);
			sNuevoAsis.setString(2, nombre);
			sNuevoAsis.executeUpdate();
		}
		return nombre;
	}
	
	//Método para mostrar la lista de eventos
	public static void mostrarEventos(Connection c) throws SQLException {
		Statement sLista = c.createStatement();
		ResultSet rsLista = sLista.executeQuery("SELECT \r\n"
				+ " e.id_evento, \r\n"
				+ "	e.nombre_evento, \r\n"
				+ "	u.capacidad, \r\n"
				+ "	count(a.dni) \r\n"
				+ "FROM eventos e\r\n"
				+ "JOIN asistentes_eventos a ON e.id_evento=a.id_evento\r\n"
				+ "JOIN ubicaciones u ON e.id_ubicacion=u.id_ubicacion\r\n"
				+ "GROUP BY e.id_evento, e.nombre_evento, u.capacidad;");
		
		while(rsLista.next()) {
			System.out.print(rsLista.getInt(1) + ". ");
			System.out.print(rsLista.getString(2) + " - ");
			System.out.print("Espacios disponibles: " + (rsLista.getInt(3) - rsLista.getInt(4)) + "\n");
		}
	}
	
	//Método para comprobar la capacidad del evento y registrar al asistente
	public static void comprobarYRegistrarEvento(Connection c, String dni, String nombre, int evento) throws SQLException{
		
		//Comprobamos la capacidad del evento
		PreparedStatement sCapacidad = c.prepareStatement("SELECT \r\n"
				+ "  u.capacidad, COUNT(ae.dni) AS inscritos\r\n"
				+ " FROM eventos e \r\n"
				+ " JOIN ubicaciones u ON e.id_ubicacion = u.id_ubicacion \r\n"
				+ " JOIN asistentes_eventos ae ON e.id_evento = ae.id_evento \r\n"
				+ " WHERE e.id_evento = ? \r\n"
				+ " GROUP BY u.capacidad;");
		sCapacidad.setInt(1, evento);
		
		ResultSet rsCapacidad= sCapacidad.executeQuery();
		
		while(rsCapacidad.next()) {
			int capacidad = rsCapacidad.getInt("capacidad");
		    int inscritos = rsCapacidad.getInt("inscritos");
		    int disponibles = capacidad - inscritos;
		    
		    if (disponibles <= 0) {
		        System.out.println("El evento alcanzó su capacidad máxima. No se puede registrar más asistentes.");
		        return;
		    } else {
		    	PreparedStatement sEvento = c.prepareStatement("INSERT INTO ASISTENTES_EVENTOS (DNI,ID_EVENTO) VALUES (?,?)");
				sEvento.setString(1, dni);
				sEvento.setInt(2, evento);
				sEvento.executeUpdate();
				System.out.println(nombre + " se ha registrado correctamente en el evento.");
		    }
		}
	}
}
