package org.gozaltech.a11yswitcher.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.ui.automation.AutomationRoute
import org.gozaltech.a11yswitcher.ui.behaviour.BehaviourRoute
import org.gozaltech.a11yswitcher.ui.diagnostics.DiagnosticsRoute
import org.gozaltech.a11yswitcher.ui.home.HomeRoute
import org.gozaltech.a11yswitcher.ui.services.ServicesRoute
import org.gozaltech.a11yswitcher.ui.setup.SetupRoute
import org.gozaltech.a11yswitcher.ui.speech.SpeechRoute

@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Home : Route

    @Serializable
    data object Setup : Route

    @Serializable
    data object Services : Route

    @Serializable
    data object Speech : Route

    @Serializable
    data object Behaviour : Route

    @Serializable
    data object Automation : Route

    @Serializable
    data object Diagnostics : Route
}

enum class Section(
    @field:StringRes val title: Int,
    @field:StringRes val summary: Int,
    val route: Route,
) {
    SETUP(R.string.section_setup, R.string.section_setup_summary, Route.Setup),
    SERVICES(R.string.section_services, R.string.section_services_summary, Route.Services),
    SPEECH(R.string.section_speech, R.string.section_speech_summary, Route.Speech),
    BEHAVIOUR(R.string.section_behaviour, R.string.section_behaviour_summary, Route.Behaviour),
    AUTOMATION(R.string.section_automation, R.string.section_automation_summary, Route.Automation),
    DIAGNOSTICS(R.string.section_diagnostics, R.string.section_diagnostics_summary, Route.Diagnostics),
}

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val backStack =
        rememberSerializable(
            serializer = NavBackStackSerializer(Route.serializer()),
        ) { NavBackStack<Route>(Route.Home) }
    val onBack: () -> Unit = { backStack.removeLastOrNull() }
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = onBack,
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        entryProvider =
            entryProvider {
                entry<Route.Home> { HomeRoute(onOpenSection = { section -> backStack.add(section.route) }) }
                entry<Route.Setup> { SetupRoute(onBack = onBack) }
                entry<Route.Services> { ServicesRoute(onBack = onBack) }
                entry<Route.Speech> { SpeechRoute(onBack = onBack) }
                entry<Route.Behaviour> { BehaviourRoute(onBack = onBack) }
                entry<Route.Automation> { AutomationRoute(onBack = onBack) }
                entry<Route.Diagnostics> { DiagnosticsRoute(onBack = onBack) }
            },
    )
}
