package com.educoins.integrationteste.socket


abstract class Comunicado {
    abstract val type: String
}

data class PedidoDeOperacao(
    val operacao: Char,
    val valor: Double,
    override val type: String = "PedidoDeOperacao"
) : Comunicado()

data class PedidoDeResultado(
    override val type: String = "PedidoDeResultado"
) : Comunicado()

data class Resultado(
    val valor: Double,
    override val type: String = "Resultado"
) : Comunicado()

data class PedidoParaSair(
    override val type: String = "PedidoParaSair"
) : Comunicado()