package com.example.skeletonapp.plexus.noelandiaplexus.view

data class CueNoelandia(
    val nome: String="",
    val endereco: String=""

) {


    data object CenasNoelandia{
        val cenas = listOf(

            CueNoelandia("STANDBY","/1"),
            CueNoelandia("INICIAR","/2")
        )
    }

}



