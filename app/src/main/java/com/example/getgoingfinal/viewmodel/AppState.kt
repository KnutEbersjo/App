package com.example.getgoingfinal.viewmodel

import com.example.getgoingfinal.data.model.Activity
import com.example.getgoingfinal.data.model.Goal

data class AppState(
    val activities: List<Activity> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val lastActivityTimestamp: Long = System.currentTimeMillis()
)