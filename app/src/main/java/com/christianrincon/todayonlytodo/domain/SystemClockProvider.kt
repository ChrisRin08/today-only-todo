package com.christianrincon.todayonlytodo.domain

import java.time.LocalDate
import javax.inject.Inject

class SystemClockProvider @Inject constructor() : ClockProvider {
    override fun today(): LocalDate = LocalDate.now()
}
