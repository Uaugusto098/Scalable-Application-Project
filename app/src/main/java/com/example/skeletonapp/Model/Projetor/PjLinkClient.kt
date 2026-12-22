package com.example.skeletonapp.Model.Projetor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.security.MessageDigest

class PjLinkException(mensagem: String) : IOException(mensagem)


class PjLinkClient(
    private val timeoutMs:Int = 3000,
    private val porta : Int = 4352,
    private val timeoutConexaoMs: Int = 3000,
    private val timeoutRespostaMs: Int = 9000
) {


    suspend fun enviar(ip: String, senha: String?, comando: String): String =
        withContext(Dispatchers.IO) {
            Socket().use { socket ->
                try {
                    socket.connect(InetSocketAddress(ip, porta), timeoutConexaoMs)
                } catch (e: SocketTimeoutException) {
                    throw PjLinkException("não encontrado na rede (confira o IP)")
                }
                socket.soTimeout = timeoutRespostaMs
                socket.tcpNoDelay = true

                val entrada = socket.getInputStream().bufferedReader(Charsets.US_ASCII)
                val saida = socket.getOutputStream()


                val saudacao = try {
                    entrada.readLine()
                } catch (e: SocketTimeoutException) {
                    throw PjLinkException(
                        "conectou mas não se apresentou: o PJLink está ativado? o IP é mesmo do projetor?"
                    )
                } ?: throw PjLinkException("fechou a conexão sem responder")

                val prefixo = when {
                    saudacao.startsWith("PJLINK 0") -> ""
                    saudacao.startsWith("PJLINK 1") -> {
                        val aleatorio = saudacao.removePrefix("PJLINK 1").trim()
                        val s = senha ?: throw PjLinkException("exige senha PJLink (digite na engrenagem)")
                        md5(aleatorio + s)
                    }
                    saudacao.contains("ERRA") -> throw PjLinkException("senha PJLink incorreta")
                    else -> throw PjLinkException("não é PJLink, respondeu: $saudacao")
                }


                saida.write("$prefixo$comando\r".toByteArray(Charsets.US_ASCII))
                saida.flush()


                val resposta = try {
                    entrada.readLine()
                } catch (e: SocketTimeoutException) {
                    throw PjLinkException("se apresentou mas não respondeu ao comando $comando")
                } ?: throw PjLinkException("fechou a conexão sem responder ao comando")

                if (resposta.contains("ERRA")) throw PjLinkException("senha PJLink incorreta")
                resposta
            }
        }

    private fun md5(texto: String): String =
        MessageDigest.getInstance("MD5")
            .digest(texto.toByteArray(Charsets.US_ASCII))
            .joinToString("") { "%02x".format(it) }
}










