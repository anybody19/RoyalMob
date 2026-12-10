package com.royal.pokerclub.domain.repository

import com.royal.pokerclub.domain.model.Announcement

interface AnnouncementRepository {
    suspend fun getPublishedAnnouncements(): List<Announcement>
    suspend fun getAnnouncementsForAdmin(): List<Announcement>
    suspend fun saveAnnouncement(id: String?, title: String, content: String, published: Boolean)
    suspend fun deleteAnnouncement(id: String)
}