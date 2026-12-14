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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.font.FontWeight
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PresentToAll
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skeletonapp.Model.UiStateGeral
import com.example.skeletonapp.Model.api.BotaoDto
import com.example.skeletonapp.R
import com.example.skeletonapp.plexus.view.Widgets.Assinatura
import com.example.skeletonapp.plexus.view.Widgets.EspacoLogoTexto
import com.example.skeletonapp.plexus.view.Widgets.LogoPlexusAnimada
import com.example.skeletonapp.plexus.view.Widgets.TamanhoLogo
import com.example.skeletonapp.plexus.view.Widgets.TextLightPlexus
import com.example.skeletonapp.widgetsgeral.ButtonEdit
import kotlinx.coroutines.launch


@Composable
fun Screen1Plexus(
    ipChange: (String) -> Unit,
    portChange: (String) -> Unit,
    OscClick: (String) -> Unit,
    state: UiStateGeral,
    onProjetoresTela: () -> Unit,
    onAbrirTela:(String)-> Unit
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
                ButtonEdit(onClick={onProjetoresTela()},
                    text="Painel de controle")

                LogoPlexusAnimada(
                    modifier = Modifier
                        .fillMaxWidth(TamanhoLogo)
                        .weight(1f, fill = false)
                )

                Spacer(Modifier.height(EspacoLogoTexto))

                Assinatura()


            }


        var botaocount:Int = 0
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .offset(y = 210.dp),
                horizontalArrangement = Arrangement.spacedBy(35.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (botao in state.botoes.filter { it.tela == null  }) {
                    ButtonEdit(
                        onClick = { OscClick(botao.endereco) },
                        text = botao.nome,
                        enabled = state.connectionVerify,
                        modifier = Modifier
                            .width(200.dp)
                            .height(70.dp),
                        fontSize = 18.sp
                    )
                    botaocount+=1

                    if(botaocount>3){
                        break
                    }
                    else
                        continue


                }
                ButtonEdit(
                    onClick = { onAbrirTela("abstratos") },
                    text = "Abstratos",
                    enabled = state.connectionVerify,
                    modifier = Modifier
                        .width(200.dp)
                        .height(70.dp),
                    fontSize = 18.sp
                )

                ButtonEdit(
                    onClick = { onAbrirTela("natureza") },
                    text = "Natureza",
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

@Composable
fun ScreenAbstratos(
    state: UiStateGeral,
    onVoltar: () -> Unit,
    oscClick: (String) -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()


    Scaffold(
        containerColor = Color.Black,
        snackbarHost = {
            SnackbarHost(snackbar) { dados ->
                Snackbar(
                    snackbarData = dados,
                    containerColor = Color(0xFF1A0B2E),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    ) { innerPadding ->

        Column(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(innerPadding)
                .padding(12.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onVoltar) {
                    Text("Voltar", color = Color.White)
                }
                Spacer(Modifier.weight(1f))
                Text("ABSTRATOS", color = Color.White, fontSize = 22.sp)
                Spacer(Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))
            val botoesprincipais = state.botoes.filter { it.tela != null }
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(botoesprincipais) { botao ->
                    ButtonEdit(
                        onClick = { oscClick(botao.endereco) },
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



@Composable
fun ScreenNatureza(
    state: UiStateGeral,
    onVoltar: () -> Unit,
    oscClick: (String) -> Unit
) {
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let { snackbar.showSnackbar(it) }
    }

    Scaffold(
        containerColor = Color.Black,
        snackbarHost = {
            SnackbarHost(snackbar) { dados ->
                Snackbar(
                    snackbarData = dados,
                    containerColor = Color(0xFF1A0B2E),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    ) { innerPadding ->

        Column(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(innerPadding)
        ) {
            // título centralizado de verdade, com o Voltar à esquerda
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                TextButton(
                    onClick = onVoltar,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Text("Voltar", color = Color.White)
                }
                Text(
                    text = "NATUREZA",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            val botoesNatureza = state.botoes.filter { it.tela == "natureza" }

            if (botoesNatureza.isEmpty()) {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nenhum botão configurado", color = Color.White.copy(alpha = 0.6f))
                }
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val alturaDisponivel = maxHeight
                    val espaco = 20.dp          // distância entre botões
                    val margem = 32.dp          // folga nas laterais
                    val larguraMaxima = 190.dp  // botão nunca passa disso

                    // quantas colunas cabem (cada botão com pelo menos 150dp)
                    val maxColunas = ((maxWidth - margem * 2 + espaco) / (150.dp + espaco))
                        .toInt().coerceIn(2, 6)

                    // distribui de forma equilibrada: 6 botões viram 3+3, 7 viram 4+3
                    val linhas = ((botoesNatureza.size + maxColunas - 1) / maxColunas).coerceAtLeast(1)
                    val colunas = ((botoesNatureza.size + linhas - 1) / linhas).coerceAtLeast(1)

                    val larguraDisponivel = maxWidth - margem * 2 - espaco * (colunas - 1)
                    val larguraBotao = (larguraDisponivel / colunas).coerceAtMost(larguraMaxima)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = alturaDisponivel)   // centraliza na vertical quando sobra espaço
                            .padding(horizontal = margem, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(espaco, Alignment.CenterVertically)
                    ) {
                        botoesNatureza.chunked(colunas).forEach { linha ->
                            Row(horizontalArrangement = Arrangement.spacedBy(espaco)) {
                                linha.forEach { botao ->
                                    ButtonEdit(
                                        onClick = { oscClick(botao.endereco) },
                                        text = botao.nome,
                                        enabled = state.connectionVerify && botao.endereco.isNotBlank(),
                                        modifier = Modifier
                                            .width(larguraBotao)
                                            .height(botao.alturaDp.dp),
                                        fontSize = if (colunas >= 5) 15.sp else 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
