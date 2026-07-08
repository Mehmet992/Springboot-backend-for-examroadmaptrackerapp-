package com.example.demo.Model

import java.time.LocalDate

data class ExamAnnouncement (
    var examName: String = "Unknown Exam",
    var examDate: String? = null,
    var applyStartDate: String? = null,
    var applyEndDate: String? = null,
    var LateApplyDate: String? = null,
    var resultPublishDate: String? = null
)