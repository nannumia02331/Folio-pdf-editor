package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pdf_documents")
data class PdfDocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val filePath: String,
    val pageCount: Int,
    val fileSizeBytes: Long,
    val isFavorite: Boolean = false,
    val isLocked: Boolean = false,
    val isSample: Boolean = false,
    val thumbnailPath: String? = null,
    val annotationsJson: String = "{}",
    val bookmarksJson: String = "[]",
    val lastOpenedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_signatures")
data class SavedSignatureEntity(
    @PrimaryKey val id: String,
    val label: String,
    val strokesJson: String = "[]",
    val typedText: String = "",
    val isTyped: Boolean = false,
    val colorArgb: Long = 0xFF161D29L,
    val createdAt: Long = System.currentTimeMillis()
)
