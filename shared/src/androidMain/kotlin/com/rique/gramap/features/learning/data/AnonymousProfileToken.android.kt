package com.rique.gramap.features.learning.data

import java.util.UUID

actual fun createAnonymousProfileToken(): String = UUID.randomUUID().toString().replace("-", "")
