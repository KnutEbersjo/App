package com.example.getgoingfinal.viewmodel

import com.example.getgoingfinal.data.model.ActivityType

data class ParsedActivity(
    val type: ActivityType,
    val duration: Int,
    val label: String
)