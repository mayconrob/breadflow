package com.mayconrob.breadflow.ui.enums

enum class DateFilterType {
    TODAY,           // Filter today (without time)
    LAST_7_DAYS,     // Filter last 7 days
    MONTH_TO_DATE,   // Filter from day 1 of current month to today
    CUSTOM_PERIOD    // Filter custom period (start date to end date)
}
