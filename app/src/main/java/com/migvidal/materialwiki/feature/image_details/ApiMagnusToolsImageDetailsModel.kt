package com.migvidal.materialwiki.feature.image_details

import io.ktor.http.Url
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlin.time.Instant

@Serializable
data class ApiMagnusToolsImageDetailsModel(
    val response: ApiResponse
) {
    @Serializable
    data class ApiResponse(
        val version: String,
        val file: ApiFile,
        val meta: ApiMeta,
        val description: ApiDescription,
        val categories: ApiCategories,
        val licenses: ApiLicenses,
        val versions: ApiVersions,
    ) {
        @Serializable
        data class ApiFile(
            val name: String,
            val title: String,
            val urls: ApiUrls,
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
            data class ApiUrls(
                val file: Url,
                val description: Description,
                val thumbnail: Url,
            ) {
                @Serializable
                data class Description(val value: String)
            }
        }

        @Serializable
        data class ApiMeta(val item: List<ApiItem>) {
            @Serializable
            data class ApiItem(val name: String, val value: String)
        }

        @Serializable
        data class ApiDescription(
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
        data class ApiCategories(val category: List<String>)

        @Serializable
        data class ApiLicenses(val selfmade: Int? = null, val license: List<ApiLicense>) {

            @Serializable(with = ApiLicenseSerializer::class)
            sealed interface ApiLicense {
                val name: String
            }

            @Serializable
            data class BasicApiLicense(override val name: String) : ApiLicense

            @Serializable
            data class ApiLicenseWithFullText(
                override val name: String,
                @SerialName("full_name") val fullName: String,
                @SerialName("attach_full_license_text") val attachFullLicenseText: String,
                @SerialName("attribute_author") val attributeAuthor: String,
                @SerialName("keep_under_same_license") val keepUnderSameLicense: String,
                @SerialName("keep_under_similar_license") val keepUnderSimilarLicense: String,
                @SerialName("license_logo_url") val licenseLogoUrl: String,
                @SerialName("license_info_url") val licenseInfoUrl: String,
                @SerialName("license_text_url") val licenseTextUrl: String,
            ) : ApiLicense

            object ApiLicenseSerializer : JsonContentPolymorphicSerializer<ApiLicense>(ApiLicense::class) {
                override fun selectDeserializer(element: JsonElement) =
                    when {
                        "full_name" in element.jsonObject -> ApiLicenseWithFullText.serializer()
                        else -> BasicApiLicense.serializer()
                    }

            }
        }

        @Serializable
        data class ApiVersions(
            val version: List<ApiVersion>
        ) {
            @Serializable
            data class ApiVersion(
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