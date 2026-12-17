package com.example.skeletonapp.plexus.view.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.example.skeletonapp.Model.Projetor.StatusProjetor
import com.example.skeletonapp.plexus.view.Widgets.BordaVidro
import com.example.skeletonapp.plexus.view.Widgets.BotaoPower
import com.example.skeletonapp.plexus.view.Widgets.Branco
import com.example.skeletonapp.plexus.view.Widgets.FundoBase
import com.example.skeletonapp.plexus.view.Widgets.FundoMeio
import com.example.skeletonapp.plexus.view.Widgets.FundoTopo
import com.example.skeletonapp.plexus.view.Widgets.Lavanda
import com.example.skeletonapp.plexus.view.Widgets.Magenta
import com.example.skeletonapp.plexus.view.Widgets.TextLightPlexus
import com.example.skeletonapp.plexus.view.Widgets.TextoSuave
import com.example.skeletonapp.plexus.view.Widgets.Verde
import com.example.skeletonapp.plexus.view.Widgets.Vermelho
import com.example.skeletonapp.plexus.view.Widgets.Vidro
import com.example.skeletonapp.plexus.viewmodel.ProjetorUiState




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenProjetores(
    state: ProjetorUiState,
    onVoltar: () -> Unit,
    onLigar: (String) -> Unit,
    onDesligar: (String) -> Unit,
    onLigarTodos: () -> Unit,
    onIpChange: (nome: String, ip: String) -> Unit,
    onSenhaChange: (nome: String, senha: String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var abaSelecionada by remember { mutableIntStateOf(0) }
    var inputsMode by remember { mutableStateOf(false) }

    val indice = abaSelecionada.coerceIn(0, (state.projetores.size - 1).coerceAtLeast(0))
    val selecionado = state.projetores.getOrNull(indice)

    val rotacaoEngrenagem by animateFloatAsState(
        targetValue = if (inputsMode) 90f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rotacaoEngrenagem"
    )


    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.mensagem) {
        val msg = state.mensagem ?: return@LaunchedEffect
        snackbar.showSnackbar(msg.texto, duration = SnackbarDuration.Short)
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to FundoTopo,
                    0.4f to FundoMeio,
                    1f to FundoBase
                )
            )
            .drawBehind {
                val centro = Offset(size.width / 2f, 0f)
                val raio = size.width * 0.75f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x4D9D4EDD), Color.Transparent),
                        center = centro,
                        radius = raio
                    ),
                    radius = raio,
                    center = centro
                )
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,

            snackbarHost = {
                SnackbarHost(snackbar) { dados ->
                    val ehErro = state.mensagem?.ehErro == true
                    val forma = RoundedCornerShape(20.dp)
                    Snackbar(
                        snackbarData = dados,
                        containerColor = Vidro,
                        contentColor = Branco,
                        shape = forma,
                        modifier = Modifier
                            .padding(16.dp)
                            .border(
                                1.dp,
                                if (ehErro) Vermelho else Lavanda.copy(alpha = 0.6f),
                                forma
                            )
                    )
                }
            },


            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {


                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onVoltar) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar",
                                tint = Branco
                            )
                        }

                        Spacer(Modifier.weight(1f))

                        AnimatedVisibility(
                            visible = inputsMode && selecionado != null,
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
                            ) + fadeIn(
                                animationSpec = tween(
                                    durationMillis = 250,
                                    delayMillis = 50
                                )
                            ),
                            exit = shrinkHorizontally(
                                animationSpec = tween(
                                    durationMillis = 250,
                                    easing = FastOutSlowInEasing
                                ),
                                shrinkTowards = Alignment.End
                            ) + slideOutHorizontally(
                                animationSpec = tween(
                                    durationMillis = 250,
                                    easing = FastOutSlowInEasing
                                ),
                                targetOffsetX = { it / 3 }
                            ) + fadeOut(animationSpec = tween(durationMillis = 150))
                        ) {
                            if (selecionado != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TextLightPlexus(
                                        value = selecionado.dto.ip,
                                        onValueChange = { onIpChange(selecionado.dto.nome, it) },
                                        label = "IP",
                                        placeholder = "IP do ${selecionado.dto.nome}"
                                    )
                                    TextLightPlexus(
                                        value = selecionado.dto.senha.orEmpty(),
                                        onValueChange = { onSenhaChange(selecionado.dto.nome, it) },
                                        label = "SENHA",
                                        placeholder = "Senha PJLink (opcional)"
                                    )
                                    Spacer(Modifier.width(4.dp))
                                }
                            }
                        }

                        IconButton(onClick = onLigarTodos) {
                            Icon(
                                Icons.Rounded.PowerSettingsNew,
                                contentDescription = "Ligar todos",
                                tint = Branco
                            )
                        }

                        IconButton(onClick = {
                            inputsMode = !inputsMode
                            if (!inputsMode) focusManager.clearFocus()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Configurações",
                                tint = Branco,
                                modifier = Modifier.graphicsLayer { rotationZ = rotacaoEngrenagem }
                            )
                        }
                    }
                }
            },


            bottomBar = {
                val formaBarra = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                NavigationBar(
                    containerColor = Vidro.copy(alpha = 0.92f),
                    modifier = Modifier
                        .clip(formaBarra)
                        .border(1.dp, BordaVidro, formaBarra)
                ) {
                    state.projetores.forEachIndexed { i, projetor ->
                        NavigationBarItem(
                            selected = indice == i,
                            onClick = {
                                abaSelecionada = i
                                focusManager.clearFocus()
                            },
                            icon = {
                                BadgedBox(badge = {
                                    if (projetor.status == StatusProjetor.LIGADO) Badge(
                                        containerColor = Verde
                                    )
                                }) {
                                    Icon(
                                        Icons.Filled.Videocam,
                                        contentDescription = projetor.dto.nome
                                    )
                                }
                            },
                            label = { Text(projetor.dto.nome) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Branco,
                                selectedTextColor = Branco,
                                indicatorColor = Magenta.copy(alpha = 0.55f),
                                unselectedIconColor = TextoSuave,
                                unselectedTextColor = TextoSuave
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->

            if (state.projetores.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nenhum projetor configurado", color = TextoSuave)
                }
            } else {
                Crossfade(
                    targetState = indice,
                    animationSpec = tween(250),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),

                    label = "trocaAba"
                ) { i ->
                    val projetor = state.projetores.getOrNull(i)
                    if (projetor != null) {
                        BotaoPower(
                            projetor = projetor,
                            onToggle = {
                                focusManager.clearFocus()
                                if (projetor.ligado) onDesligar(projetor.dto.nome)
                                else onLigar(projetor.dto.nome)
                            }
                        )
                    }
                }
            }
        }
    }
}



