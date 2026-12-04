package cl.duoc.wagashi.conexion;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conn = ConexionBD.getConnection()) {

            System.out.println("Conexión exitosa");

        } catch (SQLException e) {

            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}