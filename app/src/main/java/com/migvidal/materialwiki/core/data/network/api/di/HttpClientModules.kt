package com.migvidal.materialwiki.core.data.network.api.di

import android.content.Context
import com.migvidal.materialwiki.core.system.USER_AGENT_KEY
import com.migvidal.materialwiki.core.di.ContextModule
import com.migvidal.materialwiki.core.system.getUserAgent
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.URLProtocol
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.appendAll
import kotlinx.serialization.json.Json
import javax.inject.Named
import javax.inject.Singleton

const val WIKIPEDIA_CLIENT = "wikipedia"
const val MAGNUS_TOOLS_WIKI_COMMONS_CLIENT = "magnusToolsWikiCommons"
val commonSegments = listOf("w", "api.php")
val commonParameters = mapOf("action" to "query", "format" to "json", "formatversion" to "2")


@Module(includes = [ContextModule::class, JsonModule::class])
@InstallIn(SingletonComponent::class)
object WikipediaHttpClientModule {
    @Provides
    @Singleton
    @Named(WIKIPEDIA_CLIENT)
    fun provides(context: Context, json: Json): HttpClient {
        return createHttpClient(
            json = json,
            context = context,
            host = "en.wikipedia.org",
            pathSegments = commonSegments,
            parameters = commonParameters,
        )
    }
}

@Module(includes = [ContextModule::class, JsonModule::class])
@InstallIn(SingletonComponent::class)
object MagnusToolsWikiCommonsHttpClientModule {
    val parameters = mapOf("versions" to "1", "meta" to "1", "format" to "json")

    @Provides
    @Singleton
    @Named(MAGNUS_TOOLS_WIKI_COMMONS_CLIENT)
    fun provides(context: Context, json: Json) = createHttpClient(
        json = json,
        context = context,
        host = "magnustools.toolforge.org",
        pathSegments = emptyList(),
        parameters =  parameters,
    )
}


private fun createHttpClient(
    json: Json,
    context: Context,
    host: String,
    pathSegments: List<String> = emptyList(),
    parameters: Map<String, String> = emptyMap(),
) = HttpClient(engine = OkHttp.create()) {
    install(ContentNegotiation) {
        json(json = json)
    }
    defaultRequest {
        url {
            protocol = URLProtocol.HTTPS
            this.host = host
            this.pathSegments = pathSegments
            this.parameters.appendAll(parameters)
        }
        headers {
            append(USER_AGENT_KEY, getUserAgent(context))
        }
    }
}
