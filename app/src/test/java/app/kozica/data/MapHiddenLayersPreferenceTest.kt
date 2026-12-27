package app.kozica.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class MapHiddenLayersPreferenceTest {
    @Test
    fun `a phone that never chose hides nothing`() =
        runTest {
            assertEquals(MapDetail.FULL.hidden, AppPreferences(LayersStore()).mapHiddenLayers.first())
        }

    @Test
    fun `a name this build does not know is ignored`() =
        runTest {
            val stored =
                LayersStore(
                    preferencesOf(
                        stringSetPreferencesKey("map_hidden_layers") to setOf("SNOW", "PEAKS"),
                    ),
                )
            assertEquals(setOf(MapLayer.PEAKS), AppPreferences(stored).mapHiddenLayers.first())
        }

    @Test
    fun `a switch turned on over a preset leaves the rest of it hidden`() =
        runTest {
            val preferences = AppPreferences(LayersStore())
            preferences.setMapHiddenLayers(MapDetail.PLAIN.hidden)
            preferences.setMapLayerShown(MapLayer.STOPS_AND_VIEWPOINTS, shown = true)
            assertEquals(MapDetail.PLAIN.hidden - MapLayer.STOPS_AND_VIEWPOINTS, preferences.mapHiddenLayers.first())
            preferences.setMapLayerShown(MapLayer.STOPS_AND_VIEWPOINTS, shown = false)
            assertEquals(MapDetail.PLAIN.hidden, preferences.mapHiddenLayers.first())
        }
}

private class LayersStore(
    initial: Preferences = emptyPreferences(),
) : DataStore<Preferences> {
    override val data = MutableStateFlow(initial)

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        transform(data.value).also { data.value = it }
}
