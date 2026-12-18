package gestionisp.app.dao;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionDataBase {

    private static ConnectionDataBase instance;

    private static final String URL = "jdbc:oracle:thin:@basededatos_high?TNS_ADMIN=/Users/railock/Proyectos/Wallet_basededatos";
    private static final String USER = "ADMIN";
    private static final String PASSWORD = "Basededatos2026";

    private Connection connection;

    private ConnectionDataBase() throws SQLException {
        this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("Connection established successfully.");
    }

    public static ConnectionDataBase getInstance() throws SQLException {
        if (instance == null) {
            instance = new ConnectionDataBase();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
    if (connection == null || connection.isClosed()) {
        connection = DriverManager.getConnection(URL, USER, PASSWORD);
    }
    return connection;
}



}