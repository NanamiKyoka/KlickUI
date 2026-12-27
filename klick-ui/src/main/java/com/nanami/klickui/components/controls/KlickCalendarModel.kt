package com.nanami.klickui.components.controls

import androidx.compose.runtime.Immutable
import java.util.Calendar

enum class KlickDayOfWeek(val isoValue: Int) {
    Monday(1),
    Tuesday(2),
    Wednesday(3),
    Thursday(4),
    Friday(5),
    Saturday(6),
    Sunday(7),
    ;

    companion object {
        fun orderedFrom(firstDayOfWeek: KlickDayOfWeek): List<KlickDayOfWeek> {
            val all = entries
            val startIndex = all.indexOf(firstDayOfWeek)
            return List(all.size) { offset -> all[(startIndex + offset) % all.size] }
        }
    }
}

fun isKlickLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

fun klickDaysInMonth(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    2 -> if (isKlickLeapYear(year)) 29 else 28
    else -> throw IllegalArgumentException("Invalid month: $month")
}

@Immutable
data class KlickYearMonth(
    val year: Int,
    val month: Int,
) : Comparable<KlickYearMonth> {
    init {
        require(month in 1..12) { "Month must be in 1..12, got $month" }
    }

    fun daysInMonth(): Int = klickDaysInMonth(year, month)

    fun atDay(dayOfMonth: Int): KlickDate = KlickDate(year = year, month = month, dayOfMonth = dayOfMonth)

    fun plusMonths(months: Int): KlickYearMonth {
        val totalMonths = year * 12 + (month - 1) + months
        val targetYear = totalMonths.floorDiv(12)
        val targetMonth = totalMonths.mod(12) + 1
        return KlickYearMonth(year = targetYear, month = targetMonth)
    }

    fun minusMonths(months: Int): KlickYearMonth = plusMonths(-months)

    override fun compareTo(other: KlickYearMonth): Int {
        val yearCmp = year.compareTo(other.year)
        return if (yearCmp != 0) yearCmp else month.compareTo(other.month)
    }

    companion object {
        fun current(): KlickYearMonth {
            val calendar = Calendar.getInstance()
            return KlickYearMonth(
                year = calendar.get(Calendar.YEAR),
                month = calendar.get(Calendar.MONTH) + 1,
            )
        }
    }
}

@Immutable
data class KlickDate(
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
) : Comparable<KlickDate> {
    init {
        require(month in 1..12) { "Month must be in 1..12, got $month" }
        val maxDay = klickDaysInMonth(year, month)
        require(dayOfMonth in 1..maxDay) { "Day must be in 1..$maxDay for $year-$month, got $dayOfMonth" }
    }

    val yearMonth: KlickYearMonth
        get() = KlickYearMonth(year = year, month = month)

    val dayOfWeek: KlickDayOfWeek
        get() = computeKlickDayOfWeek(year = year, month = month, dayOfMonth = dayOfMonth)

    fun formatIso(): String {
        val y = year.toString().padStart(4, '0')
        val m = month.toString().padStart(2, '0')
        val d = dayOfMonth.toString().padStart(2, '0')
        return "$y-$m-$d"
    }

    override fun compareTo(other: KlickDate): Int {
        val yearCmp = year.compareTo(other.year)
        if (yearCmp != 0) return yearCmp
        val monthCmp = month.compareTo(other.month)
        if (monthCmp != 0) return monthCmp
        return dayOfMonth.compareTo(other.dayOfMonth)
    }

    companion object {
        fun today(): KlickDate {
            val calendar = Calendar.getInstance()
            return KlickDate(
                year = calendar.get(Calendar.YEAR),
                month = calendar.get(Calendar.MONTH) + 1,
                dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH),
            )
        }
    }
}

@Immutable
data class KlickDateRange(
    val start: KlickDate? = null,
    val end: KlickDate? = null,
)

@Immutable
data class KlickTime(
    val hour: Int,
    val minute: Int,
) : Comparable<KlickTime> {
    init {
        require(hour in 0..23) { "Hour must be in 0..23, got $hour" }
        require(minute in 0..59) { "Minute must be in 0..59, got $minute" }
    }

    fun format24Hour(): String =
        "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

    override fun compareTo(other: KlickTime): Int {
        val hourCmp = hour.compareTo(other.hour)
        return if (hourCmp != 0) hourCmp else minute.compareTo(other.minute)
    }

    companion object {
        fun now(): KlickTime {
            val calendar = Calendar.getInstance()
            return KlickTime(
                hour = calendar.get(Calendar.HOUR_OF_DAY),
                minute = calendar.get(Calendar.MINUTE),
            )
        }
    }
}

enum class KlickDayPeriod {
    Am,
    Pm,
}

private val SakamotoMonthOffsets = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)

internal fun computeKlickDayOfWeek(
    year: Int,
    month: Int,
    dayOfMonth: Int,
): KlickDayOfWeek {
    val adjustedYear = if (month < 3) year - 1 else year
    val sundayZeroDay = (
        adjustedYear +
            adjustedYear.floorDiv(4) -
            adjustedYear.floorDiv(100) +
            adjustedYear.floorDiv(400) +
            SakamotoMonthOffsets[month - 1] +
            dayOfMonth
        ).mod(7)
    val isoValue = if (sundayZeroDay == 0) 7 else sundayZeroDay
    return KlickDayOfWeek.entries.first { it.isoValue == isoValue }
}

@Immutable
internal data class KlickCalendarCell(
    val date: KlickDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isSelected: Boolean,
    val isInRange: Boolean,
    val isRangeStart: Boolean,
    val isRangeEnd: Boolean,
    val isEnabled: Boolean,
)

internal fun isKlickDateEnabled(
    date: KlickDate,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
): Boolean {
    if (minDate != null && maxDate != null && minDate > maxDate) return false
    if (minDate != null && date < minDate) return false
    if (maxDate != null && date > maxDate) return false
    return true
}

internal fun canNavigateKlickMonth(
    targetMonth: KlickYearMonth,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
): Boolean {
    if (minDate != null && maxDate != null && minDate > maxDate) return false
    if (minDate != null && targetMonth < minDate.yearMonth) return false
    if (maxDate != null && targetMonth > maxDate.yearMonth) return false
    return true
}

internal fun normalizeKlickDateRange(
    start: KlickDate?,
    end: KlickDate?,
): KlickDateRange = when {
    start == null && end == null -> KlickDateRange(null, null)
    start != null && end == null -> KlickDateRange(start, null)
    start == null && end != null -> KlickDateRange(end, null)
    start != null && end != null && start > end -> KlickDateRange(end, start)
    else -> KlickDateRange(start, end)
}

internal fun resolveKlickDateRangeSelection(
    currentStart: KlickDate?,
    currentEnd: KlickDate?,
    clickedDate: KlickDate,
    swapIfBeforeStart: Boolean = false,
): KlickDateRange {
    if (currentStart == null || currentEnd != null) {
        return KlickDateRange(start = clickedDate, end = null)
    }
    return if (clickedDate < currentStart) {
        if (swapIfBeforeStart) {
            KlickDateRange(start = clickedDate, end = currentStart)
        } else {
            KlickDateRange(start = clickedDate, end = null)
        }
    } else {
        KlickDateRange(start = currentStart, end = clickedDate)
    }
}

internal fun resolveKlickYearGridRange(
    anchorYear: Int,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
): IntRange {
    val defaultStart = (anchorYear - 50).coerceAtLeast(1)
    val defaultEnd = anchorYear + 50
    val startYear = minDate?.year ?: defaultStart
    val endYear = maxDate?.year ?: defaultEnd
    return if (startYear <= endYear) {
        startYear..endYear
    } else {
        endYear..startYear
    }
}

internal fun clampKlickYearMonth(
    targetMonth: KlickYearMonth,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
): KlickYearMonth {
    if (minDate != null && maxDate != null && minDate > maxDate) return targetMonth
    var result = targetMonth
    if (minDate != null && result < minDate.yearMonth) {
        result = minDate.yearMonth
    }
    if (maxDate != null && result > maxDate.yearMonth) {
        result = maxDate.yearMonth
    }
    return result
}

internal fun buildKlickCalendarMonthGrid(
    yearMonth: KlickYearMonth,
    firstDayOfWeek: KlickDayOfWeek = KlickDayOfWeek.Monday,
    today: KlickDate = KlickDate.today(),
    selectedDate: KlickDate? = null,
    rangeStart: KlickDate? = null,
    rangeEnd: KlickDate? = null,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
): List<KlickCalendarCell> {
    val firstOfMonth = yearMonth.atDay(1)
    val leadingDays = (firstOfMonth.dayOfWeek.isoValue - firstDayOfWeek.isoValue).mod(7)
    val prevMonth = yearMonth.minusMonths(1)
    val prevMonthDays = prevMonth.daysInMonth()
    val currentDays = yearMonth.daysInMonth()
    val totalCells = 42
    val trailingDays = totalCells - leadingDays - currentDays

    val normalizedRange = normalizeKlickDateRange(rangeStart, rangeEnd)
    val effectiveStart = normalizedRange.start
    val effectiveEnd = normalizedRange.end

    val dates = ArrayList<Pair<KlickDate, Boolean>>(totalCells)
    for (offset in 0 until leadingDays) {
        val day = prevMonthDays - leadingDays + 1 + offset
        dates.add(prevMonth.atDay(day) to false)
    }
    for (day in 1..currentDays) {
        dates.add(yearMonth.atDay(day) to true)
    }
    val nextMonth = yearMonth.plusMonths(1)
    for (day in 1..trailingDays) {
        dates.add(nextMonth.atDay(day) to false)
    }

    return dates.map { (date, isCurrentMonth) ->
        val isRangeStart = effectiveStart != null && date == effectiveStart
        val isRangeEnd = effectiveEnd != null && date == effectiveEnd
        val isInRange = effectiveStart != null &&
            effectiveEnd != null &&
            date > effectiveStart &&
            date < effectiveEnd
        val isSelected = (selectedDate != null && date == selectedDate) || isRangeStart || isRangeEnd
        KlickCalendarCell(
            date = date,
            isCurrentMonth = isCurrentMonth,
            isToday = date == today,
            isSelected = isSelected,
            isInRange = isInRange,
            isRangeStart = isRangeStart,
            isRangeEnd = isRangeEnd,
            isEnabled = isKlickDateEnabled(date = date, minDate = minDate, maxDate = maxDate),
        )
    }
}

internal enum class KlickDateParseError {
    Empty,
    InvalidFormat,
    InvalidYear,
    InvalidMonth,
    InvalidDay,
    OutOfRange,
}

@Immutable
internal data class KlickDateParseResult(
    val date: KlickDate? = null,
    val error: KlickDateParseError? = null,
) {
    val isValid: Boolean get() = date != null && error == null
}

@Immutable
internal data class KlickDateRangeParseResult(
    val start: KlickDate? = null,
    val end: KlickDate? = null,
    val startError: KlickDateParseError? = null,
    val endError: KlickDateParseError? = null,
    val orderError: Boolean = false,
) {
    val isValid: Boolean
        get() = start != null && end != null && startError == null && endError == null && !orderError
}

internal fun sanitizeKlickDateTextInput(raw: String): String =
    raw.filter { it in '0'..'9' || it == '-' || it == '/' || it == '.' }.take(10)

internal fun parseKlickDateInput(
    rawInput: String,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
): KlickDateParseResult {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) {
        return KlickDateParseResult(error = KlickDateParseError.Empty)
    }

    val yearStr: String
    val monthStr: String
    val dayStr: String

    if (trimmed.length == 8 && trimmed.all { it in '0'..'9' }) {
        yearStr = trimmed.substring(0, 4)
        monthStr = trimmed.substring(4, 6)
        dayStr = trimmed.substring(6, 8)
    } else {
        val parts = trimmed.split('-', '/', '.')
        if (parts.size != 3 ||
            parts.any { it.isEmpty() || !it.all { ch -> ch in '0'..'9' } } ||
            parts[0].length != 4 ||
            parts[1].length !in 1..2 ||
            parts[2].length !in 1..2
        ) {
            return KlickDateParseResult(error = KlickDateParseError.InvalidFormat)
        }
        yearStr = parts[0]
        monthStr = parts[1]
        dayStr = parts[2]
    }

    val year = yearStr.toIntOrNull() ?: return KlickDateParseResult(error = KlickDateParseError.InvalidYear)
    val month = monthStr.toIntOrNull() ?: return KlickDateParseResult(error = KlickDateParseError.InvalidMonth)
    val day = dayStr.toIntOrNull() ?: return KlickDateParseResult(error = KlickDateParseError.InvalidDay)

    if (year !in 1..9999) {
        return KlickDateParseResult(error = KlickDateParseError.InvalidYear)
    }
    if (month !in 1..12) {
        return KlickDateParseResult(error = KlickDateParseError.InvalidMonth)
    }
    val maxDay = klickDaysInMonth(year, month)
    if (day !in 1..maxDay) {
        return KlickDateParseResult(error = KlickDateParseError.InvalidDay)
    }

    val candidate = KlickDate(year = year, month = month, dayOfMonth = day)
    if (!isKlickDateEnabled(date = candidate, minDate = minDate, maxDate = maxDate)) {
        return KlickDateParseResult(error = KlickDateParseError.OutOfRange)
    }
    return KlickDateParseResult(date = candidate, error = null)
}

internal fun parseKlickDateRangeInput(
    startRaw: String,
    endRaw: String,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
): KlickDateRangeParseResult {
    val startRes = parseKlickDateInput(startRaw, minDate, maxDate)
    val endRes = parseKlickDateInput(endRaw, minDate, maxDate)
    val orderError = startRes.date != null && endRes.date != null && endRes.date < startRes.date
    return KlickDateRangeParseResult(
        start = startRes.date,
        end = endRes.date,
        startError = startRes.error,
        endError = endRes.error,
        orderError = orderError,
    )
}

internal enum class KlickTimeParseError {
    Empty,
    InvalidHour,
    InvalidMinute,
    StepMismatch,
}

@Immutable
internal data class KlickTimeParseResult(
    val time: KlickTime? = null,
    val error: KlickTimeParseError? = null,
) {
    val isValid: Boolean get() = time != null && error == null
}

internal fun sanitizeKlickTimeFieldInput(raw: String): String =
    raw.filter { it in '0'..'9' }.take(2)

internal fun parseKlickTimeFields(
    hourText: String,
    minuteText: String,
    is24Hour: Boolean,
    period: KlickDayPeriod = KlickDayPeriod.Am,
    minuteStep: Int = 1,
): KlickTimeParseResult {
    val hTrimmed = hourText.trim()
    val mTrimmed = minuteText.trim()
    if (hTrimmed.isEmpty() || mTrimmed.isEmpty()) {
        return KlickTimeParseResult(error = KlickTimeParseError.Empty)
    }
    if (!hTrimmed.all { it in '0'..'9' }) {
        return KlickTimeParseResult(error = KlickTimeParseError.InvalidHour)
    }
    if (!mTrimmed.all { it in '0'..'9' }) {
        return KlickTimeParseResult(error = KlickTimeParseError.InvalidMinute)
    }

    val parsedHour = hTrimmed.toIntOrNull()
        ?: return KlickTimeParseResult(error = KlickTimeParseError.InvalidHour)
    val parsedMinute = mTrimmed.toIntOrNull()
        ?: return KlickTimeParseResult(error = KlickTimeParseError.InvalidMinute)

    val validHourRange = if (is24Hour) 0..23 else 1..12
    if (parsedHour !in validHourRange) {
        return KlickTimeParseResult(error = KlickTimeParseError.InvalidHour)
    }
    if (parsedMinute !in 0..59) {
        return KlickTimeParseResult(error = KlickTimeParseError.InvalidMinute)
    }

    val safeStep = minuteStep.coerceIn(1, 30)
    if (safeStep > 1 && parsedMinute % safeStep != 0) {
        return KlickTimeParseResult(error = KlickTimeParseError.StepMismatch)
    }

    val hour24 = if (is24Hour) {
        parsedHour
    } else {
        when (period) {
            KlickDayPeriod.Am -> if (parsedHour == 12) 0 else parsedHour
            KlickDayPeriod.Pm -> if (parsedHour == 12) 12 else parsedHour + 12
        }
    }
    return KlickTimeParseResult(
        time = KlickTime(hour = hour24, minute = parsedMinute),
        error = null,
    )
}
