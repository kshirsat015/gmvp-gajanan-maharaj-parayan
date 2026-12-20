package com.gmvp.parayan.data.granth

import android.content.Context
import com.gmvp.parayan.data.model.GranthAdhyay
import kotlinx.serialization.json.Json

class GranthContentRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    fun loadIndex(): List<GranthAdhyay> {
        return runCatching {
            val raw = context.assets.open("granth/granth_index.json").bufferedReader().use { it.readText() }
            json.decodeFromString<List<GranthAdhyay>>(raw)
        }.getOrElse {
            (1..21).map { num ->
                GranthAdhyay(
                    number = num,
                    titleMarathi = "अध्याय $num",
                    subtitleMarathi = "श्री गजानन विजय ग्रंथ"
                )
            }
        }
    }

    /**
     * Loads a single Adhyay strictly in Marathi. If the verified drop-in JSON
     * (`assets/granth/adhyay_XX.json`) has not been supplied yet, returns the
     * index entry with `hasVerifiedText = false` so the reader shows a respectful
     * drop-in slot notice rather than fabricated text.
     */
    fun loadAdhyay(number: Int): GranthAdhyay {
        val safeNum = number.coerceIn(1, 21)
        val fileName = "granth/adhyay_%02d.json".format(safeNum)
        val loaded = runCatching {
            val raw = context.assets.open(fileName).bufferedReader().use { it.readText() }
            json.decodeFromString<GranthAdhyay>(raw)
        }.getOrNull()

        if (loaded != null && loaded.pages.isNotEmpty()) {
            return loaded.copy(hasVerifiedText = true)
        }

        val indexItem = loadIndex().firstOrNull { it.number == safeNum }
        return indexItem ?: GranthAdhyay(
            number = safeNum,
            titleMarathi = "अध्याय $safeNum",
            subtitleMarathi = "श्री गजानन विजय ग्रंथ",
            hasVerifiedText = false,
            pages = emptyList()
        )
    }
}
