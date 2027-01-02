package com.steadyinthestorm.app.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class AttachmentProofTest {

    @Test
    fun detectsCommonAttachmentTypes() {
        assertEquals("pdf", AttachmentProcessor.detectKind("notes.PDF", "application/pdf"))
        assertEquals("docx", AttachmentProcessor.detectKind("plan.docx", ""))
        assertEquals("audio", AttachmentProcessor.detectKind("voice.m4a", "audio/mp4"))
        assertEquals("audio", AttachmentProcessor.detectKind("recording.ogg", "audio/ogg"))
        assertEquals("text", AttachmentProcessor.detectKind("journal.txt", "text/plain"))
        assertEquals("image", AttachmentProcessor.detectKind("shot.png", "image/png"))
        assertEquals("legacy_doc", AttachmentProcessor.detectKind("old.doc", "application/msword"))
    }

    @Test
    fun normalizesAndroidMimeTypes() {
        assertEquals("audio/mpeg", AttachmentProcessor.normalizeMime("audio/mpeg", "song.mp3"))
        assertEquals("audio/wav", AttachmentProcessor.normalizeMime("audio/x-wav", "song.wav"))
        assertEquals("image/jpeg", AttachmentProcessor.normalizeMime("image/jpg", "pic.jpg"))
        assertEquals("text/plain", AttachmentProcessor.normalizeMime("", "notes.md"))
    }

    @Test
    fun extractsDocxParagraphText() {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry("word/document.xml"))
            zip.write(
                """
                <w:document><w:body><w:p><w:r><w:t>First line here</w:t></w:r></w:p>
                <w:p><w:r><w:t>Second &amp; final line</w:t></w:r></w:p></w:body></w:document>
                """.trimIndent().toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()
        }
        val text = AttachmentProcessor.extractDocxText(out.toByteArray())
        assertTrue(text.contains("First line here"))
        assertTrue(text.contains("Second & final line"))
    }

    @Test
    fun extractsTextFromUncompressedPdfStream() {
        val pdf = """
            %PDF-1.4
            1 0 obj << /Type /Catalog >> endobj
            2 0 obj << /Length 40 >> stream
            BT /F1 12 Tf (Hello from PDF) Tj ET
            endstream endobj
            trailer << /Root 1 0 R >>
        """.trimIndent().toByteArray(Charsets.ISO_8859_1)
        val text = AttachmentProcessor.extractPdfText(pdf)
        assertTrue("Expected PDF text, got '$text'", text.contains("Hello from PDF"))
    }
}
