package com.example.skeletonapp.plexus.view.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PresentToAll
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skeletonapp.Model.UiStateGeral
import com.example.skeletonapp.R
import com.example.skeletonapp.plexus.view.Widgets.Assinatura
import com.example.skeletonapp.plexus.view.Widgets.EspacoLogoTexto
import com.example.skeletonapp.plexus.view.Widgets.LogoPlexusAnimada
import com.example.skeletonapp.plexus.view.Widgets.TamanhoLogo
import com.example.skeletonapp.plexus.view.Widgets.TextLightPlexus
import com.example.skeletonapp.widgetsgeral.ButtonEdit


@Composable
fun Screen1Plexus(
    ipChange: (String) -> Unit,
    portChange: (String) -> Unit,
    OscClick: (String) -> Unit,
    state: UiStateGeral,
    onProjetoresTela: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var InputsMode by remember { mutableStateOf(false) }


    val rotacaoEngrenagem by animateFloatAsState(
        targetValue = if (InputsMode) 90f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rotacaoEngrenagem"
    )

    val snackbar = remember { SnackbarHostState() }

    // Sempre que chegar uma mensagem nova do ViewModel, mostra na tela
    LaunchedEffect(state.error) {
        state.error?.let { snackbar.showSnackbar(it) }
    }

    Scaffold(
        containerColor = Color.Black,
        snackbarHost = {
            SnackbarHost(snackbar) { dados ->
                Snackbar(
                    snackbarData = dados,
                    containerColor = Color(0xFF1A0B2E),   // roxo bem escuro
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    )
    { innerPadding ->

        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(innerPadding)
        ) {

            AnimatedVisibility(
                visible = InputsMode,
                enter = expandHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    expandFrom = Alignment.End
                ) + slideInHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    initialOffsetX = { it / 3 }
                ) + fadeIn(animationSpec = tween(durationMillis = 250, delayMillis = 50)),
                exit = shrinkHorizontally(
                    animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
                    shrinkTowards = Alignment.End
                ) + slideOutHorizontally(
                    animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
                    targetOffsetX = { it / 3 }
                ) + fadeOut(animationSpec = tween(durationMillis = 150))
            )

            {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 24.dp, end = 32.dp)
                        .offset(x = 100.dp)


                ) {
                    TextLightPlexus(
                        value = state.ip.trim(),
                        onValueChange = ipChange,
                        placeholder = "Digite o ip aqui",
                        label = "IP",
                    )
                    TextLightPlexus(
                        value = state.port.trim(),
                        onValueChange = portChange,
                        placeholder = "Digite a porta aqui",
                        label = "Porta",
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(top = 24.dp, end = 32.dp)
                    .offset(x = 40.dp)
            )
            {
                IconButton(onClick = {
                    InputsMode = !InputsMode
                    if (!InputsMode) focusManager.clearFocus()
                }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Configurações",
                        tint = Color.White,
                        modifier = Modifier.graphicsLayer { rotationZ = rotacaoEngrenagem }
                    )
                }


            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(vertical = 48.dp)
            ) {
                IconButton(onClick = {onProjetoresTela()}) {
                Icon(
                    painter = painterResource(id = R.drawable.projetorico),
                    modifier= Modifier.width(35.dp).height(35.dp).offset(x=-600.dp),
                    contentDescription = "Projetor",
                    tint=Color.White,
                )}

                LogoPlexusAnimada(
                    modifier = Modifier
                        .fillMaxWidth(TamanhoLogo)
                        .weight(1f, fill = false)
                )

                Spacer(Modifier.height(EspacoLogoTexto))

                Assinatura()


            }



            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .offset(y = 210.dp),
                horizontalArrangement = Arrangement.spacedBy(35.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (botao in state.botoes) {
                    ButtonEdit(
                        onClick = { OscClick(botao.endereco) },
                        text = botao.nome,
                        enabled = state.connectionVerify,
                        modifier = Modifier
                            .width(200.dp)
                            .height(70.dp),
                        fontSize = 18.sp
                    )
                }


            }

        }
    }

}
