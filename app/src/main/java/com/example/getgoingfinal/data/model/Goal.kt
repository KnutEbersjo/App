package com.example.getgoingfinal.data.model

import java.util.UUID

data class Goal (
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val frequency: String = "weekly",
    val activityType: ActivityType,
    val startDate: String,
    val completed: Boolean = false


)
