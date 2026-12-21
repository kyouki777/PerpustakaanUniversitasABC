package com.mycompany.perpustakaanuniversitasabc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Emily
 */
public class MahasiswaDAO {

    public static List<Object[]> readMahasiswa() {
        List<Object[]> rows = new ArrayList<>();
        
        String sql = "SELECT NIM, nama_mahasiswa, program_studi, nomor_telepon, email, status_mahasiswa FROM Mahasiswa";

        try (Connection conn = DBConnection.connectToDB();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getString("NIM"),
                    rs.getString("nama_mahasiswa"),
                    rs.getString("program_studi"),
                    rs.getString("nomor_telepon"),
                    rs.getString("email"),
                    rs.getString("status_mahasiswa")
            });
              
                
            }

        } catch (SQLException e) {
            System.out.println("Error membaca data mahasiswa: " + e.getMessage());
        }
        return rows;
    }
    
    public static boolean insertMahasiswa(String NIM, String nama_mahasiswa, String program_studi, String nomor_telepon, String email, String status_mahasiswa){
        String sql = "INSERT INTO Mahasiswa (NIM, nama_mahasiswa, program_studi, nomor_telepon, email, status_mahasiswa)"
                + " VALUES (?,?,?,?,?,?)";
        
        try (Connection conn = DBConnection.connectToDB();
                PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, NIM);
            ps.setString(2, nama_mahasiswa);
            ps.setString(3, program_studi);
            ps.setString(4, nomor_telepon);
//            ps.setString(5, email);
            if (email == null || email.isEmpty()){
                ps.setNull(5, Types.VARCHAR);
            } else{
                ps.setString(5, email);
            }
            ps.setString(6, status_mahasiswa);
            
            
            return ps.executeUpdate() > 0;
          
        } catch (SQLException e){
            System.out.println("Error tambah Mahasiswa: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean updateMahasiswa(String NIM, String nama_mahasiswa, String program_studi, String nomor_telepon, String email, String status_mahasiswa){
        String sql = "UPDATE Mahasiswa SET nama_mahasiswa = ?, program_studi = ?, "
                + "nomor_telepon = ?, email = ?, status_mahasiswa = ? WHERE NIM = ?";
        
        try (Connection conn = DBConnection.connectToDB();
                PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, nama_mahasiswa);
            ps.setString(2, program_studi);
            ps.setString(3, nomor_telepon);
            
            if (email == null || email.isEmpty()){
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, email);
            }
            ps.setString(5, status_mahasiswa);
            ps.setString(6, NIM);
            
            return ps.executeUpdate()>0;
        } catch (SQLException e){
            System.out.println("Error ubah mahasiswa: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean deleteMahasiswa(String NIM){
        String sql = "DELETE FROM Mahasiswa WHERE NIM = ?";
        
        try(Connection conn = DBConnection.connectToDB();
                PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, NIM);
            return ps.executeUpdate()>0;
        } catch (SQLException e){
            System.out.println("Error hapus mahasiswa: " + e.getMessage());
            return false;
        }
    }
}