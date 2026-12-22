package com.example.skeletonapp.plexus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skeletonapp.Model.MensagemTela
import com.example.skeletonapp.Model.Projetor.ProjetorRepository
import com.example.skeletonapp.Model.Projetor.StatusProjetor
import com.example.skeletonapp.Model.api.ProjetoresDTO
import com.example.skeletonapp.Model.repository.ConfigRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.ConnectException
import java.net.SocketTimeoutException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

data class ProjetorUi(
    val dto: ProjetoresDTO,
    val status: StatusProjetor = StatusProjetor.DESCONHECIDO,
    val ocupado: Boolean = false,
) {
    val ligado: Boolean get() = status == StatusProjetor.LIGADO || status == StatusProjetor.AQUECENDO
    val temIp: Boolean get() = dto.ip.isNotBlank()
}

data class ProjetorUiState(
    val projetores: List<ProjetorUi> = emptyList(),
    val mensagem: MensagemTela? = null
)

@HiltViewModel
class ProjetoresViewModel @Inject constructor(
    configRepository: ConfigRepository,
    private val repo: ProjetorRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjetorUiState())
    val uiState: StateFlow<ProjetorUiState> = _uiState.asStateFlow()


    private val entradaPadrao = listOf(
        ProjetoresDTO(nome = "Projetor da Esquerda", ip = "192.168.15.12", senha = null, local = ""),
        ProjetoresDTO(nome = "Projetor do Centro", ip = "", senha = null, local = ""),
        ProjetoresDTO(nome = "Projetor da Direita", ip = "", senha = null, local = "")
    )
    private var doJson: List<ProjetoresDTO> = emptyList()


    private val ajustesManuais = mutableMapOf<String, ProjetoresDTO>()

    init {
        montarLista()
        viewModelScope.launch {
            configRepository.config.collect { cfg ->
                doJson = cfg?.projetores.orEmpty()
                montarLista()
            }
        }
        viewModelScope.launch {
            while (true) {
                atualizarStatus()
                delay(10_000)
            }
        }
    }


    fun ligar(nome: String) = comando(nome, "ligando...") { repo.ligar(it) }
    fun desligar(nome: String) = comando(nome, "desligando...") { repo.desligar(it) }

    fun ligarTodos() = _uiState.value.projetores
        .filter { it.temIp && !it.ligado }
        .forEach { ligar(it.dto.nome) }

    fun definirIp(nome: String, ip: String) {
        android.util.Log.d("PJLINK", "IP digitado: $nome = '$ip'")
        ajustar(nome) { it.copy(ip = ip.trim()) }
    }

    fun definirSenha(nome: String, senha: String) =
        ajustar(nome) { it.copy(senha = senha.ifBlank { null }) }



    private fun montarLista() {
        val base = doJson.ifEmpty { entradaPadrao }
        _uiState.update { estado ->
            estado.copy(projetores = base.map { dto ->
                val efetivo = ajustesManuais[dto.nome] ?: dto
                val anterior = estado.projetores.firstOrNull { it.dto.nome == dto.nome }
                if (anterior != null && anterior.dto == efetivo) anterior else ProjetorUi(efetivo)
            })
        }
    }

    private fun ajustar(nome: String, mudanca: (ProjetoresDTO) -> ProjetoresDTO) {
        val atual = _uiState.value.projetores.firstOrNull { it.dto.nome == nome }?.dto ?: return
        ajustesManuais[nome] = mudanca(atual)
        montarLista()
    }

    private suspend fun atualizarStatus() {

        val alvos = _uiState.value.projetores.filter { it.temIp && !it.ocupado }
        if (alvos.isEmpty()) return

        val resultados = coroutineScope {
            alvos.map { p -> async { Triple(p.dto.nome, p.dto.ip, repo.status(p.dto)) } }.awaitAll()
        }

        _uiState.update { estado ->
            estado.copy(projetores = estado.projetores.map { p ->
                // só aplica se o IP não mudou enquanto consultava
                val r = resultados.firstOrNull { it.first == p.dto.nome && it.second == p.dto.ip }
                if (r != null) p.copy(status = r.third) else p
            })
        }
    }

    private fun comando(nome: String, acao: String, bloco: suspend (ProjetoresDTO) -> Unit) {
        val p = _uiState.value.projetores.firstOrNull { it.dto.nome == nome }
        android.util.Log.d("PJLINK", "botão: $nome | ip='${p?.dto?.ip}' | ocupado=${p?.ocupado}")
        if (p == null) return

        if (!p.temIp) {
            avisar("Configure o IP do $nome na engrenagem", ehErro = true)
            return
        }
        if (p.ocupado) return

        viewModelScope.launch {
            marcarOcupado(nome, true)
            try {
                bloco(p.dto)
                avisar("$nome $acao", ehErro = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                avisar("$nome: ${mensagemDeErro(e)}", ehErro = true)
            } finally {
                marcarOcupado(nome, false)
                atualizarStatus()
            }
        }
    }

    private fun mensagemDeErro(e: Exception): String = when (e) {
        is SocketTimeoutException -> "não respondeu (confira o IP e se o PJLink está ativado)"
        is ConnectException -> "recusou a conexão (PJLink desativado ou modo de espera sem rede)"
        else -> e.message ?: "erro de conexão"
    }


    private fun marcarOcupado(nome: String, ocupado: Boolean) = _uiState.update { estado ->
        estado.copy(projetores = estado.projetores.map {
            if (it.dto.nome == nome) it.copy(ocupado = ocupado) else it
        })
    }

    private fun avisar(texto: String, ehErro: Boolean) =
        _uiState.update { it.copy(mensagem = MensagemTela(texto, ehErro)) }
}