package com.migvidal.materialwiki.feature.page.image_details

import io.ktor.http.Url
import kotlinx.datetime.LocalDate
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Polymorphic
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.SealedClassSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.internal.AbstractPolymorphicSerializer
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import java.io.Serial
import kotlin.time.Instant

@Serializable
data class MagnusToolsImageDetailsModel(
    val response: Response
) {
    @Serializable
    data class Response(
        val version: String,
        val file: File,
        val meta: Meta,
        val description: Description,
        val categories: Categories,
        val licenses: Licenses,
        val versions: Versions,
    ) {
        @Serializable
        data class File(
            val name: String,
            val title: String,
            val urls: Urls,
            val size: Int,
            val width: Int,
            val height: Int,
            val uploader: String,
            @SerialName("upload_date") val uploadDate: Instant,
            val sha1: String,
            val date: String,
            val author: String,
            val source: String,
        ) {
            @Serializable
            data class Urls(
                val file: Url,
                val description: Description,
                val thumbnail: Url,
            ) {
                @Serializable
                data class Description(val value: String)
            }
        }

        @Serializable
        data class Meta(val item: List<Item>) {
            @Serializable
            data class Item(val name: String, val value: String)
        }

        @Serializable
        data class Description(
            val language: List<Language>
        ) {
            @Serializable
            data class Language(
                val code: String,
                val name: String? = null,
                val value: String,
            )
        }

        @Serializable
        data class Categories(val category: List<String>)

        @Serializable
        data class Licenses(val selfmade: Int? = null, val license: List<License>) {

            @Serializable(with = LicenseSerializer::class)
            sealed interface License {
                val name: String
            }

            @Serializable
            data class BasicLicense(override val name: String) : License

            @Serializable
            data class LicenseWithFullText(
                override val name: String,
                @SerialName("full_name") val fullName: String,
                @SerialName("attach_full_license_text") val attachFullLicenseText: String,
                @SerialName("attribute_author") val attributeAuthor: String,
                @SerialName("keep_under_same_license") val keepUnderSameLicense: String,
                @SerialName("keep_under_similar_license") val keepUnderSimilarLicense: String,
                @SerialName("license_logo_url") val licenseLogoUrl: String,
                @SerialName("license_info_url") val licenseInfoUrl: String,
                @SerialName("license_text_url") val licenseTextUrl: String,
            ) : License

            object LicenseSerializer : JsonContentPolymorphicSerializer<License>(License::class) {
                override fun selectDeserializer(element: JsonElement) =
                    when {
                        "full_name" in element.jsonObject -> LicenseWithFullText.serializer()
                        else -> BasicLicense.serializer()
                    }

            }
        }

        @Serializable
        data class Versions(
            val version: List<Version>
        ) {
            @Serializable
            data class Version(
                val timestamp: Instant,
                val user: String,
                val size: Int,
                val width: Int,
                val height: Int,
                val thumburl: Url,
                val thumbwidth: Int,
                val thumbheight: Int,
                val responsiveUrls: String,
                val thumbattribs: String,
                val descriptionurl: Url,
                val descriptionshorturl: Url,
                val sha1: String,
            )
        }
    }
}