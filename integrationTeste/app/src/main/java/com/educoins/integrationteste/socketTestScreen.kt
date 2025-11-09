package com.educoins.integrationteste

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocketTestScreen(
    resultado: String,
    isLoading: Boolean,
    onConnect: () -> Unit,
    onSend: (Char, Double) -> Unit,
    onGetResult: () -> Unit,
    onDisconnect: () -> Unit
) {
    var operacao by remember { mutableStateOf('+') }
    var valor by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Teste de Conexão com Servidor", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(24.dp))

        // Botão de Conectar
        Button(
            onClick = onConnect,
            enabled = !isLoading
        ) {
            Text("🔌 Conectar ao Servidor")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))

        // Campo de valor
        OutlinedTextField(
            value = valor,
            onValueChange = { valor = it },
            label = { Text("Valor") },
            enabled = !isLoading
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Botões de operação
        Text("Operação:", style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf('+', '-', '*', '/').forEach { op ->
                FilterChip(
                    selected = operacao == op,
                    onClick = { operacao = op },
                    label = { Text(op.toString()) },
                    enabled = !isLoading
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botão Enviar
        Button(
            onClick = {
                val v = valor.toDoubleOrNull()
                if (v != null) {
                    onSend(operacao, v)
                }
            },
            enabled = !isLoading && valor.isNotEmpty()
        ) {
            Text("📤 Enviar Operação")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Botão Obter Resultado
        Button(
            onClick = onGetResult,
            enabled = !isLoading
        ) {
            Text("📥 Obter Resultado")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))

        // Resultado
        // Resultado
        if (isLoading) {
            Text("⏳ Carregando...", style = MaterialTheme.typography.bodyMedium)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Text(
                text = resultado,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botão Desconectar
        OutlinedButton(
            onClick = onDisconnect,
            enabled = !isLoading
        ) {
            Text("🔌 Desconectar")
        }
    }
}