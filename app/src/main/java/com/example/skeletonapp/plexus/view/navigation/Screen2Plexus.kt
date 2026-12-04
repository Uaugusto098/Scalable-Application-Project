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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skeletonapp.Model.UiStateGeral
import com.example.skeletonapp.plexus.view.Widgets.TextLightPlexus
import kotlinx.coroutines.launch





// ---------- Paleta Plexus ----------
private val Preto = Color(0xFF07060D)
private val FundoBarra = Color(0xFF120A20)   // barras de cima e de baixo
private val FundoCard = Color(0xFF16102A)
private val Roxo = Color(0xFF7C3AED)
private val Lavanda = Color(0xFFC4B5FD)
private val Branco = Color.White
private val Verde = Color(0xFF22C55E)
private val Cinza = Color(0xFF6B7280)

// ---------- Dados de mentira, só para ver o design ----------
private data class ProjetorDemo(val nome: String, val local: String, val online: Boolean)

private val projetoresDemo = listOf(
    ProjetorDemo("Projetor 01", "Fachada esquerda", true),
    ProjetorDemo("Projetor 02", "Fachada direita", true),
    ProjetorDemo("Projetor 03", "Maquete central", false),
    ProjetorDemo("Projetor 04", "Teto", true),
    ProjetorDemo("Projetor 05", "Piso interativo", false),
    ProjetorDemo("Projetor 06", "Parede lateral", true),
)

private data class AbaBottom(val titulo: String, val icone: ImageVector)

private val abasDemo = listOf(
    AbaBottom("Projetor Esquerda", Icons.Filled.Videocam),
    AbaBottom("Projetor Central", Icons.Filled.Videocam),
    AbaBottom("Projetore Direita", Icons.Filled.Videocam),

    )


@OptIn(ExperimentalMaterial3Api::class)   // a barra de cima ainda é "experimental" no Material 3
@Composable
fun ScreenProjetores(
    state: UiStateGeral,
    OscClick: (String) -> Unit,
    onVoltar: () -> Unit,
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
    val scope = rememberCoroutineScope()
    var abaSelecionada by remember { mutableIntStateOf(0) }

    fun mostrar(texto: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(texto)
        }
    }

    Scaffold(
        containerColor = Preto,


        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("PROJETORES", fontWeight = FontWeight.Light, letterSpacing = 6.sp)
                },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    IconButton(onClick = { mostrar("Status atualizado") }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Atualizar")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = FundoBarra,
                    titleContentColor = Branco,
                    navigationIconContentColor = Branco,
                    actionIconContentColor = Lavanda
                )
            )
        },


        bottomBar = {
            NavigationBar(containerColor = FundoBarra) {
                abasDemo.forEachIndexed { indice, aba ->
                    NavigationBarItem(
                        selected = abaSelecionada == indice,
                        onClick = { abaSelecionada = indice },
                        icon = { Icon(aba.icone, contentDescription = aba.titulo) },
                        label = { Text(aba.titulo) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Branco,
                            selectedTextColor = Branco,
                            indicatorColor = Roxo,                       // "pílula" atrás do ícone ativo
                            unselectedIconColor = Lavanda.copy(alpha = 0.6f),
                            unselectedTextColor = Lavanda.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        },


        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { mostrar("Todos os projetores ligados") },
                containerColor = Roxo,
                contentColor = Branco,
                icon = { Icon(Icons.Filled.PowerSettingsNew, contentDescription = null) },
                text = { Text("Ligar todos") }
            )
        },


        snackbarHost = {
            SnackbarHost(snackbar) { dados ->
                Snackbar(
                    snackbarData = dados,
                    containerColor = FundoCard,
                    contentColor = Branco,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    ) { innerPadding ->

        Column(Modifier.fillMaxSize().padding(innerPadding), verticalArrangement = Arrangement.spacedBy(1.dp,
            Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally){

            Icon(
                imageVector = Icons.Rounded.PowerSettingsNew,
                contentDescription = "Desligar projetor",
                modifier = Modifier.size(180.dp),
                tint=Color.White
            )


            FlowRow( horizontalArrangement=Arrangement.Center,verticalArrangement = Arrangement.spacedBy(1.dp,
                Alignment.CenterVertically)) {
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
                ) {
                    TextLightPlexus(
                        value = state.ip.trim(),
                        onValueChange = {},
                        placeholder = "Digite o ip aqui",
                        label = "IP",
                    )
                    TextLightPlexus(
                        value = state.port.trim(),
                        onValueChange = {},
                        placeholder = "Digite a porta aqui",
                        label = "PORTA",
                    )
                }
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



        }







        }
    }





// Preview para ver no Android Studio sem rodar no tablet
@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun PreviewScreenProjetores() {
    ScreenProjetores(state = UiStateGeral(), OscClick = {}, onVoltar = {})
}