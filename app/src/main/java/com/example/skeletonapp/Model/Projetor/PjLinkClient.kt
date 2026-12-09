package com.example.skeletonapp.Model.Projetor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.security.MessageDigest

class PjLinkException(mensagem: String) : IOException(mensagem)


class PjLinkClient(
    private val timeoutMs:Int = 3000,
    private val porta : Int = 4352
) {

    suspend fun enviar(ip: String, senha: String?, comando: String = ""): String =
        withContext(Dispatchers.IO) {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(ip, porta), timeoutMs)
                socket.soTimeout = timeoutMs
                val entrada = socket.getInputStream().bufferedReader(Charsets.US_ASCII)
                val saida = socket.getOutputStream()
                val saudacao=entrada.readLine()?:throw PjLinkException("Projetor não respondeu")
                val prefixo =   when {
                    saudacao.startsWith("PJLINK 0") -> ""

                    saudacao.startsWith("PJLINK 1") -> {
                        val aleatorio = saudacao.removePrefix("PJLINK 1").trim()
                        val s = senha ?: throw PjLinkException("o projetor exige senha PjLink")
                        md5(aleatorio + s)
                    }

                    saudacao.contains("Erra") -> throw PjLinkException("Senha PjLink incorreta")
                    else -> throw PjLinkException("Resposta inesperada: $saudacao")
                }
                saida.write("$prefixo$comando\r".toByteArray(Charsets.US_ASCII))
                saida.flush()

                val resposta = entrada.readLine() ?: throw PjLinkException("Sem resposta do projetor")
                if (resposta.contains("ERRA")) throw PjLinkException("Senha PJLink incorreta")
                resposta


            }

            }

    private fun md5(texto:String):String =
        MessageDigest.getInstance("MD5")
            .digest(texto.toByteArray(Charsets.US_ASCII))
    .joinToString(""){"%02x".format(it)}

}













