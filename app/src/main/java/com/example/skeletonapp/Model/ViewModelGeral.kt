package com.example.skeletonapp.Model.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skeletonapp.Althea.view.PaletaRemota
import com.example.skeletonapp.BuildConfig
import com.example.skeletonapp.Model.UiStateGeral
import com.example.skeletonapp.Model.api.BotaoDto
import com.example.skeletonapp.Model.api.OscDto
import com.example.skeletonapp.Model.repository.ConfigRepository
import com.example.skeletonapp.Model.repository.MainRepository
import com.example.skeletonapp.Model.repository.SettingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

/**
 * Toda a lógica comum dos apps: config remota (JSON), IP/porta salvos e envio de OSC.
 * Não é usada direto: o ViewModelGeral e os ViewModels personalizados herdam dela.
 */
abstract class ViewModelBase(
    private val repository: MainRepository,
    private val settingRepository: SettingRepository,
    private val configRepository: ConfigRepository
) : ViewModel() {

    // `protected`: só esta classe e os ViewModels filhos podem alterar o estado
    protected val _uiState = MutableStateFlow(UiStateGeral())
    val uiState: StateFlow<UiStateGeral> = _uiState.asStateFlow()

    private var ultimoOscRemoto: OscDto? = null
    private var tinhaDestinoSalvo = false
    private var botoesVieramDoJson = false

    init {
        // 1) Config salva no tablet: botões e cores aparecem na hora, mesmo sem rede
        viewModelScope.launch {
            configRepository.config.collect { cfg ->
                cfg ?: return@collect
                PaletaRemota.aplicar(cfg.cores)
                if (cfg.botoes.isNotEmpty()) {
                    botoesVieramDoJson = true
                    _uiState.update { it.copy(botoes = cfg.botoes) }
                }
            }
        }
        // 2) IP/porta salvos, depois consulta o JSON a cada 1 minuto
        viewModelScope.launch {
            settingRepository.destino.first()?.let { salvo ->
                _uiState.update { it.copy(ip = salvo.ipSave, port = salvo.portSave.toString()) }
            }
            tinhaDestinoSalvo = settingRepository.destino.first() != null
            ultimoOscRemoto = settingRepository.oscRemoto.first()
            while (true) {
                atualizarConfig()
                delay(10_000)
            }
        }
    }

    /**
     * Botões que aparecem enquanto o JSON não chega (ou se não houver internet).
     * Se o JSON já trouxe botões, esta chamada é ignorada. Pode chamar mais de uma vez.
     */
    fun usarBotoesPadrao(lista: List<BotaoDto>) {
        if (botoesVieramDoJson || _uiState.value.botoes.isNotEmpty()) return
        _uiState.update { it.copy(botoes = lista) }
    }

    private suspend fun atualizarConfig() {
        val osc = configRepository.atualizar(BuildConfig.CONFIG_ARQUIVO)?.osc ?: return
        if (osc.ip.isBlank() || osc.porta !in 1..65535) return

        // O JSON só vale quando ele MUDA. Se for o mesmo de antes, o que está no tablet
        // (inclusive o IP digitado à mão) continua valendo.
        if (osc == ultimoOscRemoto) return

        val primeiraLeitura = ultimoOscRemoto == null
        ultimoOscRemoto = osc
        settingRepository.saveOscRemoto(osc)   // lembra do JSON visto, mesmo depois de fechar o app

        // Já havia um IP salvo no tablet e esta é a primeira leitura do JSON: não sobrescreve.
        if (primeiraLeitura && tinhaDestinoSalvo) return

        _uiState.update { it.copy(ip = osc.ip.trim(), port = osc.porta.toString()) }
        DestinySave()
    }

    open fun IpChange(newIp: String) {
        _uiState.update { it.copy(ip = newIp.trim()) }
        DestinySave()
    }

    open fun PortChange(newPort: String) {
        _uiState.update { it.copy(port = newPort.filter { c -> c.isDigit() }) }
        DestinySave()
    }

    fun DestinySave() {
        val destino = uiState.value.destino ?: return
        viewModelScope.launch { settingRepository.savePrefsDestiny(destino) }
    }

    /** `open`: um app personalizado pode trocar ou complementar este comportamento. */
    open fun OscClick(cena: String) {
        val destino = uiState.value.destino ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(sending = true, error = null) }
            try {
                repository.sendCues(destino, cena)
                _uiState.update { it.copy(error = "Envio realizado") }
            } catch (e: IOException) {
                _uiState.update { it.copy(error = "Cena não disparada, erro no envio: ${e.message}") }
            } finally {
                _uiState.update { it.copy(sending = false) }
            }
        }
    }
}

/** O ViewModel pronto para usar: apps sem nada de especial usam este direto. */
@HiltViewModel
class ViewModelGeral @Inject constructor(
    repository: MainRepository,
    settingRepository: SettingRepository,
    configRepository: ConfigRepository
) : ViewModelBase(repository, settingRepository, configRepository)