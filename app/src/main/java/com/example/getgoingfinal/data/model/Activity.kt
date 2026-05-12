package com.example.getgoingfinal.data.model

import java.util.UUID

data class Activity (
    val id: String = UUID.randomUUID().toString(),
    val type: ActivityType,
    val label: String,
    val duration: Int,
    val date: String,
    val note: String? = null,
)
