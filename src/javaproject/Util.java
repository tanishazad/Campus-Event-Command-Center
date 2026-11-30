
package javaproject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Util {
    String url = "jdbc:mysql://localhost:3306/campus_event";
    String username = "root";
    String password = "Tanish.0830";
 
    Connection sqlConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}



