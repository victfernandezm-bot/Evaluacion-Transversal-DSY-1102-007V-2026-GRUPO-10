package gestionisp.app.dao;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionDataBase {

    private static ConnectionDataBase instance;

    private static final String URL = "jdbc:oracle:thin:@oracledb_high?TNS_ADMIN=/home/ccarreno/Downloads/Wallet_oracledb";
    private static final String USER = "admin";
    private static final String PASSWORD = "Oracle.DB.2026";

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

    public Connection getConnection() {
        return this.connection;
    }



}