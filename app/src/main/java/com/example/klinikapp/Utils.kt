package com.example.klinikapp

fun normalizeId(id: String?): String? {
    return id?.trim()?.uppercase()
}
