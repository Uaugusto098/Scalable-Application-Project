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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


data class ProjetorUi(
    val dto: ProjetoresDTO,
    val status: StatusProjetor = StatusProjetor.DESCONHECIDO,
    val ocupado: Boolean = false,

){
    val ligado : Boolean get() = status == StatusProjetor.LIGADO || status== StatusProjetor.AQUECENDO
    val temIp : Boolean get() = dto.ip.isNotBlank()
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
        ProjetoresDTO(nome="Projetor da Esquerda",ip="", senha = null, local = ""),
        ProjetoresDTO(nome="Projetor do Centro",ip="", senha = null, local = ""),
        ProjetoresDTO(nome="Projetor da Direita",ip="", senha = null, local = "")

    )


    init {
        // Lista de projetores vem do JSON (e do cache, sem internet)
        viewModelScope.launch {
            configRepository.config.collect { cfg ->
                val lista = cfg?.projetores.orEmpty()
                _uiState.update { estado ->
                    estado.copy(projetores = lista.map { dto ->
                        estado.projetores.firstOrNull { it.dto.ip == dto.ip }?.copy(dto = dto)
                            ?: ProjetorUi(dto)
                    })
                }
            }
        }
        // Atualiza o status de todos a cada 10 s
        viewModelScope.launch {
            while (true) {
                atualizarStatus()
                delay(10_000)
            }
        }
    }

    private suspend fun atualizarStatus() {


        val atuais = _uiState.value.projetores
        val resultados =
            atuais.map { p -> viewModelScope.async { p.dto.ip to repo.status(p.dto) } }.awaitAll()

        _uiState.update { estado ->
            estado.copy(projetores = estado.projetores.map { p ->
                val novo = resultados.firstOrNull { it.first == p.dto.ip }?.second ?: p.status
                p.copy(status = novo)
            })
        }
    }

    fun ligar(ip: String) = comando(ip, "ligado") { repo.ligar(it) }
    fun desligar(ip: String) = comando(ip, "desligado") { repo.desligar(it) }
    fun ligarTodos() = _uiState.value.projetores.forEach { ligar(it.dto.ip) }

  


    private fun comando(ip: String, acao: String, bloco: suspend (ProjetoresDTO) -> Unit) {
        val projetor = _uiState.value.projetores.firstOrNull { it.dto.ip == ip } ?: return
        viewModelScope.launch {
            marcarOcupado(ip, true)
            try {
                bloco(projetor.dto)
                avisar("${projetor.dto.nome} $acao", ehErro = false)
            } catch (e: Exception) {
                avisar("${projetor.dto.nome}: ${e.message ?: "sem conexão"}", ehErro = true)
            } finally {
                marcarOcupado(ip, false)
                atualizarStatus()
            }
        }
    }

    private fun marcarOcupado(ip: String, ocupado: Boolean) = _uiState.update { estado ->
        estado.copy(projetores = estado.projetores.map {
            if (it.dto.ip == ip) it.copy(ocupado = ocupado) else it
        })
    }

    private fun avisar(texto: String, ehErro: Boolean) =
        _uiState.update { it.copy(mensagem = MensagemTela(texto, ehErro)) }
}






















