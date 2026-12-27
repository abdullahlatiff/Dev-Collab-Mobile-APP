// Tests which project files are accepted, and under which type.
package com.devcollab.app.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FilesTest {

    @Test
    fun projectFileType_usesTheServersNames() {
        assertEquals("application/zip", projectFileType("source.ZIP"))
        assertEquals("image/jpeg", projectFileType("photo.jpg"))
        // Android calls this application/vnd.rar, which the server refuses
        assertEquals("application/octet-stream", projectFileType("old.rar"))
        assertNull(projectFileType("report.docx"))
        assertNull(projectFileType("noextension"))
    }
}
