/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.perpustakaanuniversitasabc;

/**
 *
 * @author Emily
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/perpustakaan_universitas_abc";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    
    public static Connection connectToDB() throws SQLException{
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

}
