/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.perpustakaanuniversitasabc;

/**
 *
 * @author Emily
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class PerpustakaanUniversitasABC {

    public static void main(String[] args) {
        try(Connection conn = DBConnection.connectToDB()){
        System.out.println("DB CONNECTION SUCCESSFULL YASSSS");
    }catch (SQLException e){
        System.out.println("Failed :o " + e.getMessage());
        e.printStackTrace();
    }
        MahasiswaDAO.readMahasiswa();
        new FormLogin().setVisible(true);
    }
    
    
}
