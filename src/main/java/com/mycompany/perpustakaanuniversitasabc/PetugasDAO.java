/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.perpustakaanuniversitasabc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

/**
 *
 * @author Emily
 */
public class PetugasDAO {
    public static List<Object[]> readPetugas(){
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT id_petugas, nama_petugas, username, password "
                +"FROM Petugas ORDER BY CAST(id_petugas as UNSIGNED)";
        
        try (Connection conn = DBConnection.connectToDB();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                rows.add(new Object[]{
                rs.getString("id_petugas"),
                rs.getString("nama_petugas"),
                rs.getString("username"),
                rs.getString("password")
                        
            });
            }
        } catch (SQLException e){
            System.out.println("Error membaca data petugas " + e.getMessage());
        }
        return rows;
    }
    
    public static String generateIdPetugas(){
        String sql = "SELECT MAX(CAST(id_petugas AS UNSIGNED)) AS max_id FROM Petugas";
        try(Connection conn = DBConnection.connectToDB();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()){
            if(rs.next()){
                    int nextNum = rs.getInt("max_id") +1;
                    return String.valueOf(nextNum);
                }
        } catch (SQLException e){
            System.out.println("Error generate ID petugas: " + e.getMessage());
        }
        return null;
    }
    
    public static boolean insertPetugas(String nama_petugas, String username, String plainPassword){
        String id_petugas = generateIdPetugas();
        if (id_petugas == null){
            return false;
        }
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        String sql = "INSERT INTO Petugas (id_petugas, nama_petugas, username, password) "
                +"VALUES (?,?,?,?)";
        
        try(Connection conn = DBConnection.connectToDB();
                PreparedStatement ps = conn.prepareStatement(sql)){
            
            ps.setString(1, id_petugas);
            ps.setString(2, nama_petugas);
            ps.setString(3, username);
            ps.setString(4, hashedPassword);
            
            return ps.executeUpdate()>0;
        } catch (SQLException e){
            System.out.println("Error tambah petugas: " + e.getMessage());
            return false;
        }
        //for checking in FormLogin
//        boolean cocok = BCrypt.checkpw(inputPassword, storedHashFromDB);
    }
    
    public static boolean updatePetugas(String id_petugas, String nama_petugas, String username, String newPassword){
        boolean gantiPassword = (newPassword != null && !newPassword.trim().isEmpty());
        String sql = gantiPassword
                ? "UPDATE Petugas SET nama_petugas = ?, username = ?, password = ? WHERE id_petugas = ?"
                : "UPDATE Petugas SET nama_petugas = ?, username = ? WHERE id_petugas = ?";
        
        try(Connection conn = DBConnection.connectToDB();
                PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, nama_petugas);
            ps.setString(2, username);
            if (gantiPassword){
                String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
                ps.setString(3, hashedPassword);
                ps.setString(4, id_petugas);
            } else{
                ps.setString(3, id_petugas);
            }
            return ps.executeUpdate() >0;
        } catch (SQLException e){
            System.out.println("Error ubah petugas: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean deletePetugas(String id_petugas) {
        String sql = "DELETE FROM Petugas WHERE id_petugas = ?";
        
        try (Connection conn = DBConnection.connectToDB();
                PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1,id_petugas);
            return ps.executeUpdate()>0;
        } catch (SQLException e){
            System.out.println("Error hapus petugas: " + e.getMessage());
            return false;
        }
    }
    
    public static String[] login(String username, String plainPassword) {
        if (username == null || plainPassword == null || username.trim().isEmpty() || plainPassword.isEmpty()){
            return null;
        }
        String sql = "SELECT id_petugas, nama_petugas, username, password "
                + "FROM Petugas WHERE username = ?";
        
        try (Connection conn = DBConnection.connectToDB();
                PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, username);
            
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    String storedHash = rs.getString("password");
                System.out.println("Row found! Hash length = " + (storedHash == null ? "null" : storedHash.length()));
                System.out.println("Starts with: " + (storedHash != null && storedHash.length() >= 7 ? storedHash.substring(0, 7) : storedHash));
                
                if (storedHash != null && BCrypt.checkpw(plainPassword, storedHash)){
                    return new String[]{
                        rs.getString("id_petugas"),
                        rs.getString("nama_petugas"),
                        rs.getString("username")
                        };
                    }
                
                } 
            } catch(IllegalArgumentException e){
                        System.out.println("Format password di databanse belum berupa hash BCrypt " + e.getMessage());
                        
                        }
        } catch (SQLException e){
            System.out.println("Error login petugas: " + e.getMessage());
        }
        return null;
    }
}
