package com.royal.pokerclub.data.repository

import com.royal.pokerclub.data.SupabaseClientProvider
import com.royal.pokerclub.data.model.AnnouncementDto
import com.royal.pokerclub.data.model.AnnouncementWriteDto
import com.royal.pokerclub.domain.model.Announcement
import com.royal.pokerclub.domain.repository.AnnouncementRepository
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

class SupabaseAnnouncementRepository : AnnouncementRepository {
    private val client get() = SupabaseClientProvider.client

    override suspend fun getPublishedAnnouncements(): List<Announcement> = readAnnouncements(true)

    override suspend fun getAnnouncementsForAdmin(): List<Announcement> = readAnnouncements(null)

    override suspend fun saveAnnouncement(id: String?, title: String, content: String, published: Boolean) {
        val values = AnnouncementWriteDto(title.trim(), content.trim(), published)
        if (id == null) client.from("announcements").insert(values)
        else client.from("announcements").update(values) { filter { eq("id", id) } }
    }

    override suspend fun deleteAnnouncement(id: String) {
        client.from("announcements").delete { filter { eq("id", id) } }
    }

    private suspend fun readAnnouncements(publishedOnly: Boolean?): List<Announcement> {
        val records = client.from("announcements").select(columns = Columns.list("id", "title", "content", "created_at", "is_published")) {
            if (publishedOnly != null) filter { eq("is_published", publishedOnly) }
        }.decodeList<AnnouncementDto>()
        return records.sortedByDescending { it.createdAt }.map {
            Announcement(it.id, it.title, it.content, it.createdAt, false, it.isPublished)
        }
    }
}