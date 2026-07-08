package com.example.demo.Controller

import com.example.demo.Model.ExamAnnouncement
import com.example.demo.Service.AnnouncementService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/announcements")
class announcementController (private val announcementService: AnnouncementService) {

    @GetMapping
    fun getAnnouncements(): List<ExamAnnouncement> {
            return announcementService.fetchAnnouncements()
    }
}