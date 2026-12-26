/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.perpustakaanuniversitasabc;

/**
 *
 * @author Emily
 */
public class Session {
    private static String idPetugas;
    private static String namaPetugas;
    private static String username;
    
    public static void start(String id, String nama, String user){
        idPetugas = id;
        namaPetugas = nama;
        username = user;
    }
    
    public static void clear(){
        idPetugas = null;
        namaPetugas = null;
        username = null;
        
    }
    
    public static String getIdPetugas(){return idPetugas;}
    public static String getNamaPetugas(){return namaPetugas;}
    public static String getUsername(){return username;}
}
