package io.hermes.dialup.di

import androidx.navigation.NavHostController
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.hermes.dialup.state.ConnectionStore
import io.hermes.dialup.state.StubConnectionStore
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
}

@Module
@InstallIn(SingletonComponent::class)
abstract class ConnectionModule {

    @Binds
    @Singleton
    abstract fun bindConnectionStore(impl: StubConnectionStore): ConnectionStore
}
