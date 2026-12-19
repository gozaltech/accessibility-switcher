package org.gozaltech.a11yswitcher.a11y

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.view.accessibility.AccessibilityManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

public enum class ScreenReaderKind { KNOWN, DETECTED, NONE }

public data class A11yService(
    val component: ComponentName,
    val label: String,
    val kind: ScreenReaderKind,
) {
    val isScreenReader: Boolean get() = kind != ScreenReaderKind.NONE
}

public class ServiceCatalog
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        @param:SwitcherComponent private val self: ComponentName,
    ) {
        private val manager: AccessibilityManager get() = context.getSystemService(AccessibilityManager::class.java)

        public fun installed(): List<A11yService> =
            manager.installedAccessibilityServiceList
                .mapNotNull(::toService)
                .filter { it.component != self }
                .disambiguated()

        public fun installedIn(components: List<ComponentName>): List<A11yService> =
            installedByComponent().let { byComponent -> components.mapNotNull(byComponent::get) }

        public fun find(target: String): ComponentName? {
            val component = ComponentName.unflattenFromString(target)
            return installed()
                .filter { it.component == component || it.component.packageName == target }
                .sortedByDescending(A11yService::isScreenReader)
                .firstOrNull()
                ?.component
        }

        public fun running(): Set<ComponentName> =
            manager
                .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .mapNotNull { it.componentName() }
                .toSet()

        public fun labelsOf(components: List<ComponentName>): String =
            installedByComponent().let { byComponent ->
                components.joinToString {
                    byComponent[it]?.label
                        ?: it.packageName
                }
            }

        private fun installedByComponent(): Map<ComponentName, A11yService> =
            installed().associateBy(A11yService::component)

        private fun toService(info: AccessibilityServiceInfo): A11yService? =
            info.componentName()?.let { component ->
                A11yService(
                    component = component,
                    label = info.resolveInfo.loadLabel(context.packageManager).toString(),
                    kind = classify(info, component.packageName),
                )
            }

        private fun classify(
            info: AccessibilityServiceInfo,
            pkg: String,
        ): ScreenReaderKind =
            when {
                !info.canExploreByTouch() -> ScreenReaderKind.NONE
                KnownScreenReaders.contains(pkg) -> ScreenReaderKind.KNOWN
                info.speaks() -> ScreenReaderKind.DETECTED
                else -> ScreenReaderKind.NONE
            }

        private fun List<A11yService>.disambiguated(): List<A11yService> {
            val duplicates = groupingBy(A11yService::label).eachCount().filterValues { it > 1 }.keys
            return map { service ->
                if (service.label in duplicates) {
                    service.copy(label = "${service.label} (${service.component.packageName})")
                } else {
                    service
                }
            }
        }
    }

private fun AccessibilityServiceInfo.componentName(): ComponentName? =
    resolveInfo?.serviceInfo?.let { ComponentName(it.packageName, it.name) }

private fun AccessibilityServiceInfo.speaks(): Boolean =
    (feedbackType and AccessibilityServiceInfo.FEEDBACK_SPOKEN) != 0

private fun AccessibilityServiceInfo.canExploreByTouch(): Boolean =
    (capabilities and AccessibilityServiceInfo.CAPABILITY_CAN_REQUEST_TOUCH_EXPLORATION) != 0
