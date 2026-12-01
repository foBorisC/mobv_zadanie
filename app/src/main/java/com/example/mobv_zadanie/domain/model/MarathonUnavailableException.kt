package com.example.mobv_zadanie.domain.model

/** No further complete batch can be obtained without restarting the session. */
class MarathonUnavailableException(message: String) : Exception(message)
