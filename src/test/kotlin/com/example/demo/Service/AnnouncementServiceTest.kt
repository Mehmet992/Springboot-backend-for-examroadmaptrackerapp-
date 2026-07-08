package com.example.demo.Service

import com.example.demo.Model.ExamAnnouncement
import org.jsoup.Jsoup
import org.jsoup.Connection
import org.jsoup.nodes.Document
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.DisplayName
import org.mockito.Mockito
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mockStatic
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.assertFalse

@DisplayName("AnnouncementService Tests (offline)")
class AnnouncementServiceTest {

    private lateinit var announcementService: AnnouncementService
    private val url = "https://www.nettekurs.com/osym-sinav-tarihleri"

    @BeforeEach
    fun setUp() {
        announcementService = AnnouncementService()
    }

    @Test
    @DisplayName("Returns empty list when container not found (offline)")
    fun testFetchAnnouncementsWhenContainerNotFound_offline() {
        val html = "<html><head></head><body><div id='other'>no container</div></body></html>"
        val doc: Document = Jsoup.parse(html)

        mockStatic(Jsoup::class.java).use { mockedJsoup ->
            val conn = mock(Connection::class.java)
            mockedJsoup.`when`<Connection> { Jsoup.connect(url) }.thenReturn(conn)
            `when`(conn.get()).thenReturn(doc)

            val result = announcementService.fetchAnnouncements()

            assertNotNull(result)
            assertTrue(result.isEmpty(), "Expected empty list when container not found")
        }
    }

    @Test
    @DisplayName("Parses announcement correctly from mocked HTML")
    fun testFetchAnnouncementsParsesMockHtml() {
        val html = """
            <div class="sayaclar bg-white">
                <div itemprop="mainEntity">
                    <meta itemprop="name" content="KPSS Sınav Tarihi" />
                    <div itemprop="acceptedAnswer">
                        <meta itemprop="text" content="2026-12-15" />
                    </div>
                </div>
                <script id="sinavsayac1"></script>
            </div>
        """.trimIndent()

        val doc: Document = Jsoup.parse(html)

        mockStatic(Jsoup::class.java).use { mockedJsoup ->
            val conn = mock(Connection::class.java)
            mockedJsoup.`when`<Connection> { Jsoup.connect(url) }.thenReturn(conn)
            `when`(conn.get()).thenReturn(doc)

            val result = announcementService.fetchAnnouncements()

            assertNotNull(result)
            assertEquals(1, result.size)
            val ann = result[0]
            assertEquals("KPSS", ann.examName)
            assertEquals("2026-12-15", ann.examDate)
        }
    }

    @Test
    @DisplayName("ExamAnnouncement default values and setters")
    fun testExamAnnouncementDefaultsAndSetters() {
        val announcement = ExamAnnouncement()
        assertEquals("Unknown Exam", announcement.examName)
        assertEquals(null, announcement.examDate)

        announcement.examName = "YDS"
        announcement.examDate = "2026-11-20"
        assertEquals("YDS", announcement.examName)
        assertEquals("2026-11-20", announcement.examDate)
    }
}
