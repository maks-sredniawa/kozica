package app.kozica.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoResumePreferenceTest {
    @Test
    fun `a phone that never touched the switch does not auto-resume`() =
        runTest {
            assertFalse(AppPreferences(MemoryPreferences()).autoResume.first())
        }

    @Test
    fun `a choice stored before the default changed is kept`() =
        runTest {
            val stored = MemoryPreferences(preferencesOf(booleanPreferencesKey("auto_resume") to true))
            assertTrue(AppPreferences(stored).autoResume.first())
        }

    @Test
    fun `turning the switch on sticks`() =
        runTest {
            val preferences = AppPreferences(MemoryPreferences())
            preferences.setAutoResume(true)
            assertTrue(preferences.autoResume.first())
        }
}

private class MemoryPreferences(
    initial: Preferences = emptyPreferences(),
) : DataStore<Preferences> {
    override val data = MutableStateFlow(initial)

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        transform(data.value).also { data.value = it }
}
