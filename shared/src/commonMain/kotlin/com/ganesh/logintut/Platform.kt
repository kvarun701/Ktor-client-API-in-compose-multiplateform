package com.ganesh.logintut

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform