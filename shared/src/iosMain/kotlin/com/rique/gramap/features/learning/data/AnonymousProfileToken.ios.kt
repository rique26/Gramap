package com.rique.gramap.features.learning.data

import platform.Foundation.NSUUID

actual fun createAnonymousProfileToken(): String = NSUUID().UUIDString.lowercase().replace("-", "")
