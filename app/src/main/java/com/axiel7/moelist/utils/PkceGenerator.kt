package com.axiel7.moelist.utils

import java.security.SecureRandom

object PkceGenerator {
    private val allowedChars = ('A'..'Z') + ('a'..'z') + ('0'..'9') + '-' + '.' + '_' + '~'
    private val secureRandom = SecureRandom()

    /** An unguessable string of URL-safe characters (RFC 7636's "unreserved" set). */
    fun generateVerifier(length: Int): String {
        return (1..length)
            .map { allowedChars[secureRandom.nextInt(allowedChars.size)] }
            .joinToString("")
    }
}