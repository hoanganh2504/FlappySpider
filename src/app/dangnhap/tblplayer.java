/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app.dangnhap;

import java.io.Serializable;

/**
 *
 * @author lehoa
 */
public class tblplayer implements Serializable {
    int id;
    String password;

    public tblplayer(int id, String p) {
        this.id = id;
        this.password = password;
   
    }


  

    public tblplayer() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
    
}
