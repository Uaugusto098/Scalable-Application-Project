package com.example.skeletonapp.plexus.view.navigation


import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.skeletonapp.Model.UiStateGeral
import com.example.skeletonapp.Model.api.BotaoDto
import com.example.skeletonapp.Model.viewmodel.ViewModelGeral
import com.example.skeletonapp.plexus.noelandiaplexus.view.CueNoelandia
import com.example.skeletonapp.plexus.noelandiaplexus.view.Screen1Noelandia
import com.example.skeletonapp.plexus.viewmodel.ProjetoresViewModel


@Composable
fun AppNavigationPlexus() {
    val backStack = rememberNavBackStack(Screen1PlexusKey)
    val viewModel: ViewModelGeral = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.usarBotoesPadrao(CuesPlexus.ListaCenas.Cenas.map { BotaoDto(it.name, it.endereco) })
    }
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<Screen1PlexusKey> {
                //Configuração para as funções da tela
                Screen1Plexus(
                    ipChange = viewModel::IpChange,
                    portChange = viewModel::PortChange,
                    OscClick = viewModel::OscClick,
                    state = state,
                    onProjetoresTela = { backStack.add(Screen2PlexusKey) },
                    onAbrirTela = {
                        tela->
                                when(tela){
                                    "abstratos" ->backStack.add(AbstratosKey)
                                    "natureza"-> backStack.add(NaturezaKey)
                                }

                    }
                )
            }
            entry<Screen2PlexusKey> {
                val ViewModel: ProjetoresViewModel = hiltViewModel()
                val state by ViewModel.uiState.collectAsStateWithLifecycle()
                ScreenProjetores(
                    state = state,
                    onLigar = ViewModel::ligar,
                    onDesligar = ViewModel::desligar,
                    onLigarTodos = ViewModel::ligarTodos,
                    onVoltar = { backStack.removeLastOrNull() },
                    onIpChange = ViewModel::definirIp,
                    onSenhaChange = ViewModel::definirSenha
                )
            }

            entry<AbstratosKey> {

                ScreenAbstratos(
                    state = state,
                    onVoltar = { backStack.removeLastOrNull() },
                    oscClick = { endereco -> viewModel.OscClick(endereco) }
                )
            }
            entry<NaturezaKey> {

                ScreenNatureza(
                    state = state,
                    onVoltar = { backStack.removeLastOrNull() },
                    oscClick = { endereco -> viewModel.OscClick(endereco) }
                )
            }
        }


    )
}


//Tela extra do app plexus para empreedimento em salvador
@Composable
fun AppNavigationNoelandia() {
    val backStack = rememberNavBackStack(Screen1NoelandiaPlexusKey)
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {

            entry<Screen1NoelandiaPlexusKey> {
                //Configuração para viewmodel e state geral
                val viewModel: ViewModelGeral = hiltViewModel()
                LaunchedEffect(viewModel) {
                    viewModel.usarBotoesPadrao(CueNoelandia.CenasNoelandia.cenas.map {
                        BotaoDto(
                            it.nome,
                            it.endereco
                        )
                    })
                }
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                //Configuração para as funções da tela
                Screen1Noelandia(
                    ipChange = viewModel::IpChange,
                    portChange = viewModel::PortChange,
                    OscClick = viewModel::OscClick,
                    state = state,
                )
            }
        })
}

























