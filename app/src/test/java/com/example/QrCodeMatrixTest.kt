package com.example

import com.example.ui.screens.DEVELOPER_EMAIL
import com.example.ui.screens.DEVELOPER_MAILTO_URI
import com.example.ui.screens.encodeQrBitMatrix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QrCodeMatrixTest {

    @Test
    fun `developer email QR code generates valid square matrix`() {
        assertEquals("abboubi.youssef.de@gmail.com", DEVELOPER_EMAIL)
        assertEquals("mailto:abboubi.youssef.de@gmail.com", DEVELOPER_MAILTO_URI)

        val matrix = encodeQrBitMatrix(DEVELOPER_MAILTO_URI)
        assertTrue(matrix.width >= 21)
        assertEquals(matrix.width, matrix.height)

        // Verify top-left finder pattern outer corner is set
        assertTrue(matrix.get(0, 0))
        assertTrue(matrix.get(6, 0))
        assertTrue(matrix.get(0, 6))
        assertTrue(matrix.get(6, 6))
    }
}
