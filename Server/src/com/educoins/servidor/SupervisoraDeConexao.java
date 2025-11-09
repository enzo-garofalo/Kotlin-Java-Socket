package com.educoins.servidor;

import java.io.*;
import java.net.*;
import java.util.*;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

public class SupervisoraDeConexao extends Thread {
    private double valor = 0;
    private Socket conexao;
    private ArrayList<Parceiro> usuarios;
    private Gson gson;

    public SupervisoraDeConexao(Socket conexao, ArrayList<Parceiro> usuarios) throws Exception {
        if (conexao == null) throw new Exception("Conexao ausente");
        if (usuarios == null) throw new Exception("Usuarios ausentes");
        
        this.conexao = conexao;
        this.usuarios = usuarios;
        
        this.gson = new GsonBuilder()
            .registerTypeAdapter(Comunicado.class, new ComunicadoAdapter())
            .create();
    }

    public void run() {
        try (
            PrintWriter transmissor = new PrintWriter(this.conexao.getOutputStream(), true);
            BufferedReader receptor = new BufferedReader(new InputStreamReader(this.conexao.getInputStream()))
        ) {
            String linha;
            while ((linha = receptor.readLine()) != null) {
                System.out.println("Recebido: " + linha);
                
                // Desserializar JSON
                Comunicado comunicado = gson.fromJson(linha, Comunicado.class);

                if (comunicado instanceof PedidoDeOperacao) {
                    PedidoDeOperacao pedido = (PedidoDeOperacao) comunicado;
                    switch (pedido.getOperacao()) {
                        case '+': this.valor += pedido.getValor(); break;
                        case '-': this.valor -= pedido.getValor(); break;
                        case '*': this.valor *= pedido.getValor(); break;
                        case '/': this.valor /= pedido.getValor(); break;
                    }
                    System.out.println("Valor atual: " + this.valor);
                    
                } else if (comunicado instanceof PedidoDeResultado) {
                    Resultado resultado = new Resultado(this.valor);
                    String resposta = gson.toJson(resultado);
                    System.out.println("Enviando: " + resposta);
                    transmissor.println(resposta);
                    
                } else if (comunicado instanceof PedidoParaSair) {
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Erro na comunicação: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                this.conexao.close();
            } catch (IOException e) {
                // Ignorar
            }
        }
    }
}