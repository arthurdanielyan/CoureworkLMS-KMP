package com.coursework.lms.data.books

import com.coursework.lms.data.books.downloader.downloadFileName
import kotlin.test.Test
import kotlin.test.assertEquals

class DownloadFileNameTest {

    @Test
    fun titleGetsTheExtension() {
        assertEquals("Clean Code.pdf", downloadFileName("Clean Code", "pdf"))
    }

    @Test
    fun charactersFileSystemsRejectAreReplaced() {
        assertEquals("C-C++- A-B -Draft-.pdf", downloadFileName("C/C++: A\\B \"Draft\"", "pdf"))
    }

    @Test
    fun nonLatinTitlesAreKept() {
        assertEquals("Հայկական գրականության ընտրանի 180.pdf", downloadFileName("Հայկական գրականության ընտրանի 180", "pdf"))
    }

    @Test
    fun extensionIsNotDoubled() {
        assertEquals("Notes.pdf", downloadFileName("Notes.pdf", "pdf"))
    }

    @Test
    fun longTitlesAreShortened() {
        val name = downloadFileName("x".repeat(300), "pdf")
        assertEquals(100 + ".pdf".length, name.length)
    }

    @Test
    fun blankTitleStillGivesAName() {
        assertEquals("book.pdf", downloadFileName("  ", "pdf"))
    }
}
