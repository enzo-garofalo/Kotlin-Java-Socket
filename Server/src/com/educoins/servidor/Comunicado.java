package com.educoins.servidor;
import java.io.*;


import java.io.Serializable;

public class Comunicado implements Serializable {
    protected String type; // Adicionar este campo
    
    public String getType() {
        return type;
    }
    
    protected void setType(String type) {
        this.type = type;
    }
}