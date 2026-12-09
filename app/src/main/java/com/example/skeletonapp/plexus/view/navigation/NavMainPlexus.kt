package com.example.skeletonapp.plexus.view.navigation

import ProjetoresViewModel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.skeletonapp.Model.api.BotaoDto
import com.example.skeletonapp.Model.viewmodel.ViewModelGeral
import com.example.skeletonapp.plexus.noelandiaplexus.view.CueNoelandia
import com.example.skeletonapp.plexus.noelandiaplexus.view.Screen1Noelandia


@Composable
fun AppNavigationPlexus() {
        val backStack = rememberNavBackStack(Screen1PlexusKey)
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<Screen1PlexusKey> {
                    //Configuração para viewmodel e state geral
                    val viewModel: ViewModelGeral = hiltViewModel()
                    LaunchedEffect(viewModel) {
                        viewModel.usarBotoesPadrao(CuesPlexus.ListaCenas.Cenas.map {
                            BotaoDto(
                                it.name,
                                it.endereco
                            )
                        })
                    }
                    val state by viewModel.uiState.collectAsStateWithLifecycle()
                    //Configuração para as funções da tela
                    Screen1Plexus(
                        ipChange = viewModel::IpChange,
                        portChange = viewModel::PortChange,
                        OscClick = viewModel::OscClick,
                        state = state,
                        onProjetoresTela = {backStack.add(Screen2PlexusKey)}
                    )
                }
                entry<Screen2PlexusKey>{
                    val ViewModel: ProjetoresViewModel=hiltViewModel()
                    val state by ViewModel.uiState.collectAsStateWithLifecycle()
                    ScreenProjetores(
                        state = state,
                        onLigar = ViewModel ::ligar,
                        onDesligar = ViewModel::desligar,
                        onLigarTodos = ViewModel::ligarTodos,
                        onVoltar={backStack.removeLastOrNull()




                        }
                    )

                }

            })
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

























