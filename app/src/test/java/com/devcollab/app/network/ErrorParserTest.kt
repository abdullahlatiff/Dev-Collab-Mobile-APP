// Tests how ErrorParser reads the server's error JSON.
package com.devcollab.app.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ErrorParserTest {

    @Test
    fun detailsBecomeFieldErrors_firstOneWins() {
        val body = """
            { "message": "Name is too short", "details": [
                { "field": "name", "message": "Name is too short" },
                { "field": "password", "message": "Password is too short" },
                { "field": "password", "message": "Password needs a number" }
            ] }
        """

        val error = ErrorParser.parseBody(body)

        assertEquals("Name is too short", error.message)
        assertEquals("Name is too short", error.fieldErrors["name"])
        assertEquals("Password is too short", error.fieldErrors["password"])
    }

    @Test
    fun errorWithoutDetails_hasNoFieldErrors() {
        val error = ErrorParser.parseBody("""{ "message": "That username is taken" }""")

        assertEquals("That username is taken", error.message)
        assertTrue(error.fieldErrors.isEmpty())
    }

    @Test
    fun bodyThatIsNotJson_givesGeneralMessage() {
        assertEquals("Something went wrong. Please try again.", ErrorParser.parseBody("<html>").message)
        assertEquals("Something went wrong. Please try again.", ErrorParser.parseBody(null).message)
    }
}
