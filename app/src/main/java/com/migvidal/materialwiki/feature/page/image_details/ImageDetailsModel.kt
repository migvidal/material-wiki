package com.migvidal.materialwiki.feature.page.image_details

import com.migvidal.materialwiki.core.network.api.common_model.Page
import com.migvidal.materialwiki.core.network.api.common_model.Query
import com.migvidal.materialwiki.feature.page.common.PageModel
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Polymorphic
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.double
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
class ImageDetailsModel(
    val `continue`: Continue? = null,
    val query: Query<MetadataPage>,
) {
    @Serializable
    data class Continue(val `continue`: String)

    @Serializable
    data class MetadataPage(
        override val title: String,
        override val pageid: Int? = null,
        val imageinfo: List<ImageInfo>? = null,
    ) : Page {
        @Serializable
        data class ImageInfo(
            @SerialName("extmetadata") val extMetadata: Map<String, Metadata>
        ) {
            @Serializable
            data class Metadata(
                val source: String,
                val hidden: String? = null,
                @Polymorphic @Serializable(with = MetadataValueSerializer::class) val value: Any,
            )

            class MetadataValueSerializer : JsonContentPolymorphicSerializer<Any>(Any::class) {
                override fun selectDeserializer(element: JsonElement): KSerializer<out Any> {
                    if (element !is JsonPrimitive) throw SerializationException("Element is not Json primitive")
                    return when {
                        element.isString -> String.serializer()
                        element.booleanOrNull != null -> Boolean.serializer()
                        element.doubleOrNull != null -> Double.serializer()
                        else -> throw SerializationException("Unexpected Json primitive")
                    }
                }
            }
        }
    }
}