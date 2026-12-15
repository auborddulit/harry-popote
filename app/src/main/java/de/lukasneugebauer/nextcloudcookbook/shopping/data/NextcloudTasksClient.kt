package de.lukasneugebauer.nextcloudcookbook.shopping.data

import android.util.Xml
import com.haroldadmin.cnradapter.NetworkResponse
import de.lukasneugebauer.nextcloudcookbook.core.data.PreferencesManager
import de.lukasneugebauer.nextcloudcookbook.core.data.api.NcCookbookApiProvider
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.NcAccount
import de.lukasneugebauer.nextcloudcookbook.core.util.IoDispatcher
import de.lukasneugebauer.nextcloudcookbook.core.util.OkHttpClientProvider
import de.lukasneugebauer.nextcloudcookbook.core.util.addSuffix
import de.lukasneugebauer.nextcloudcookbook.shopping.domain.ShoppingItem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.xmlpull.v1.XmlPullParser
import java.io.IOException
import java.io.StringReader
import java.nio.charset.StandardCharsets.UTF_8
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** A list of tasks of Nextcloud Tasks (a CalDAV calendar that holds tasks). */
data class TaskList(
    val url: String,
    val name: String,
)

/**
 * Sends the shopping list to Nextcloud Tasks, with the account already used for the recipes.
 *
 * Tasks are kept by Nextcloud as calendars (CalDAV) holding "VTODO" entries, the open standard
 * for tasks: the same lists show up in Nextcloud Tasks on the web and in apps such as
 * tasks.org or jtx Board through DAVx⁵.
 */
@Singleton
class NextcloudTasksClient
    @Inject
    constructor(
        private val clientProvider: OkHttpClientProvider,
        private val preferencesManager: PreferencesManager,
        private val apiProvider: NcCookbookApiProvider,
        @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    ) {
        /** The address of Nextcloud Tasks on the web, to open it after sending. */
        suspend fun webAppUrl(): String = account().url.addSuffix("/") + "apps/tasks/"

        /** The lists that can hold tasks, in the order Nextcloud gives them. */
        @Throws(IOException::class)
        suspend fun getTaskLists(): List<TaskList> =
            withContext(ioDispatcher) {
                val account = account()
                val home = calendarsHome(account)
                val request =
                    Request
                        .Builder()
                        .url(home)
                        .header("Authorization", credentials(account))
                        .header("Depth", "1")
                        .method("PROPFIND", PROPFIND_BODY.toRequestBody(XML))
                        .build()
                clientProvider.getCurrentClient().newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IOException("PROPFIND ${response.code}")
                    parseTaskLists(response.body?.string().orEmpty(), home)
                }
            }

        /** Creates a new list of tasks called [name]. */
        @Throws(IOException::class)
        suspend fun createTaskList(name: String): TaskList =
            withContext(ioDispatcher) {
                val account = account()
                val url =
                    calendarsHome(account)
                        .newBuilder()
                        .addPathSegment("sudo-sandwich-${UUID.randomUUID().toString().take(8)}")
                        .addPathSegment("")
                        .build()
                val request =
                    Request
                        .Builder()
                        .url(url)
                        .header("Authorization", credentials(account))
                        .method("MKCOL", mkcolBody(name).toRequestBody(XML))
                        .build()
                clientProvider.getCurrentClient().newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IOException("MKCOL ${response.code}")
                }
                TaskList(url = url.toString(), name = name)
            }

        /** Adds one task per line of the shopping list to [list]. */
        @Throws(IOException::class)
        suspend fun addTasks(
            list: TaskList,
            items: List<ShoppingItem>,
        ) = withContext(ioDispatcher) {
            val account = account()
            val listUrl = list.url.addSuffix("/").toHttpUrl()
            val now = ZonedDateTime.now(ZoneOffset.UTC).format(ICS_DATE)
            items.forEach { item ->
                val uid = UUID.randomUUID().toString()
                val request =
                    Request
                        .Builder()
                        .url(listUrl.newBuilder().addPathSegment("$uid.ics").build())
                        .header("Authorization", credentials(account))
                        .header("If-None-Match", "*")
                        .put(taskIcs(uid, now, item).toRequestBody(CALENDAR))
                        .build()
                clientProvider.getCurrentClient().newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IOException("PUT ${response.code}")
                }
            }
        }

        private suspend fun account(): NcAccount = preferencesManager.preferencesFlow.first().ncAccount

        private fun credentials(account: NcAccount): String = Credentials.basic(account.username, account.token, UTF_8)

        /** The folder of the user's calendars; the user id can differ from the login name. */
        private suspend fun calendarsHome(account: NcAccount): HttpUrl {
            val userId =
                when (val response = apiProvider.getApi()?.getCurrentUser()) {
                    is NetworkResponse.Success -> response.body.ocs.data.id
                    else -> account.username
                }
            return account.url
                .addSuffix("/")
                .toHttpUrl()
                .newBuilder()
                .addPathSegments("remote.php/dav/calendars")
                .addPathSegment(userId)
                .addPathSegment("")
                .build()
        }

        private fun parseTaskLists(
            xml: String,
            home: HttpUrl,
        ): List<TaskList> {
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            parser.setInput(StringReader(xml))

            val lists = mutableListOf<TaskList>()
            var href = ""
            var name = ""
            var isCalendar = false
            var holdsTasks = false
            var text = StringBuilder()

            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                when (parser.eventType) {
                    XmlPullParser.START_TAG -> {
                        text = StringBuilder()
                        when {
                            parser.name == "response" && parser.namespace == DAV -> {
                                href = ""
                                name = ""
                                isCalendar = false
                                holdsTasks = false
                            }
                            parser.name == "calendar" && parser.namespace == CALDAV -> isCalendar = true
                            parser.name == "comp" && parser.namespace == CALDAV ->
                                if (parser.getAttributeValue(null, "name") == "VTODO") holdsTasks = true
                        }
                    }
                    XmlPullParser.TEXT -> text.append(parser.text)
                    XmlPullParser.END_TAG ->
                        when {
                            parser.name == "href" && parser.namespace == DAV -> href = text.toString().trim()
                            parser.name == "displayname" && parser.namespace == DAV -> name = text.toString().trim()
                            parser.name == "response" && parser.namespace == DAV ->
                                // Lists made by other apps (Deck boards...) cannot take new tasks.
                                if (isCalendar && holdsTasks && href.isNotEmpty() && !href.contains("app-generated--")) {
                                    val url = home.resolve(href) ?: continue
                                    lists +=
                                        TaskList(url = url.toString(), name = name.ifEmpty { url.pathSegments.last { it.isNotEmpty() } })
                                }
                        }
                }
            }
            return lists
        }

        private fun mkcolBody(name: String): String =
            """<?xml version="1.0" encoding="utf-8"?>
            |<d:mkcol xmlns:d="DAV:" xmlns:c="urn:ietf:params:xml:ns:caldav">
            |  <d:set>
            |    <d:prop>
            |      <d:resourcetype><d:collection/><c:calendar/></d:resourcetype>
            |      <d:displayname>${xmlEscape(name)}</d:displayname>
            |      <c:supported-calendar-component-set><c:comp name="VTODO"/></c:supported-calendar-component-set>
            |    </d:prop>
            |  </d:set>
            |</d:mkcol>
            """.trimMargin()

        private fun taskIcs(
            uid: String,
            now: String,
            item: ShoppingItem,
        ): String =
            listOf(
                "BEGIN:VCALENDAR",
                "VERSION:2.0",
                "PRODID:-//Sudo Sandwich//Shopping list//EN",
                "BEGIN:VTODO",
                "UID:$uid",
                "DTSTAMP:$now",
                "CREATED:$now",
                "SUMMARY:${icsEscape(item.text)}",
                "DESCRIPTION:${icsEscape(item.detail)}",
                "STATUS:NEEDS-ACTION",
                "END:VTODO",
                "END:VCALENDAR",
            ).joinToString(separator = "\r\n", postfix = "\r\n") { fold(it) }

        private fun xmlEscape(text: String): String =
            text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")

        private fun icsEscape(text: String): String =
            text
                .replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace(",", "\\,")
                .replace("\n", "\\n")

        /** Long lines are cut and continued after a space, as the standard asks. */
        private fun fold(line: String): String {
            if (line.length <= FOLD_LENGTH) return line
            return line.chunked(FOLD_LENGTH).joinToString(separator = "\r\n ")
        }

        private companion object {
            const val DAV = "DAV:"
            const val CALDAV = "urn:ietf:params:xml:ns:caldav"

            // Characters, not bytes: short enough for accented letters too.
            const val FOLD_LENGTH = 36
            val XML = "application/xml; charset=utf-8".toMediaType()
            val CALENDAR = "text/calendar; charset=utf-8".toMediaType()
            val ICS_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")
            val PROPFIND_BODY =
                """<?xml version="1.0" encoding="utf-8"?>
                |<d:propfind xmlns:d="DAV:" xmlns:c="urn:ietf:params:xml:ns:caldav">
                |  <d:prop>
                |    <d:resourcetype/>
                |    <d:displayname/>
                |    <c:supported-calendar-component-set/>
                |  </d:prop>
                |</d:propfind>
                """.trimMargin()
        }
    }
