package io.hermes.dialup.di

import androidx.navigation.NavHostController
import dagger.Module
import dagger.Provides
import dagger.Binds
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.hermes.dialup.data.net.GatewayClient
import io.hermes.dialup.data.net.TicketClient
import io.hermes.dialup.state.ConnectionStore
import io.hermes.dialup.state.GatewayConnectionStore
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * App-shell Hilt bindings (spec B1 item 6).
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Holder for the [NavHostController] created by the shell (see
     * [io.hermes.dialup.nav.AppNavHost]). Lets ViewModels (B2
     * ConnectViewModel, later B4/B5) inject the live controller for
     * cross-screen navigation instead of passing it by hand.
     */
    @Provides
    @Singleton
    fun provideNavHostController(controller: NavHostController): NavHostController = controller

    /**
     * OkHttp client configured with a short connect timeout (the gateway
     * is on the local loopback — 5 s is plenty).
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Wire the GatewayClient for use by GatewayRepository and other components.
     */
    @Provides
    @Singleton
    fun provideGatewayClient(okHttpClient: OkHttpClient): GatewayClient {
        return GatewayClient(okHttpClient)
    }

    /**
     * Wire the TicketClient for use by GatewayRepository.
     */
    @Provides
    @Singleton
    fun provideTicketClient(okHttpClient: OkHttpClient): TicketClient {
        return TicketClient(okHttpClient)
    }
}

/**
 * B2 binding: wire the real gateway connection store (replaces StubConnectionStore from B1).
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class ConnectionModule {

    @Binds
    @Singleton
    abstract fun bindConnectionStore(impl: GatewayConnectionStore): ConnectionStore
}
