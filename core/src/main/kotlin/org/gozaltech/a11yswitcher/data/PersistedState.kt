package org.gozaltech.a11yswitcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.dataStoreFile
import androidx.datastore.migrations.SharedPreferencesMigration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

public class PersistedState<T>(
    private val store: DataStore<T>,
    private val scope: CoroutineScope,
) {
    public val flow: StateFlow<T>
        field = MutableStateFlow(runBlocking { store.data.first() })

    public val value: T get() = flow.value

    public fun update(transform: (T) -> T) {
        flow.update(transform)
        scope.launch { store.updateData { flow.value } }
    }

    public class Factory(
        private val context: Context,
        private val scope: CoroutineScope,
        private val legacyPreferences: String,
    ) {
        public fun <T> create(
            name: String,
            serializer: KSerializer<T>,
            default: T,
            fromLegacy: ((String) -> T?)? = null,
        ): PersistedState<T> {
            val json = JsonSerializer(serializer, default)
            val migration =
                SharedPreferencesMigration<T>(context, legacyPreferences, setOf(name)) { legacy, current ->
                    legacy.getString(name)?.let(fromLegacy ?: json::decode) ?: current
                }
            val store =
                DataStoreFactory.create(json, migrations = listOf(migration), scope = scope) {
                    context.dataStoreFile("$name.json")
                }
            return PersistedState(store, scope)
        }
    }

    private class JsonSerializer<T>(
        private val serializer: KSerializer<T>,
        override val defaultValue: T,
    ) : Serializer<T> {
        fun decode(text: String): T? =
            try {
                json.decodeFromString(serializer, text)
            } catch (_: SerializationException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }

        override suspend fun readFrom(input: InputStream): T =
            decode(input.readBytes().decodeToString()) ?: defaultValue

        override suspend fun writeTo(
            t: T,
            output: OutputStream,
        ) = output.write(json.encodeToString(serializer, t).encodeToByteArray())
    }

    private companion object {
        val json =
            Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            }
    }
}
