package com.example.demo.Service

import com.example.demo.Model.ExamAnnouncement
import org.springframework.stereotype.Service
import org.jsoup.Jsoup

@Service
class AnnouncementService {
    fun fetchAnnouncements(): List<ExamAnnouncement> {

        val announcements = mutableListOf<ExamAnnouncement>()
        val url = "https://www.nettekurs.com/osym-sinav-tarihleri"

        try {
            val doc = Jsoup.connect(url).get()

            //The container that holds all the information needed!
            val container = doc.selectFirst("div.sayaclar.bg-white")

            if (container != null) {
                var currentExamAnnouncement = ExamAnnouncement()
                var hasData: Boolean = false

                for (element in container.children()) {

                    if (element.hasAttr("itemprop") && element.attr("itemprop") == "mainEntity") {
                        hasData = true
                        var metaName = element.selectFirst("meta[itemprop=name]")?.attr("content") ?: ""
                        var dateValue = element.selectFirst("div[itemprop=acceptedAnswer] meta[itemprop=text]")?.attr("content")?.trim() ?: ""

                        //One time per an object
                        if (currentExamAnnouncement.examName == "Unknown Exam") {
                            currentExamAnnouncement.examName = metaName.substringBefore(" Sınav").trim()
                        }

                        if (metaName.contains("Başlangıç")) { //Başvuru Başlangıcı
                            currentExamAnnouncement.applyStartDate = dateValue
                        } else if (metaName.contains("Bitiş")) { //Başvuru bitişi
                            currentExamAnnouncement.applyEndDate = dateValue
                        } else if (metaName.contains("Geç")) { //Geç başvuru bitişi
                            currentExamAnnouncement.LateApplyDate = dateValue
                        } else if (metaName.contains("Sınav Tarihi")) {
                            currentExamAnnouncement.examDate = dateValue
                        } else if (metaName.contains("Sonuç")) {
                            currentExamAnnouncement.resultPublishDate = dateValue
                        }
                    } else if (element.tagName() == "script" || element.id().startsWith("sinavsayac")) {
                        if (hasData) {
                            announcements.add(currentExamAnnouncement)
                            currentExamAnnouncement = ExamAnnouncement()
                            hasData = false
                        }
                    }
                }

                if (hasData) {
                    announcements.add(currentExamAnnouncement)
                }
            }

        } catch (e : Exception) {
            println("An error has occurred while fetching announcements. Error Message: ${e.message}")
        }

        return announcements
    }
}