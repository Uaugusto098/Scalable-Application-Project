package com.example.skeletonapp.plexus.view.navigation

data class CuesPlexus(
    val name: String="",
    val endereco: String="",
) {

    data object ListaCenas {
        val Cenas = listOf(
            CuesPlexus("Cena 1", "/1"),
            CuesPlexus("Cena 2", "/2"),
            CuesPlexus("Cena 3", "/3"),
        )
    }
}
