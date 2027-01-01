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
import javax.swing.JOptionPane;

/**
 *
 * @author Emily
 */
public class PeminjamanDAO {
    public static String generateIdPeminjaman(){
        String sql = "SELECT MAX(CAST(id_peminjaman AS UNSIGNED)) AS max_id FROM Peminjaman";
        
        try(Connection conn = DBConnection.connectToDB();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()){
            if(rs.next()){
                int nextNum = rs.getInt("max_id") + 1;
                return String.valueOf(nextNum);
            }
        } catch (SQLException e){
            System.out.println("Error generate ID Peminjaman: " + e.getMessage());
        }
        return null;
    }
    
        
    
    public static boolean isMahasiswaAktif(String idMahasiswa){
        String sql = "SELECT status_mahasiswa FROM Mahasiswa WHERE NIM = ?";
        
        try (Connection conn = DBConnection.connectToDB();
                PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, idMahasiswa);
            
            try (ResultSet rs = ps.executeQuery()){
                if (rs.next()){
                    String status = rs.getString("status_mahasiswa");
                    return status != null && status.equalsIgnoreCase("Aktif");
                }
            }
        } catch (SQLException e){
            System.out.println("Error cek status mahasiswa: " + e.getMessage());
        }
        return false;
    }
    
    public static boolean insertPeminjaman(String idPeminjaman, String nim , String idPetugas,
            String tanggalPinjam, String tanggalJatuhTempo,
            List<Object[]> items){
        
        String sqlHeader = "INSERT INTO Peminjaman (id_peminjaman, NIM, id_petugas, tanggal_pinjam, tanggal_jatuh_tempo, status_peminjaman) "
                + "VALUES (?,?,?,?,?,?)";
        
        String sqlDetail = "INSERT INTO Detail_Peminjaman "
                + "(id_detail, id_peminjaman, id_buku, jumlah_buku, status_buku) "
                + " VALUES (?,?,?,?,?)";
        
        String sqlUpdateStok = "UPDATE Buku SET stok = stok - ? "
                + "WHERE id_buku = ? AND stok >= ?";
        
        Connection conn = null;
        try{
            conn = DBConnection.connectToDB();
            conn.setAutoCommit(false);
            
            try (
                PreparedStatement ps = conn.prepareStatement (sqlHeader)){
            ps.setString(1, idPeminjaman);
            ps.setString(2, nim);
            ps.setString(3, idPetugas);
            ps.setString(4, tanggalPinjam);
            ps.setString(5, tanggalJatuhTempo);
            ps.setString(6, "Dipinjam");
            
            ps.executeUpdate();
            
            } 
            
            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                    PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)){
                    
                int nomor = 1;
                for (Object[] item : items){
                String idBuku = String.valueOf(item[0]);
                int jumlah = Integer.parseInt(String.valueOf(item[1]));
                
                psStok.setInt(1,jumlah);
                psStok.setString(2,idBuku);
                psStok.setInt(3, jumlah);
                if (psStok.executeUpdate() == 0){
                    conn.rollback();
                    return false;
                }
                
                String idDetail = idPeminjaman + "-" + nomor++;
                    psDetail.setString(1, idDetail);
                    psDetail.setString(2, idPeminjaman);
                    psDetail.setString(3, idBuku);
                    psDetail.setInt(4, jumlah);
                    psDetail.setString(5, "Dipinjam");
                    psDetail.executeUpdate();
                }
            }
                conn.commit();
                return true;
        } catch (SQLException e){
            if (conn != null){
                try{
                    conn.rollback();
                } catch (SQLException ex){
                    System.out.println("Error rollback: " + ex.getMessage());
                }
            }
            System.out.println("Error tambah Peminjaman: " + e.getMessage());
            return false;
        } finally {
                if (conn != null){
                    try {
                        conn.setAutoCommit(true);
                        conn.close();
                    } catch (SQLException ex){
                        System.out.println("Error tutup koneksi: " + ex.getMessage());
                    }
                }
            }
        
        
        }
    public static List<Object[]> readPengembalian(){
        List<Object[]> rows = new ArrayList<>();
        
        String sql = "SELECT p.id_peminjaman, m.NIM,  m.nama_mahasiswa, b.id_buku, b.judul, p.tanggal_pinjam, p.tanggal_jatuh_tempo, dp.jumlah_buku, dp.status_denda, dp.biaya_denda, dp.status_buku, dp.id_detail\n" +
                    "FROM peminjaman p\n" +
                    "JOIN mahasiswa m ON p.NIM = m.NIM\n" +
                    "JOIN detail_peminjaman dp ON dp.id_peminjaman = p.id_peminjaman\n" +
                    "JOIN buku b ON b.id_buku = dp.id_buku\n" +
                    "WHERE dp.status_buku = 'Dipinjam' OR dp.status_denda = 'Belum Lunas'";
        
        try(Connection conn = DBConnection.connectToDB();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                rows.add(new Object[]{
                    rs.getString("id_peminjaman"),
                    rs.getString("NIM"),
                    rs.getString("nama_mahasiswa"),
                    rs.getString("id_buku"),
                    rs.getString("judul"),
                    rs.getString("tanggal_pinjam"),
                    rs.getString("tanggal_jatuh_tempo"),
                    rs.getInt("jumlah_buku"),
                    rs.getString("status_denda"),
                    rs.getString("biaya_denda"),
                    rs.getString("status_buku"),
                    rs.getString("id_detail")
                });
            }
        } catch (SQLException e){
            System.out.println("Error membaca data pengembalian: " + e.getMessage());
        }
        return rows;
    }
    public static List<Object[]> readPeminjaman(){
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT p.id_peminjaman, p.NIM, m.nama_mahasiswa AS namaMahasiswa, p.id_petugas, petugas.nama_petugas AS namaPetugas, p.tanggal_pinjam, p.tanggal_jatuh_tempo, p.status_peminjaman FROM Peminjaman p JOIN Mahasiswa m ON m.NIM = p.NIM JOIN Petugas petugas ON petugas.id_petugas = p.id_petugas ORDER BY CAST(id_peminjaman AS UNSIGNED);";
        
        try (Connection conn = DBConnection.connectToDB();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()){
        while (rs.next()){
            rows.add(new Object[]{
                
            rs.getString("id_peminjaman"),
            rs.getString("NIM"),
            rs.getString("namaMahasiswa"),
            rs.getString("id_petugas"),
            rs.getString("namaPetugas"),
            rs.getString("tanggal_pinjam"),
            rs.getString("tanggal_jatuh_tempo"),
            rs.getString("status_peminjaman")
        });
            
        
    }
        
    } catch (SQLException e){
        System.out.println("Error membaca data peminjaman: " + e.getMessage());
    }
        return rows;
    }
    
    public static List<Object[]> readDetailPeminjaman(){
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT de.id_detail, de.id_buku, b.judul, de.jumlah_buku, de.tanggal_kembali, de.kondisi_buku_kembali, de.status_buku, de.biaya_denda, de.status_denda FROM Detail_Peminjaman de JOIN buku b ON de.id_buku = b.id_buku ORDER BY CAST(id_detail AS UNSIGNED);";
        
        try (Connection conn = DBConnection.connectToDB();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()){
        while (rs.next()){
            rows.add(new Object[]{
                
            rs.getString("id_detail"),
            rs.getString("id_buku"),
            rs.getString("judul"),
            rs.getString("jumlah_buku"),
            rs.getString("tanggal_kembali"),
            rs.getString("kondisi_buku_kembali"),
            rs.getString("status_buku"),
            rs.getString("biaya_denda"),
            rs.getString("status_denda")
        });
            
        
    }
        
    } catch (SQLException e){
        System.out.println("Error membaca data detail peminjaman: " + e.getMessage());
    }
        return rows;
    }
    
    
    public static boolean updatePeminjaman(){
        return false;
    }
    
    public static boolean updatePengembalian(String idDetail, String idPeminjaman, String idBuku, String tanggalKembali, String kondisiBuku, String statusBuku,
            int jumlahBukuKembali, int biayaDenda, String statusDenda, int bukuDiPinjam){
        
        String sqlUpdateDetail = "UPDATE Detail_Peminjaman " +
                "SET tanggal_kembali = ?, kondisi_buku_kembali = ?, status_buku = ?, " +
                "biaya_denda = ?, status_denda = ? "+
                "WHERE id_detail = ? AND status_buku = 'Dipinjam'";
        
        String sqlTambahStok = "UPDATE Buku SET stok = stok + ? WHERE id_buku = ?";
        
        String sqlUpdateStatusPinjam = "UPDATE Peminjaman SET status_peminjaman = ? "
                + "WHERE id_peminjaman = ?";
        
        String sqlCekSisa = "SELECT COUNT(*) FROM Detail_Peminjaman "
                + "WHERE id_peminjaman = ? AND status_buku = 'Dipinjam'";
        
     
                
        
        
        Connection conn = null;
        
        try{
            conn = DBConnection.connectToDB();
            conn.setAutoCommit(false);
            

            
            try(PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateDetail)){
                psUpdate.setString(1, tanggalKembali);
                psUpdate.setString(2, kondisiBuku);
                
                
                psUpdate.setString(3, "Dikembalikan"); 
                
                
                psUpdate.setInt(4, biayaDenda);
                psUpdate.setString(5, statusDenda);
                psUpdate.setString(6,idDetail);
                if(psUpdate.executeUpdate()==0){
                    conn.rollback();
                    return false;
            }
                
                
        }
                
            if (jumlahBukuKembali > 0 ){
                try (PreparedStatement psStok = conn.prepareStatement(sqlTambahStok)){
                    psStok.setInt(1,jumlahBukuKembali);
                    psStok.setString(2, idBuku);
                    if (psStok.executeUpdate() == 0){
                        conn.rollback();
                        return false;
                    
                    } 
                    
                }
            }
            String statusPeminjamanBaru = "Selesai";
        try (PreparedStatement psCek = conn.prepareStatement(sqlCekSisa)) {
            psCek.setString(1, idPeminjaman);
            try (ResultSet rs = psCek.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    statusPeminjamanBaru = "Dipinjam";
                }
            }
        }
            
            
            try (PreparedStatement psStatus = conn.prepareStatement(sqlUpdateStatusPinjam)){
                psStatus.setString(1, statusPeminjamanBaru);
                psStatus.setString(2, idPeminjaman);
                psStatus.executeUpdate();
            }
                        
            
            
            conn.commit();
            return true;
            
        } catch (SQLException e){
                if (conn != null){
                    try{
                        conn.rollback();
                    } catch (SQLException ex){
                        System.out.println("Error rollback: " + ex.getMessage());
                    }
                }
                System.out.println("Error update pengembalian: " + e.getMessage());
                return false;
            } finally{
                if (conn != null){
                    try{
                        conn.setAutoCommit(true);
                        conn.close();
                    } catch (SQLException ex){
                        System.out.println("Error tutup koneksi: " + ex.getMessage());
                    }
                }
            }
        
        
    }
    }
    
    


    //"UPDATE Peminjaman SET NIM = ?, id_petugas = ?, tanggal_pinjam = ?, tanggal_jatuh_tempo = ? WHERE id_peminjaman = ?"
 

