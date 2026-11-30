package com.example.skeletonapp.Althea.view.navigation

import NameCues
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
import com.example.skeletonapp.Althea.view.screens.MainScreen
import com.example.skeletonapp.Model.api.BotaoDto
import com.example.skeletonapp.Model.viewmodel.ViewModelGeral


//Arquivo responsável pela lógica das navegações de tela.


@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(ScreenKey1)
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            //TELA 1
            entry<ScreenKey1> {
                val viewModel: ViewModelGeral = hiltViewModel()
                LaunchedEffect(viewModel)
                {
                    viewModel.usarBotoesPadrao(NameCues.cues.map { BotaoDto(it.nome, it.endereco) })

                }
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                MainScreen(
                    Conectar = {
                        backStack.add(ScreenKey2)
                        viewModel.DestinySave()
                    },
                    stateScreen = state,
                    IpChange = viewModel::IpChange,
                    PortChange = viewModel::PortChange,
                    OscClick = viewModel::OscClick


                )
            }


        }


    )

}








