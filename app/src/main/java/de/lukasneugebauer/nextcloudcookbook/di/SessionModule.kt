package de.lukasneugebauer.nextcloudcookbook.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import de.lukasneugebauer.nextcloudcookbook.core.data.AccountDataEraser
import de.lukasneugebauer.nextcloudcookbook.core.data.DataStoreLegacyAccount
import de.lukasneugebauer.nextcloudcookbook.core.data.LegacyAccount
import de.lukasneugebauer.nextcloudcookbook.core.domain.usecase.ClearAccountDataUseCase
import io.github.auborddulit.kit.code.ChiffreAndroid
import io.github.auborddulit.kit.nextcloud.Coffre
import io.github.auborddulit.kit.nextcloud.Http
import io.github.auborddulit.kit.nextcloud.HttpJava
import javax.inject.Provider
import javax.inject.Singleton

/** The sign-in of the graphics kit. */
@Module
@InstallIn(SingletonComponent::class)
object SessionModule {
    /** Also the name of the key in the phone since the first encrypted version: never change it. */
    private const val SAFE_NAME = "harrypopote_account"

    /** The name Nextcloud shows for the app password, in Settings → Security. */
    private const val USER_AGENT = "Harry Popote (Android)"

    @Provides
    @Singleton
    fun provideSafe(
        @ApplicationContext context: Context,
    ): Coffre = Coffre(context, fichier = SAFE_NAME, alias = SAFE_NAME)

    @Provides
    @Singleton
    fun provideHttp(): Http = HttpJava(USER_AGENT)

    @Provides
    @Singleton
    fun provideLegacyAccount(
        @ApplicationContext context: Context,
    ): LegacyAccount = DataStoreLegacyAccount(context, ChiffreAndroid(SAFE_NAME))

    /** Created only when needed: what it erases itself depends on the account. */
    @Provides
    fun provideAccountDataEraser(clearAccountData: Provider<ClearAccountDataUseCase>): AccountDataEraser =
        AccountDataEraser { clearAccountData.get().erase() }
}
