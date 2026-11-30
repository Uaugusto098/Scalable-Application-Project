package com.example.skeletonapp.plexus.view

import android.graphics.Paint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skeletonapp.Model.UiStateGeral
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
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        LogoPlexusAnimada(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize(TamanhoLogo)
        )

        // Campos de IP e porta: canto superior direito
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 24.dp, end = 32.dp)
        ) {
            TextLightPlexus(
                value = state.ip.trim(),
                onValueChange = ipChange,
                placeholder = "Digite o IP",
                label = "IP"
            )
            TextLightPlexus(
                value = state.port.trim(),
                onValueChange = portChange,
                placeholder = "Digite a Porta",
                label = "Porta"
            )
        }
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .offset(y = 90.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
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


