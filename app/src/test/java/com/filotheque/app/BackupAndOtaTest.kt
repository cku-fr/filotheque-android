package com.filotheque.app

import com.filotheque.app.data.backup.BackupManager
import com.filotheque.app.data.local.dao.ProjectDao
import com.filotheque.app.data.local.dao.ThreadDao
import com.filotheque.app.data.update.OtaUpdater
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

class BackupAndOtaTest {

    private fun createBackupManager(): BackupManager {
        val threadDao = Proxy.newProxyInstance(
            ThreadDao::class.java.classLoader,
            arrayOf(ThreadDao::class.java)
        ) { _, method, _ ->
            throw UnsupportedOperationException("Unexpected call: ${method.name}")
        } as ThreadDao

        val projectDao = Proxy.newProxyInstance(
            ProjectDao::class.java.classLoader,
            arrayOf(ProjectDao::class.java)
        ) { _, method, _ ->
            throw UnsupportedOperationException("Unexpected call: ${method.name}")
        } as ProjectDao

        return BackupManager(threadDao = threadDao, projectDao = projectDao)
    }

    @Test
    fun isNewerVersion_detectsMajorMinorPatchAndLengthDifferences() {
        assertTrue(OtaUpdater.isNewerVersion("2.0.0", "1.9.9"))
        assertTrue(OtaUpdater.isNewerVersion("1.2.0", "1.1.8"))
        assertTrue(OtaUpdater.isNewerVersion("1.1.9", "1.1.8"))
        assertTrue(OtaUpdater.isNewerVersion("1.2", "1.1.9"))
        assertTrue(OtaUpdater.isNewerVersion("1.1.8.1", "1.1.8"))

        assertFalse(OtaUpdater.isNewerVersion("1.1.8", "1.1.8"))
        assertFalse(OtaUpdater.isNewerVersion("1.1", "1.1.0"))
        assertFalse(OtaUpdater.isNewerVersion("1.1.7", "1.1.8"))
        assertFalse(OtaUpdater.isNewerVersion("0.9.9", "1.0.0"))
    }

    @Test
    fun parseAndValidate_acceptsValidPayload() {
        val manager = createBackupManager()
        val raw = """
            {
              "schemaVersion": 1,
              "exportedAt": 1700000000000,
              "threads": [
                {
                  "brandId": "DMC",
                  "brandName": "DMC",
                  "code": "310",
                  "name": "Black",
                  "hexColor": "#000000",
                  "colorFamily": "Noir/Gris",
                  "quantity": 3,
                  "isOnShoppingList": false,
                  "note": "Boîte A",
                  "isGlitter": false,
                  "gradientColors": ""
                }
              ],
              "projects": [
                {
                  "name": "Épi Pastel",
                  "patternSource": "BraceletBook #1",
                  "status": "TODO",
                  "note": "",
                  "threadRefs": [
                    { "brandId": "DMC", "code": "310" }
                  ]
                }
              ]
            }
        """.trimIndent()

        val payload = manager.parseAndValidate(raw)
        assertEquals(1, payload.schemaVersion)
        assertEquals(1, payload.threads.size)
        assertEquals("310", payload.threads[0].code)
        assertEquals(3, payload.threads[0].quantity)
        assertEquals(1, payload.projects.size)
        assertEquals("Épi Pastel", payload.projects[0].name)
    }

    @Test
    fun parseAndValidate_supportsMissingOptionalFieldsForBackwardCompatibility() {
        val manager = createBackupManager()
        val raw = """
            {
              "schemaVersion": 1,
              "threads": [
                {
                  "brandId": "DMC",
                  "brandName": "DMC",
                  "code": "666",
                  "name": "Bright Red",
                  "hexColor": "#E31D42",
                  "colorFamily": "Rouge",
                  "quantity": 2,
                  "isOnShoppingList": true,
                  "note": ""
                }
              ],
              "projects": []
            }
        """.trimIndent()

        val payload = manager.parseAndValidate(raw)
        assertEquals(1, payload.threads.size)
        assertFalse(payload.threads[0].isGlitter)
        assertEquals("", payload.threads[0].gradientColors)
    }

    @Test(expected = IllegalArgumentException::class)
    fun parseAndValidate_rejectsNewerSchemaVersion() {
        val manager = createBackupManager()
        val raw = """
            {
              "schemaVersion": 99,
              "threads": [],
              "projects": []
            }
        """.trimIndent()

        manager.parseAndValidate(raw)
    }

    @Test(expected = IllegalArgumentException::class)
    fun parseAndValidate_rejectsInvalidSchemaVersionZero() {
        val manager = createBackupManager()
        val raw = """
            {
              "schemaVersion": 0,
              "threads": [],
              "projects": []
            }
        """.trimIndent()

        manager.parseAndValidate(raw)
    }

    @Test(expected = SerializationException::class)
    fun parseAndValidate_rejectsMalformedJson() {
        val manager = createBackupManager()
        manager.parseAndValidate("{ not valid json")
    }
}
