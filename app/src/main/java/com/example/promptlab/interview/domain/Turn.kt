package com.example.promptlab.interview.domain

/** One round: what the user sent, and what the model answered. */
data class Turn(val user: String, val model: String)
