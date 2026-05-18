package com.christianrincon.todayonlytodo.domain

import java.time.LocalDate

// This abstraction makes date logic testable by letting tests provide a fake "today."
interface ClockProvider {
    fun today(): LocalDate
}
