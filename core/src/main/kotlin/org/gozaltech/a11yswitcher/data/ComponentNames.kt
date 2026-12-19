package org.gozaltech.a11yswitcher.data

import android.content.ComponentName
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

public typealias Component =
    @Serializable(with = ComponentNameSerializer::class)
    ComponentName

public object ComponentNames {
    private const val SEPARATOR = ":"

    public fun decode(value: String?): List<ComponentName> =
        value
            .orEmpty()
            .split(SEPARATOR)
            .filter(String::isNotBlank)
            .mapNotNull(ComponentName::unflattenFromString)

    public fun encode(components: Collection<ComponentName>): String =
        components.distinct().joinToString(SEPARATOR, transform = ComponentName::flattenToString)
}

public object ComponentNameSerializer : KSerializer<ComponentName> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("ComponentName", PrimitiveKind.STRING)

    override fun serialize(
        encoder: Encoder,
        value: ComponentName,
    ): Unit = encoder.encodeString(value.flattenToString())

    override fun deserialize(decoder: Decoder): ComponentName =
        requireNotNull(ComponentName.unflattenFromString(decoder.decodeString()))
}
