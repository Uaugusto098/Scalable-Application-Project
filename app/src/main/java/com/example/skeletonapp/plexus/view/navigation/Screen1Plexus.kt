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
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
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

            Column(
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

                // Painel de controle (projetores), logo abaixo da engrenagem
                IconButton(onClick = onProjetoresTela) {
                    Icon(
                        imageVector = IconeProjetor,
                        contentDescription = "Painel de controle",
                        tint = Color.White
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
                    text = "ABSTRATOS",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            val botoesAbstratos = state.botoes.filter { it.tela == "abstratos" }

            if (botoesAbstratos.isEmpty()) {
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
                    val colunas = 3                 // linhas de 3; a última (com 1 ou 2) fica centralizada
                    val espacoH = 32.dp             // distância horizontal entre botões
                    val espacoV = 28.dp             // distância vertical entre botões
                    val margemH = 48.dp             // folga nas laterais
                    val margemV = 24.dp             // folga em cima e embaixo
                    val larguraMaxima = 260.dp      // botão nunca passa disso

                    val linhas = ((botoesAbstratos.size + colunas - 1) / colunas).coerceAtLeast(1)

                    // largura: divide a tela em 3 colunas
                    val larguraDisponivel = maxWidth - margemH * 2 - espacoH * (colunas - 1)
                    val larguraBotao = (larguraDisponivel / colunas).coerceAtMost(larguraMaxima)

                    // altura: divide a altura da tela pelas linhas (entre 56dp e 96dp)
                    val alturaBotao = ((alturaDisponivel - margemV * 2 - espacoV * (linhas - 1)) / linhas)
                        .coerceIn(56.dp, 96.dp)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = alturaDisponivel)   // centraliza na vertical quando sobra espaço
                            .padding(horizontal = margemH, vertical = margemV),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(espacoV, Alignment.CenterVertically)
                    ) {
                        botoesAbstratos.chunked(colunas).forEach { linha ->
                            Row(horizontalArrangement = Arrangement.spacedBy(espacoH)) {
                                linha.forEach { botao ->
                                    ButtonEdit(
                                        onClick = { oscClick(botao.endereco) },
                                        text = botao.nome,
                                        enabled = state.connectionVerify && botao.endereco.isNotBlank(),
                                        modifier = Modifier
                                            .width(larguraBotao)
                                            .height(alturaBotao),
                                        fontSize = 20.sp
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
                    val colunas = 3
                    val espacoH = 32.dp
                    val espacoV = 28.dp
                    val margemH = 48.dp
                    val margemV = 24.dp
                    val larguraMaxima = 260.dp

                    val linhas = ((botoesNatureza.size + colunas - 1) / colunas).coerceAtLeast(1)

                    val larguraDisponivel = maxWidth - margemH * 2 - espacoH * (colunas - 1)
                    val larguraBotao = (larguraDisponivel / colunas).coerceAtMost(larguraMaxima)

                    val alturaBotao = ((alturaDisponivel - margemV * 2 - espacoV * (linhas - 1)) / linhas)
                        .coerceIn(56.dp, 96.dp)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = alturaDisponivel)   // centraliza na vertical quando sobra espaço
                            .padding(horizontal = margemH, vertical = margemV),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(espacoV, Alignment.CenterVertically)
                    ) {
                        botoesNatureza.chunked(colunas).forEach { linha ->
                            Row(horizontalArrangement = Arrangement.spacedBy(espacoH)) {
                                linha.forEach { botao ->
                                    ButtonEdit(
                                        onClick = { oscClick(botao.endereco) },
                                        text = botao.nome,
                                        enabled = state.connectionVerify && botao.endereco.isNotBlank(),
                                        modifier = Modifier
                                            .width(larguraBotao)
                                            .height(alturaBotao),
                                        fontSize = 20.sp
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


/** Ícone de projetor desenhado à mão (o pacote de ícones do Material não traz um). */
private val IconeProjetor: ImageVector by lazy {
    ImageVector.Builder(
        name = "Projetor",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(
            "M4 7h16a2 2 0 0 1 2 2v6a2 2 0 0 1 -2 2H4a2 2 0 0 1 -2 -2V9a2 2 0 0 1 2 -2z " +
                "M15.5 9a3 3 0 1 0 0 6a3 3 0 1 0 0 -6z " +
                "M5 10h5v1.5H5z M5 12.5h5V14H5z " +
                "M5 17v2h2v-2z M17 17v2h2v-2z"
        ).toNodes(),
        pathFillType = PathFillType.EvenOdd,
        fill = SolidColor(Color.Black)
    ).build()
}
