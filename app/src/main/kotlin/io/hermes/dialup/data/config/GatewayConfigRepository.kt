package io.hermes.dialup.data.config

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gateway connection configuration persisted via DataStore-preferences.
 */
data class GatewayConfig(
    val gatewayUrl: String = "",
    val bearerToken: String = ""
)

/**
 * Singleton repository that reads/writes GatewayConfig via DataStore-preferences.
 */
@Singleton
class GatewayConfigRepository @Inject constructor(
    @ApplicationContext context: Context
) {
    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
        produceFile = { File(context.filesDir, "gateway_config.preferences_pb") }
    )

    private val GATEWAY_URL_KEY = stringPreferencesKey("gateway_url")
    private val BEARER_TOKEN_KEY = stringPreferencesKey("bearer_token")
    // No prefilled host: the user enters their own backend URL (gateway-hosted Webapp, default port 9120).
    private val DEFAULT_URL = ""

    val configFlow: Flow<GatewayConfig> = dataStore.data.map { prefs ->
        GatewayConfig(
            gatewayUrl = prefs[GATEWAY_URL_KEY] ?: DEFAULT_URL,
            bearerToken = prefs[BEARER_TOKEN_KEY] ?: ""
        )
    }

    suspend fun update(gatewayUrl: String, bearerToken: String) {
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs[GATEWAY_URL_KEY] = gatewayUrl
                prefs[BEARER_TOKEN_KEY] = bearerToken
            }
        }
    }
}
