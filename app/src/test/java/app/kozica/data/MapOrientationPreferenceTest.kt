package app.kozica.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class MapOrientationPreferenceTest {
    @Test
    fun `a phone that never chose keeps north up`() =
        runTest {
            assertEquals(MapOrientation.NORTH_UP, AppPreferences(MemoryStore()).mapOrientation.first())
        }

    @Test
    fun `a name this build does not know reads as north up`() =
        runTest {
            val stored = MemoryStore(preferencesOf(stringPreferencesKey("map_orientation") to "HEADING_UP"))
            assertEquals(MapOrientation.NORTH_UP, AppPreferences(stored).mapOrientation.first())
        }

    @Test
    fun `choosing course-up sticks`() =
        runTest {
            val preferences = AppPreferences(MemoryStore())
            preferences.setMapOrientation(MapOrientation.COURSE_UP)
            assertEquals(MapOrientation.COURSE_UP, preferences.mapOrientation.first())
        }
}

private class MemoryStore(
    initial: Preferences = emptyPreferences(),
) : DataStore<Preferences> {
    override val data = MutableStateFlow(initial)

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        transform(data.value).also { data.value = it }
}
