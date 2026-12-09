package com.example.skeletonapp.Model

import com.example.skeletonapp.Model.api.BotaoDto
import com.example.skeletonapp.Model.osc.OscDestiny

data class MensagemTela(
    val texto: String,
    val ehErro: Boolean,
    val id: Long = System.nanoTime()
)
data class UiStateGeral(
    val ip: String="",
    val port: String="",
    val error: String?=null,
    val botoes: List<BotaoDto> = emptyList(),
    val sending: Boolean=false,
    val mensagem: MensagemTela? = null

)
{
    val destino : OscDestiny?
        get(){val portaInt = port.toIntOrNull()?.takeIf { it in 1..65535 }?: return null
            return if(ip.isNotBlank()) OscDestiny(ip,portaInt) else null
    }
    val connectionVerify: Boolean get()=destino!=null
}