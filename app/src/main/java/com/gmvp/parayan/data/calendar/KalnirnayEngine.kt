package com.gmvp.parayan.data.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

data class PanchangDay(
    val date: LocalDate,
    val marathiMonth: String,
    val paksha: String,
    val tithiNumber: Int, // 1..15
    val tithiNameMarathi: String,
    val isGuruvar: Boolean,
    val isEkadashi: Boolean,
    val isPournima: Boolean,
    val isAmavasya: Boolean,
    val specialNoteMr: String? = null,
    val specialNoteEn: String? = null
)

/**
 * Abstraction for Indian Calendar / Kalnirnay integration.
 * Plug in an official licensed Kalnirnay JSON/REST feed by implementing this interface.
 */
interface KalnirnayDataSource {
    fun getDayInfo(date: LocalDate): PanchangDay
    fun getMonthInfo(year: Int, month: Int): List<PanchangDay>
    fun nextEkadashiAfter(from: LocalDate): LocalDate
    fun nextGuruvarAfter(from: LocalDate): LocalDate
}

/**
 * Offline astronomical lunar-phase approximation (synodic month = 29.53058867 days)
 * providing Marathi Masa, Paksha, Tithi, Guruvar, and Ekadashi highlights until an
 * official Kalnirnay feed is configured.
 */
class AstronomicalKalnirnayEngine : KalnirnayDataSource {

    private val synodicMonth = 29.53058867
    // Reference known new moon (Amavasya): 2024-01-11 UTC
    private val refNewMoon = LocalDate.of(2024, 1, 11)

    private val tithiNamesMr = listOf(
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी",
        "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी",
        "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी"
    )

    // Approximate Marathi Amanta lunar month mapped from Gregorian month
    private val masaByMonthMr = mapOf(
        1 to "पौष", 2 to "माघ", 3 to "फाल्गुन", 4 to "चैत्र",
        5 to "वैशाख", 6 to "ज्येष्ठ", 7 to "आषाढ", 8 to "श्रावण",
        9 to "भाद्रपद", 10 to "आश्विन", 11 to "कार्तिक", 12 to "मार्गशीर्ष"
    )

    override fun getDayInfo(date: LocalDate): PanchangDay {
        val daysSinceRef = ChronoUnit.DAYS.between(refNewMoon, date).toDouble()
        val age = ((daysSinceRef % synodicMonth) + synodicMonth) % synodicMonth
        // Mild solar/lunar anomaly correction so Ekadashi falls closely aligned to Panchang
        val anomalyCorrection = 0.35 * sin((age / synodicMonth) * 2.0 * PI)
        val tithiIdx = (floor(((age + anomalyCorrection) / synodicMonth) * 30.0).toInt() + 30) % 30
        val isShukla = tithiIdx < 15
        val paksha = if (isShukla) "शुक्ल" else "कृष्ण"
        val tithiNum = (tithiIdx % 15) + 1
        val isPournima = isShukla && tithiNum == 15
        val isAmavasya = !isShukla && tithiNum == 15
        val tithiName = when {
            isPournima -> "पौर्णिमा"
            isAmavasya -> "अमावास्या"
            else -> tithiNamesMr[(tithiNum - 1).coerceIn(0, 13)]
        }
        val isGuruvar = date.dayOfWeek == DayOfWeek.THURSDAY
        val isEkadashi = tithiNum == 11

        val specialMr = when {
            date.monthValue == 1 && date.dayOfMonth == 10 -> "ग.म.वै.प. लोकार्पण दिन"
            isEkadashi && isGuruvar -> "गुरुवार + एकादशी पुण्ययोग"
            isEkadashi -> "एकादशी व्रत / पारायण"
            isGuruvar -> "श्री गजानन महाराज गुरुवार"
            isPournima -> "पौर्णिमा"
            isAmavasya -> "अमावास्या"
            else -> null
        }
        val specialEn = when {
            date.monthValue == 1 && date.dayOfMonth == 10 -> "GMVP Launch Milestone"
            isEkadashi && isGuruvar -> "Guruvar + Ekadashi"
            isEkadashi -> "Ekadashi"
            isGuruvar -> "Guruvar (Thursday)"
            isPournima -> "Pournima"
            isAmavasya -> "Amavasya"
            else -> null
        }

        return PanchangDay(
            date = date,
            marathiMonth = masaByMonthMr[date.monthValue] ?: "पौष",
            paksha = paksha,
            tithiNumber = tithiNum,
            tithiNameMarathi = tithiName,
            isGuruvar = isGuruvar,
            isEkadashi = isEkadashi,
            isPournima = isPournima,
            isAmavasya = isAmavasya,
            specialNoteMr = specialMr,
            specialNoteEn = specialEn
        )
    }

    override fun getMonthInfo(year: Int, month: Int): List<PanchangDay> {
        val first = LocalDate.of(year, month, 1)
        return (0 until first.lengthOfMonth()).map { getDayInfo(first.plusDays(it.toLong())) }
    }

    override fun nextEkadashiAfter(from: LocalDate): LocalDate {
        for (offset in 1..22) {
            val candidate = from.plusDays(offset.toLong())
            if (getDayInfo(candidate).isEkadashi) return candidate
        }
        return from.plusDays(15)
    }

    override fun nextGuruvarAfter(from: LocalDate): LocalDate {
        for (offset in 1..7) {
            val candidate = from.plusDays(offset.toLong())
            if (candidate.dayOfWeek == DayOfWeek.THURSDAY) return candidate
        }
        return from.plusDays(7)
    }

    fun daysUntilNextEkadashi(from: LocalDate): Long {
        return ChronoUnit.DAYS.between(from, nextEkadashiAfter(from))
    }
}
