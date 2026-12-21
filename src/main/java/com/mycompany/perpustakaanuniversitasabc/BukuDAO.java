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

/**
 *
 * @author Emily
 */
public class BukuDAO {
    public static List<Object[]> readBuku(){
        List<Object[]> rows = new ArrayList<>();
        
        String sql = "SELECT id_buku, judul, pengarang, tahun_terbit, stok "
                +"FROM Buku ORDER BY CAST(id_buku AS UNSIGNED)";
        
        try (Connection conn = DBConnection.connectToDB();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
            while (rs.next()){
                rows.add(new Object[]{
                    rs.getString("id_buku"),
                    rs.getString("judul"),
                    rs.getString("pengarang"),
                    rs.getInt("tahun_terbit"),
                    rs.getInt("stok")
                });
            }
        } catch (SQLException e){
            System.out.println("Error membaca data buku " + e.getMessage() );
        }
        return rows;
    }
    
   public static String generateIdBuku(){
       String sql = "SELECT MAX(CAST(id_buku AS UNSIGNED)) AS max_id FROM Buku";
       try(Connection conn = DBConnection.connectToDB();
               PreparedStatement ps = conn.prepareStatement(sql);
               ResultSet rs = ps.executeQuery()){
           if(rs.next()){
               int nextNum = rs.getInt("max_id")+1;
               return String.valueOf(nextNum);
           }
           } catch (SQLException e){
                   System.out.println("Error generate ID buku: " +e.getMessage());
                   }
           return null;
       }
   
   public static boolean insertBuku(String judul, String pengarang, int tahun_terbit, int stok){
       String id_buku = generateIdBuku();
       if (id_buku == null){
           return false;}
       
       String sql = "INSERT INTO Buku (id_buku, judul, pengarang, tahun_terbit, stok)"
               + " VALUES (?,?,?,?,?)";
       
       try (Connection conn = DBConnection.connectToDB();
       PreparedStatement ps = conn.prepareStatement(sql)){
           ps.setString(1,id_buku);
           ps.setString(2,judul);
           ps.setString(3,pengarang);
           ps.setInt(4,tahun_terbit);
           ps.setInt(5,stok);
           
           return ps.executeUpdate()>0;
       } catch (SQLException e) {
               System.out.println("Error tambah Buku: " + e.getMessage());
               return false;
               }
   }
   
   public static boolean updateBuku(String id_buku, String judul, String pengarang, int tahun_terbit, int stok){
       String sql = "UPDATE Buku SET judul = ?, pengarang = ?, tahun_terbit = ?, stok = ? WHERE id_buku = ?";
       
       try(Connection conn = DBConnection.connectToDB();
               PreparedStatement ps = conn.prepareStatement(sql)){
           ps.setString(1, judul);
           ps.setString(2, pengarang);
           ps.setInt(3, tahun_terbit);
           ps.setInt(4, stok);
           ps.setString(5, id_buku);
           
           return ps.executeUpdate()>0;
       } catch (SQLException e){
           System.out.println("Error ubah buku: " + e.getMessage());
           return false;
       }
       
}
   public static boolean deleteBuku(String id_buku){
       String sql = "DELETE FROM Buku WHERE id_buku = ?";
       
       try(Connection conn = DBConnection.connectToDB();
               PreparedStatement ps = conn.prepareStatement(sql)){
           ps.setString(1,id_buku);
           return ps.executeUpdate()>0;
       }catch (SQLException e){
           System.out.println("Error hapus buku: " + e.getMessage());
           return false;
       }
   }
}
