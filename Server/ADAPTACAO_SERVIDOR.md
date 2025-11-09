# Adaptando o Servidor Java para um Frontend Kotlin

Este documento descreve as etapas necessárias para adaptar o servidor Java existente para se comunicar com um frontend Kotlin, utilizando um protocolo de comunicação personalizado sobre sockets TCP, sem o uso de frameworks ou do protocolo HTTP.

## 1. Análise da Arquitetura Atual

Seu servidor já implementa uma arquitetura de sockets TCP multi-threaded:

-   **`Servidor.java`**: É o ponto de entrada que inicia o servidor e aguarda conexões em uma porta específica (padrão: 3000).
-   **`AceitadoraDeConexao.java`**: Usa um `ServerSocket` para aceitar conexões de clientes. Para cada nova conexão, uma thread `SupervisoraDeConexao` é criada para gerenciá-la.
-   **`SupervisoraDeConexao.java`**: Lida com a comunicação de um cliente individual.

O principal ponto de atenção é o método de comunicação: o servidor utiliza `ObjectOutputStream` e `ObjectInputStream` para enviar e receber objetos Java serializados.

**O Problema:** A serialização de objetos Java é específica do ecossistema Java. Um cliente Kotlin (especialmente se for Kotlin/Native ou compilado para JavaScript) não consegue deserializar esses objetos diretamente.

## 2. Solução Proposta: Protocolo Baseado em JSON

A solução é substituir a serialização de objetos Java por um formato de dados independente de linguagem. **JSON (JavaScript Object Notation)** é a escolha ideal por ser leve, legível e universalmente compatível.

O novo fluxo de comunicação será:

1.  **Cliente (Kotlin)**: Cria um objeto de dados (data class) e o converte para uma string JSON.
2.  **Cliente (Kotlin)**: Envia a string JSON para o servidor através do socket TCP, terminando com uma nova linha (`\n`).
3.  **Servidor (Java)**: Lê a string JSON (uma linha) do socket.
4.  **Servidor (Java)**: Converte a string JSON para um objeto Java (DTO).
5.  **Servidor (Java)**: Processa a requisição.
6.  **Servidor (Java)**: Cria um objeto de resposta, o converte para uma string JSON.
7.  **Servidor (Java)**: Envia a string JSON de volta para o cliente, também terminada com uma nova linha.
8.  **Cliente (Kotlin)**: Lê a string JSON de resposta e a converte para um objeto de dados Kotlin.

## 3. Passos de Adaptação no Servidor (Java)

### 3.1. Adicionar uma Biblioteca JSON

Embora a regra seja não usar frameworks, uma biblioteca para manipulação de JSON é essencial. A **Gson** do Google é uma excelente opção por ser leve e simples.

Adicione a seguinte dependência ao seu arquivo `build.gradle`:

```groovy
// build.gradle

dependencies {
    // ... outras dependências
    implementation 'com.google.code.gson:gson:2.10.1' // Ou a versão mais recente
}
```

### 3.2. Modificar `SupervisoraDeConexao.java`

Substitua os `ObjectOutputStream` e `ObjectInputStream` por `PrintWriter` e `BufferedReader` para trabalhar com texto.

```java
// SupervisoraDeConexao.java
import java.io.*;
import java.net.*;
import java.util.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class SupervisoraDeConexao extends Thread {
    private double valor = 0;
    private Parceiro usuario;
    private Socket conexao;
    private ArrayList<Parceiro> usuarios;
    private Gson gson = new Gson(); // Crie uma instância do Gson

    public SupervisoraDeConexao(Socket conexao, ArrayList<Parceiro> usuarios) throws Exception {
        // ... construtor existente
        if (conexao == null) throw new Exception("Conexao ausente");
        if (usuarios == null) throw new Exception("Usuarios ausentes");
        this.conexao = conexao;
        this.usuarios = usuarios;
    }

    public void run() {
        try (
            PrintWriter transmissor = new PrintWriter(this.conexao.getOutputStream(), true);
            BufferedReader receptor = new BufferedReader(new InputStreamReader(this.conexao.getInputStream()))
        ) {
            // Lógica de comunicação com JSON
            String linha;
            while ((linha = receptor.readLine()) != null) {
                // 1. Ler e parsear a requisição JSON
                Comunicado comunicado = gson.fromJson(linha, Comunicado.class);

                // 2. Processar o comunicado
                if (comunicado instanceof PedidoDeOperacao) {
                    PedidoDeOperacao pedido = (PedidoDeOperacao) comunicado;
                    switch (pedido.getOperacao()) {
                        case '+': this.valor += pedido.getValor(); break;
                        case '-': this.valor -= pedido.getValor(); break;
                        case '*': this.valor *= pedido.getValor(); break;
                        case '/': this.valor /= pedido.getValor(); break;
                    }
                    // Confirma o recebimento (opcional)
                    transmissor.println(gson.toJson(new Comunicado("Operação recebida")));

                } else if (comunicado instanceof PedidoDeResultado) {
                    // 3. Enviar a resposta em JSON
                    Resultado resultado = new Resultado(this.valor);
                    transmissor.println(gson.toJson(resultado));

                } else if (comunicado instanceof PedidoParaSair) {
                    // Lógica para sair
                    break; // Encerra o loop
                }
            }
        } catch (Exception e) {
            System.err.println("Erro na comunicação com o cliente: " + e.getMessage());
        } finally {
            // Lógica de limpeza (fechar socket, remover usuário da lista, etc.)
            try {
                this.conexao.close();
            } catch (IOException e) {
                // Ignorar
            }
        }
    }
}
```

**Nota:** A abordagem acima é uma simplificação. Para o `gson.fromJson` funcionar corretamente com herança (`Comunicado`), você precisará registrar um `TypeAdapter` ou usar uma estrutura JSON que inclua o tipo do objeto.

Uma abordagem mais simples é ter um objeto "wrapper" com um campo `type`:

**Exemplo de JSON:**
```json
{
  "type": "PedidoDeOperacao",
  "payload": {
    "operacao": "+",
    "valor": 10.0
  }
}
```

Nesse caso, você leria o campo `type` primeiro e depois usaria o Gson para parsear o `payload` para a classe correta.

## 4. Implementação no Cliente (Kotlin)

No seu projeto Kotlin, você precisará de uma biblioteca de serialização JSON e do código de socket.

### 4.1. Adicionar Dependências (Exemplo para Gradle/Kotlin)

```kotlin
// build.gradle.kts

dependencies {
    // Biblioteca de serialização da JetBrains
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
}
```

### 4.2. Criar Data Classes

Crie data classes em Kotlin que espelhem a estrutura dos seus DTOs Java e do protocolo JSON.

```kotlin
// Comunicado.kt
import kotlinx.serialization.*

@Serializable
sealed class Comunicado

@Serializable
@SerialName("PedidoDeOperacao")
data class PedidoDeOperacao(val operacao: Char, val valor: Double) : Comunicado()

@Serializable
@SerialName("PedidoDeResultado")
object PedidoDeResultado : Comunicado()

@Serializable
@SerialName("Resultado")
data class Resultado(val valor: Double) : Comunicado()

@Serializable
@SerialName("PedidoParaSair")
object PedidoParaSair : Comunicado()
```

### 4.3. Código do Cliente Socket em Kotlin

Este código se conecta ao servidor, envia um pedido de operação e recebe o resultado.

```kotlin
// Main.kt
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket

fun main() {
    val host = "127.0.0.1" // Ou o IP do seu servidor
    val porta = 3000

    try {
        val socket = Socket(host, porta)
        val transmissor = PrintWriter(socket.getOutputStream(), true)
        val receptor = BufferedReader(InputStreamReader(socket.getInputStream()))
        val json = Json

        println("Conectado ao servidor em $host:$porta")

        // 1. Enviar um pedido de operação
        val pedido = PedidoDeOperacao('+', 100.0)
        val pedidoJson = json.encodeToString(pedido as Comunicado)
        
        println("Enviando: $pedidoJson")
        transmissor.println(pedidoJson)

        // 2. Enviar um pedido de resultado
        val pedidoResultado = PedidoDeResultado
        val pedidoResultadoJson = json.encodeToString(pedidoResultado as Comunicado)

        println("Enviando: $pedidoResultadoJson")
        transmissor.println(pedidoResultadoJson)

        // 3. Ler a resposta do servidor
        val respostaJson = receptor.readLine()
        println("Recebido: $respostaJson")

        val resultado = json.decodeFromString<Resultado>(respostaJson)
        println("O resultado da operação é: ${resultado.valor}")

        // Fechar a conexão
        socket.close()

    } catch (e: Exception) {
        println("Erro: ${e.message}")
    }
}
```

## 5. Conclusão

Ao substituir a serialização de objetos Java por um protocolo baseado em JSON, você desacopla seu servidor do cliente. Isso permite que qualquer tecnologia que saiba lidar com sockets TCP e JSON — como seu frontend Kotlin — possa se comunicar com ele de forma eficaz e robusta.

Esta abordagem mantém a regra de não usar frameworks complexos, exigindo apenas bibliotecas focadas em uma única tarefa (manipulação de JSON), e cumpre o requisito de criar um protocolo de comunicação personalizado sem usar HTTP.

