package com.educoins.integrationteste.socket

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket

class ServerManager() {
    private val host: String = "10.0.2.2"
    private val porta: Int = 3000

    private val gson: Gson = GsonBuilder()
        .create()

    private var socket: Socket? = null
    private var transmissor: PrintWriter? = null
    private var receptor: BufferedReader? = null

    fun openConnection() {
        try {
            socket = Socket(host, porta)
            transmissor = PrintWriter(socket!!.getOutputStream(), true) // Recebe saidas
            receptor = BufferedReader(InputStreamReader(socket!!.getInputStream())) // Recebe entredas
            println("Conexão aberta com $host:$porta")
        } catch (e: IOException) {
            e.printStackTrace()
            println("Erro ao abrir conexão: ${e.message}")
            throw e
        }
    }

    fun sendMessage(pedidoDeOperacao: PedidoDeOperacao) {
        try {
            val pedidoJson = gson.toJson(pedidoDeOperacao)
            println("Enviando: $pedidoJson")
            transmissor?.println(pedidoJson)
        } catch (e: Exception) {
            println("Erro ao enviar mensagem: ${e.message}")
            e.printStackTrace()
            throw e
        }
    }

    fun readMessage(): Resultado? {
        return try {
            // Envia pedido de resultado
            val pedido = PedidoDeResultado()
            val pedidoJson = gson.toJson(pedido)
            println(" - Enviando pedido de resultado: $pedidoJson")
            transmissor?.println(pedidoJson)

            // Lê resposta
            val respostaJson = receptor?.readLine()
            println(" - Recebido: $respostaJson")

            if (respostaJson != null) {
                val resultado = gson.fromJson(respostaJson, Resultado::class.java)
                println(" - Resultado: ${resultado.valor}")
                resultado
            } else {
                println(" :( Resposta vazia")
                null
            }
        } catch (e: Exception) {
            println(" :( Erro ao ler mensagem: ${e.message}")
            e.printStackTrace()
            null
        }
    }

    fun closeConnection() {
        try {
            // Envia pedido para sair
            val pedidoSair = PedidoParaSair()
            val pedidoJson = gson.toJson(pedidoSair)
            transmissor?.println(pedidoJson)

            receptor?.close()
            transmissor?.close()
            socket?.close()
            println("Conexão encerrada.")
        } catch (e: IOException) {
            e.printStackTrace()
            println(" :( Erro ao fechar conexão: ${e.message}")
        }
    }
}