package com.educoins.integrationteste

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.educoins.integrationteste.socket.PedidoDeOperacao
import com.educoins.integrationteste.socket.ServerManager
import com.educoins.integrationteste.ui.theme.IntegrationTesteTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val serverManager = ServerManager()
    private var isConnected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IntegrationTesteTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var resultado by remember { mutableStateOf("Aguardando conexão...") }
                    var isLoading by remember { mutableStateOf(false) }

                    SocketTestScreen(
                        resultado = resultado,
                        isLoading = isLoading,
                        onConnect = {
                            lifecycleScope.launch {
                                isLoading = true
                                resultado = "Conectando..."
                                try {
                                    withContext(Dispatchers.IO) {
                                        serverManager.openConnection()
                                    }
                                    isConnected = true
                                    resultado = "Conectado! Envie operações."
                                } catch (e: Exception) {
                                    resultado = "Erro: ${e.message}"
                                    e.printStackTrace()
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        onSend = { operacao, valor ->
                            if (!isConnected) {
                                resultado = "❌ Conecte-se primeiro!"
                                return@SocketTestScreen
                            }

                            lifecycleScope.launch {
                                isLoading = true
                                resultado = "Enviando $operacao $valor..."
                                try {
                                    withContext(Dispatchers.IO) {
                                        // Envia operação
                                        val pedido = PedidoDeOperacao(operacao, valor)
                                        serverManager.sendMessage(pedido)
                                    }
                                    resultado = "✅ Operação enviada!"
                                } catch (e: Exception) {
                                    resultado = "Erro ao enviar: ${e.message}"
                                    e.printStackTrace()
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        onGetResult = {
                            if (!isConnected) {
                                resultado = "❌ Conecte-se primeiro!"
                                return@SocketTestScreen
                            }

                            lifecycleScope.launch {
                                isLoading = true
                                resultado = "Solicitando resultado..."
                                try {
                                    val res = withContext(Dispatchers.IO) {
                                        serverManager.readMessage()
                                    }
                                    resultado = if (res != null) {
                                        "🎯 Resultado: ${res.valor}"
                                    } else {
                                        "❌ Nenhum resultado recebido"
                                    }
                                } catch (e: Exception) {
                                    resultado = "Erro ao obter resultado: ${e.message}"
                                    e.printStackTrace()
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        onDisconnect = {
                            lifecycleScope.launch {
                                isLoading = true
                                resultado = "Desconectando..."
                                try {
                                    withContext(Dispatchers.IO) {
                                        serverManager.closeConnection()
                                    }
                                    isConnected = false
                                    resultado = "Desconectado."
                                } catch (e: Exception) {
                                    resultado = "Erro ao desconectar: ${e.message}"
                                    e.printStackTrace()
                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isConnected) {
            serverManager.closeConnection()
        }
    }
}