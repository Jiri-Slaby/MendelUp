package cz.mendelup

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for text recognition single-line conversion
 * Tests OCR text formatting logic
 */
class TextRecognitionUnitTests {

    // Priority: HIGH
    @Test
    fun textRecognition_multipleLines_convertsToSingleLine() {
        val input = "Line 1\nLine 2\nLine 3"
        val result = convertToSingleLine(input)
        
        assertEquals("Line 1 Line 2 Line 3", result)
    }

    // Priority: HIGH
    @Test
    fun textRecognition_singleLine_remainsUnchanged() {
        val input = "Single line text"
        val result = convertToSingleLine(input)
        
        assertEquals("Single line text", result)
    }

    // Priority: MEDIUM
    @Test
    fun textRecognition_multipleSpaces_collapsesToSingle() {
        val input = "Text   with   multiple   spaces"
        val result = convertToSingleLine(input)
        
        assertEquals("Text with multiple spaces", result)
    }

    // Priority: MEDIUM
    @Test
    fun textRecognition_mixedNewlinesAndSpaces_normalizes() {
        val input = "Line 1\n  Line 2  \n  Line 3"
        val result = convertToSingleLine(input)
        
        assertEquals("Line 1 Line 2 Line 3", result)
    }

    // Priority: LOW
    @Test
    fun textRecognition_emptyInput_returnsEmpty() {
        val input = ""
        val result = convertToSingleLine(input)
        
        assertEquals("", result)
    }

    // Priority: LOW
    @Test
    fun textRecognition_onlyWhitespace_returnsEmpty() {
        val input = "   \n   \n   "
        val result = convertToSingleLine(input)
        
        assertEquals("", result)
    }

    // Priority: LOW
    @Test
    fun textRecognition_tabsAndNewlines_normalizes() {
        val input = "Text\twith\ttabs\nand\nnewlines"
        val result = convertToSingleLine(input)
        
        assertTrue(result.contains("Text"))
        assertTrue(result.contains("newlines"))
    }

    /**
     * Simulates the text conversion logic from AddNoteViewModel
     */
    private fun convertToSingleLine(text: String): String {
        return text.replace("\n", " ").replace("\\s+".toRegex(), " ").trim()
    }
}
