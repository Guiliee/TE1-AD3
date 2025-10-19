//2.	Crea un programa Java que te permita modificar el nombre de una asistente. 
//El programa recibe desde la línea de comandos o consola el dni del asistente. A partir de ese dato 
//mostrará por pantalla el nombre almacenado actualmente y nos pedirá un nuevo nombre. Si el usuario 
//no escribe un nuevo nombre no se realizará ninguna modificación en la BBDD.

package TareaEvaluacion;

import java.sql.*;
import java.util.*;

public class Ejercicio2 {
	
	public static void main(String[] args) {
		
		String url = "jdbc:mysql://localhost:3306/dbeventos";
	    String user = "dbeventos";
	    String password = "dbeventos";
		
		Connection c= null;
		Statement s=null;
		Statement s2=null;
		ResultSet rs=null;
		Scanner teclado=new Scanner(System.in);
		
		try {
			//Primera consulta para conseguir el nombre a traves de la lectura del dni
			System.out.print("Introduce el DNI del asistente del que quiera modificar el nombre: ");
			String dni = teclado.nextLine();
			
			c = DriverManager.getConnection(url,user,password);
			
			s = c.createStatement();
			
			rs = s.executeQuery("SELECT NOMBRE FROM ASISTENTES WHERE DNI='" + dni + "'");
			
			while(rs.next()) {
				System.out.print("El nombre almacenado actualmente es: " + rs.getString(1) + "\n");
			}
			
			//Peticion de nuevo nombre
			System.out.print("Introduce el nuevo nombre del asistente: ");
			String nuevoNombre = teclado.nextLine();
			
			//Si se deja en blanco no se actualiza
			if (!nuevoNombre.isBlank()) {
				try{
					s2 =c.createStatement();
					int numFilas = s2.executeUpdate("UPDATE ASISTENTES SET NOMBRE='" + nuevoNombre +"' WHERE DNI='" + dni + "'");
					
					System.out.print("Filas actualizadas: "+ numFilas);	
					
				} catch (SQLException e) {
					e.printStackTrace();
				} catch (Exception e) {
		            System.err.println("Error de conexion: " + e.getMessage());
		        }
			} else {
				System.out.print("No se ha actualizado ");	
			}
			
			teclado.close();
			
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (Exception e) {
         System.err.println("Error de conexion: " + e.getMessage());
     }
	}

}