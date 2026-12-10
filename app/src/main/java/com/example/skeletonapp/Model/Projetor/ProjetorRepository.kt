package com.example.skeletonapp.Model.Projetor

import android.util.Log.e
import com.example.skeletonapp.Model.api.ProjetoresDTO
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton




    enum class StatusProjetor(val texto: String) {
        LIGADO("LIGADO"),
        DESLIGADO("DESLIGADO"),
        AQUECENDO("AQUECENDO"),
        RESFRIANDO("RESFRIANDO"),
        OFFLINE("OFFLINE"),
        DESCONHECIDO("DESCONHECIDO")
    }

    @Singleton
    class ProjetorRepository @Inject constructor() {
        private val pjLink = PjLinkClient()

        private val travas = ConcurrentHashMap<String, Mutex>()
        private suspend fun <T> comTrava(ip: String, bloco: suspend () -> T): T =
            travas.getOrPut(ip) { Mutex() }.withLock { bloco() }

        suspend fun ligar(p: ProjetoresDTO) = executar(p, "%1POWR 1")
        suspend fun desligar(p: ProjetoresDTO) = executar(p, "%1POWR 0")
        suspend fun blackout(p: ProjetoresDTO, ativo: Boolean) =
            executar(p, if (ativo) "%1AVMT 31" else "%1AVMT 30")


        suspend fun entrada(p: ProjetoresDTO, codigo: String) = executar(p, "%1INPT $codigo")

        suspend fun status(p: ProjetoresDTO): StatusProjetor = try {
            val r = comTrava(p.ip) { pjLink.enviar(p.ip, p.senha, "%1POWR ?") }

            when (r.substringAfter("=").trim()) {

                "0" -> StatusProjetor.DESLIGADO
                "1" -> StatusProjetor.LIGADO
                "2" -> StatusProjetor.RESFRIANDO
                "3" -> StatusProjetor.AQUECENDO
                else -> StatusProjetor.DESCONHECIDO
            }



        } catch (e: Exception) {
            StatusProjetor.DESCONHECIDO
        }

        private suspend fun executar(p: ProjetoresDTO, comando: String) {
            val r = comTrava(p.ip) { pjLink.enviar(p.ip, p.senha, comando) }
            val codigo = r.substringAfter("=").trim()
            when (codigo) {
                "OK" -> Unit
                "ERR1" -> throw PjLinkException("Comando não suportado por este projetor")
                "ERR2" -> throw PjLinkException("Valor inválido")
                "ERR3" -> throw PjLinkException("Projetor ocupado (aquecendo ou resfriando), tente em instantes")
                "ERR4" -> throw PjLinkException("Falha no projetor")
                else -> throw PjLinkException("Resposta inesperada: $r")
            }
        }
    }






