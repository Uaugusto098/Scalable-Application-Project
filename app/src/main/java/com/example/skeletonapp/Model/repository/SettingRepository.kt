package com.example.skeletonapp.Model.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.skeletonapp.Model.api.OscDto
import com.example.skeletonapp.Model.osc.OscDestiny
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


// Arquivo responsável pelo assunto do app, como Cena. O SettingsRepository guarda e lê as preferências do operador.
 private val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class SettingRepository @Inject constructor(@ApplicationContext private val context: Context) {

    private object Chaves{
        val IP=stringPreferencesKey("osc_ip")
        val PORT=intPreferencesKey("osc_port")
        val CONFIG_JSON=stringPreferencesKey("config_json")
        val OSC_REMOTO_IP=stringPreferencesKey("osc_remoto_ip")
        val OSC_REMOTO_PORT=intPreferencesKey("osc_remoto_port")
    }

    val destino:Flow<OscDestiny?> = context.dataStore.data.map { prefs->
        val ipSave=prefs[Chaves.IP]
        val portSave=prefs[Chaves.PORT]
        if(ipSave!=null && portSave!=null) OscDestiny(ipSave=ipSave,portSave=portSave) else null
    }

    /** Último osc (ip/porta) que veio do JSON e já foi tratado. Serve para só aplicar o JSON quando ele MUDAR. */
    val oscRemoto: Flow<OscDto?> = context.dataStore.data.map { prefs ->
        val ip = prefs[Chaves.OSC_REMOTO_IP]
        val porta = prefs[Chaves.OSC_REMOTO_PORT]
        if (ip != null && porta != null) OscDto(ip = ip, porta = porta) else null
    }

    val configJson: Flow<String?> = context.dataStore.data.map { it[Chaves.CONFIG_JSON] }

    suspend fun savePrefsDestiny(destino: OscDestiny){
        context.dataStore.edit{prefs->
            prefs[Chaves.IP]=destino.ipSave
            prefs[Chaves.PORT]=destino.portSave
        }
    }

    suspend fun saveOscRemoto(osc: OscDto){
        context.dataStore.edit { prefs->
            prefs[Chaves.OSC_REMOTO_IP]=osc.ip
            prefs[Chaves.OSC_REMOTO_PORT]=osc.porta
        }
    }

    suspend fun saveConfigJson(json:String){
        context.dataStore.edit { it[Chaves.CONFIG_JSON]=json }
    }


}


