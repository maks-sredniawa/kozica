package app.kozica.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kozica.R
import app.kozica.data.ThemeMode
import app.kozica.record.hasMotionSensor
import app.kozica.theme.Spacing
import app.kozica.ui.appViewModelExtras
import app.kozica.ui.common.DetailScaffold
import app.kozica.ui.common.LinkRow
import app.kozica.ui.common.LinkTarget
import app.kozica.ui.common.SectionHeader
import app.kozica.ui.common.SwitchRow
import app.kozica.ui.support.AboutSection
import app.kozica.ui.support.LanguageReportRow
import app.kozica.voice.VoiceAvailability
import app.kozica.voice.openVoiceInstall

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenLicences: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenBikes: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel =
        viewModel(factory = SettingsViewModel.Factory, extras = appViewModelExtras()),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    DetailScaffold(
        title = stringResource(R.string.settings_title),
        onBack = onBack,
        modifier = modifier,
    ) { contentModifier ->
        Column(modifier = contentModifier.verticalScroll(rememberScrollState())) {
            SectionHeader(stringResource(R.string.settings_appearance))

            FlowRow(modifier = Modifier.padding(horizontal = Spacing.base)) {
                for (mode in ThemeMode.entries) {
                    FilterChip(
                        selected = state.themeMode == mode,
                        onClick = { viewModel.setThemeMode(mode) },
                        label = { Text(stringResource(mode.labelRes())) },
                        modifier = Modifier.padding(end = Spacing.tight),
                    )
                }
            }

            SwitchRow(
                title = stringResource(R.string.settings_material_you),
                subtitle = stringResource(R.string.settings_material_you_hint),
                checked = state.materialYou,
                onChange = viewModel::setMaterialYou,
            )

            SectionHeader(stringResource(R.string.mode_cycling))
            SwitchRow(
                title = stringResource(R.string.settings_keep_screen_on),
                subtitle = stringResource(R.string.settings_keep_screen_on_hint),
                checked = state.keepScreenOn,
                onChange = viewModel::setKeepScreenOn,
            )
            VoiceRow(state, viewModel)
            SwitchRow(
                title = stringResource(R.string.settings_sharp_bends),
                subtitle = stringResource(R.string.settings_sharp_bends_hint),
                checked = state.sharpBends,
                onChange = viewModel::setSharpBends,
            )

            // Only where the sensor exists: elsewhere a paused recording resumes by hand (docs/phase-6.md § 3).
            if (remember { context.hasMotionSensor() }) {
                SectionHeader(stringResource(R.string.record_channel))
                SwitchRow(
                    title = stringResource(R.string.record_auto_resume),
                    subtitle = stringResource(R.string.record_auto_resume_hint),
                    checked = state.autoResume,
                    onChange = viewModel::setAutoResume,
                )
            }

            SectionHeader(stringResource(R.string.settings_data))
            LinkRow(stringResource(R.string.bikes_title), LinkTarget.Inside, onClick = onOpenBikes)
            LinkRow(stringResource(R.string.settings_backup), LinkTarget.Inside, onClick = onOpenBackup)

            SectionHeader(stringResource(R.string.settings_language))
            LanguageRow()
            LanguageReportRow()

            AboutSection(onOpenSupport, onOpenLicences)

            // The developer-only section. In a release build this composable is a no-op that
            // renders nothing — see `src/release/…/DebugSettings.kt`. It is a source-set seam
            // rather than an `if (BuildConfig.DEBUG)` because with `isMinifyEnabled = false` a
            // statically-false branch is still compiled into the AAB, and its strings are still
            // inside the translation gate. A hide is not a strip.
            DebugSettings()
        }
    }
}

@Composable
private fun VoiceRow(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
) {
    val context = LocalContext.current
    LifecycleResumeEffect(Unit) {
        viewModel.checkVoice()
        onPauseOrDispose {}
    }
    val unavailable = state.voice == VoiceAvailability.UNAVAILABLE
    SwitchRow(
        title = stringResource(R.string.settings_voice),
        subtitle =
            stringResource(
                if (unavailable) R.string.settings_voice_unavailable else R.string.settings_voice_hint,
            ),
        checked = state.voiceDirections,
        onChange = viewModel::setVoiceDirections,
    )
    if (unavailable) {
        OutlinedButton(
            onClick = { context.openVoiceInstall() },
            modifier = Modifier.padding(horizontal = Spacing.base),
        ) {
            Text(stringResource(R.string.settings_voice_install))
        }
    }
}

@Composable
private fun LanguageRow() {
    // Read on every composition rather than held in state: `setAppLanguage` recreates the Activity,
    // so this composable is rebuilt from scratch and the fresh read is always correct.
    val current = currentAppLanguage()
    FlowRow(modifier = Modifier.padding(horizontal = Spacing.base)) {
        FilterChip(
            selected = current == null,
            onClick = { setAppLanguage(null) },
            label = { Text(stringResource(R.string.settings_language_system)) },
            modifier = Modifier.padding(end = Spacing.tight),
        )
        for (language in AppLanguage.entries) {
            FilterChip(
                selected = current == language,
                onClick = { setAppLanguage(language) },
                label = { Text(language.endonym()) },
                modifier = Modifier.padding(end = Spacing.tight),
            )
        }
    }
}

// The locale rides on the text as a span, so TalkBack reads "Čeština" in a Czech voice while the app speaks English.
@Composable
private fun AppLanguage.endonym(): AnnotatedString {
    val label = stringResource(labelRes)
    return buildAnnotatedString { withStyle(SpanStyle(localeList = LocaleList(tag))) { append(label) } }
}

private fun ThemeMode.labelRes(): Int =
    when (this) {
        ThemeMode.SYSTEM -> R.string.settings_theme_system
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
    }
