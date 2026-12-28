package com.pama.plant2.mechanics.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.pama.plant2.mechanics.BuildConfig
import com.pama.plant2.mechanics.data.local.db.ActivityDao
import com.pama.plant2.mechanics.data.local.db.ActivityLogDao
import com.pama.plant2.mechanics.data.local.db.BAPDao
import com.pama.plant2.mechanics.data.local.db.BUSDao
import com.pama.plant2.mechanics.data.local.db.BacklogDao
import com.pama.plant2.mechanics.data.local.db.CodeUnitDao
import com.pama.plant2.mechanics.data.local.db.DailyArticDao
import com.pama.plant2.mechanics.data.local.db.DailyRigidDao
import com.pama.plant2.mechanics.data.local.db.InspectionPlanDao
import com.pama.plant2.mechanics.data.local.db.MOLDao
import com.pama.plant2.mechanics.data.local.db.MidlifeDao
import com.pama.plant2.mechanics.data.local.db.PhotoVaultDao
import com.pama.plant2.mechanics.data.local.db.Plant2Database
import com.pama.plant2.mechanics.data.local.db.WhatsAppGroupDao
import com.pama.plant2.mechanics.data.remote.Plant2WebAppRetrofitApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): Plant2Database =
        Room.databaseBuilder(context, Plant2Database::class.java, "plant2_mtbu_db")
            .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideCodeUnitDao(db: Plant2Database): CodeUnitDao = db.codeUnitDao()
    @Provides fun provideBapDao(db: Plant2Database): BAPDao = db.bapDao()
    @Provides fun provideDailyRigidDao(db: Plant2Database): DailyRigidDao = db.dailyRigidDao()
    @Provides fun provideDailyArticDao(db: Plant2Database): DailyArticDao = db.dailyArticDao()
    @Provides fun provideBacklogDao(db: Plant2Database): BacklogDao = db.backlogDao()
    @Provides fun provideMidlifeDao(db: Plant2Database): MidlifeDao = db.midlifeDao()
    @Provides fun provideActivityDao(db: Plant2Database): ActivityDao = db.activityDao()
    @Provides fun provideMolDao(db: Plant2Database): MOLDao = db.molDao()
    @Provides fun provideBusDao(db: Plant2Database): BUSDao = db.busDao()
    @Provides fun provideInspectionPlanDao(db: Plant2Database): InspectionPlanDao = db.inspectionPlanDao()
    @Provides fun provideActivityLogDao(db: Plant2Database): ActivityLogDao = db.activityLogDao()
    @Provides fun providePhotoVaultDao(db: Plant2Database): PhotoVaultDao = db.photoVaultDao()
    @Provides fun provideWhatsAppGroupDao(db: Plant2Database): WhatsAppGroupDao = db.whatsAppGroupDao()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
        return Retrofit.Builder()
            .baseUrl("https://script.google.com/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideWebAppApi(retrofit: Retrofit): Plant2WebAppRetrofitApi =
        retrofit.create(Plant2WebAppRetrofitApi::class.java)
}
