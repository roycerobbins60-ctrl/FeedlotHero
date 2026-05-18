package com.feedlothero.feedlot.di

import com.feedlothero.feedlot.db.*
import app.cash.sqldelight.db.SqlDriver
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.auth.Auth
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

fun initKoin(platformModules: List<Module> = emptyList(), appDeclaration: KoinAppDeclaration = {}) =
    startKoin {
        appDeclaration()
        modules(commonModule + platformModules)
    }

val commonModule = module {
    // Singletons
    single {
        val driver = get<SqlDriver>()
        FeedlotHeroDatabase(
            driver = driver,
            customerAdapter = Customer.Adapter(
                idAdapter = ColumnAdapters.identityLongAdapter
            ),
            daily_feed_planAdapter = Daily_feed_plan.Adapter(
                idAdapter = ColumnAdapters.identityLongAdapter,
                penIdAdapter = ColumnAdapters.identityLongAdapter,
                rationIdAdapter = ColumnAdapters.identityLongAdapter
            ),
            ingredientAdapter = Ingredient.Adapter(
                idAdapter = ColumnAdapters.identityLongAdapter,
                activeAdapter = ColumnAdapters.booleanAdapter
            ),
            load_mixAdapter = Load_mix.Adapter(
                idAdapter = ColumnAdapters.identityLongAdapter,
                rationIdAdapter = ColumnAdapters.identityLongAdapter,
                penIdsAdapter = ColumnAdapters.longListAdapter
            ),
            load_mix_ingredientAdapter = Load_mix_ingredient.Adapter(
                loadMixIdAdapter = ColumnAdapters.identityLongAdapter,
                ingredientIdAdapter = ColumnAdapters.identityLongAdapter
            ),
            lotAdapter = Lot.Adapter(
                idAdapter = ColumnAdapters.identityLongAdapter,
                customerIdAdapter = ColumnAdapters.identityLongAdapter
            ),
            penAdapter = Pen.Adapter(
                idAdapter = ColumnAdapters.identityLongAdapter
            ),
            pen_feeding_recordAdapter = Pen_feeding_record.Adapter(
                idAdapter = ColumnAdapters.identityLongAdapter,
                penIdAdapter = ColumnAdapters.identityLongAdapter,
                rationIdAdapter = ColumnAdapters.identityLongAdapter
            ),
            rationAdapter = Ration.Adapter(
                idAdapter = ColumnAdapters.identityLongAdapter,
                ingredientsAdapter = ColumnAdapters.rationIngredientsAdapter,
                mixOrderAdapter = ColumnAdapters.longListAdapter
            ),
            sync_queueAdapter = Sync_queue.Adapter(
                idAdapter = ColumnAdapters.identityLongAdapter,
                createdAtAdapter = ColumnAdapters.identityLongAdapter
            ),
            treatmentAdapter = Treatment.Adapter(
                idAdapter = ColumnAdapters.identityLongAdapter,
                lotIdAdapter = ColumnAdapters.identityLongAdapter,
                supplyIdAdapter = ColumnAdapters.identityLongAdapter
            ),
            vet_supplyAdapter = Vet_supply.Adapter(
                idAdapter = ColumnAdapters.identityLongAdapter,
                activeAdapter = ColumnAdapters.booleanAdapter
            )
        )
    }
    
    // Repositories
    single {
        createSupabaseClient(
            supabaseUrl = "https://your-project.supabase.co",
            supabaseKey = "your-anon-key"
        ) {
            install(Postgrest)
            install(Realtime)
            install(Auth)
        }
    }
    
    // Repositories & Sync
    single { com.feedlothero.feedlot.data.SyncManager(get(), get()) }
    single<com.feedlothero.feedlot.domain.FeedlotRepository> {
        com.feedlothero.feedlot.data.SqlDelightFeedlotRepository(get())
    }
}
