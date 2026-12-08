package com.monolith.keyboard.core.suggest

import com.monolith.keyboard.bangla.phonetic.AvroGrammar
import com.monolith.keyboard.bangla.phonetic.PhoneticEngine
import com.monolith.keyboard.data.RoomHistoryStore
import com.monolith.keyboard.suggest.AvroDictionarySearch
import com.monolith.keyboard.suggest.AvroSuggester
import com.monolith.keyboard.suggest.BanglaDictionary
import com.monolith.keyboard.suggest.BanglishWords
import com.monolith.keyboard.suggest.EnglishDictionary
import com.monolith.keyboard.suggest.NextWordModel
import com.monolith.keyboard.suggest.Suggester
import com.monolith.keyboard.suggest.UserHistory
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * One shared copy of the dictionaries and the learned history for the whole app process,
 * used by both the keyboard service and the settings screens.
 *
 * Dictionaries load once, in the background ([loadAll]); until each one is ready its
 * suggestions are simply empty.
 */
@Singleton
class SuggestionResources @Inject constructor(private val store: RoomHistoryStore) {

    val history = UserHistory(store)

    /** Exact Ridmik Avro phonetic engine, shared with the Avro layout's conversion. */
    val phonetic: Lazy<PhoneticEngine> = lazy { PhoneticEngine.ridmik() }

    @Volatile private var english: EnglishDictionary? = null
    @Volatile private var bangla: BanglaDictionary? = null
    @Volatile private var avro: AvroSuggester? = null
    @Volatile private var banglish: BanglishWords? = null

    /** The English next-word model (4.7 MB, loaded with the dictionaries); null until then or if damaged. */
    @Volatile var englishModel: NextWordModel? = null
        private set

    /** The Bangla next-word model (Avro, জাতীয়, প্রভাত); null until loaded or if missing. */
    @Volatile var banglaModel: NextWordModel? = null
        private set

    /** The Banglish next-word model (English layout); null until loaded or if missing. */
    @Volatile var banglishModel: NextWordModel? = null
        private set

    val suggester = Suggester({ english }, { bangla }, { avro }, history, model = { englishModel }, banglaModel = { banglaModel }, banglish = { banglish }, banglishModel = { banglishModel })

    private val started = AtomicBoolean(false)

    /**
     * Loads history and dictionaries. Blocking: call from a background thread. Runs once;
     * later calls return immediately. [onProgress] runs after each part is ready (on the
     * calling thread), so the keyboard can refresh its suggestions.
     */
    suspend fun loadAll(onProgress: () -> Unit) {
        if (!started.compareAndSet(false, true)) return
        runCatching { history.load(store.loadSnapshot()) }
        onProgress()
        runCatching { english = EnglishDictionary.load() }
        onProgress()
        val b = runCatching { BanglaDictionary.load() }.getOrNull()
        if (b != null) {
            bangla = b
            onProgress()
            runCatching { avro = AvroSuggester.load(phonetic.value, AvroDictionarySearch.load(b), b::frequency) }
            onProgress()
        }
        runCatching { englishModel = NextWordModel.loadEnglish() }
        banglish = runCatching { BanglishWords.load() }.getOrNull()
        onProgress()
        banglishModel = NextWordModel.loadBanglish()
        onProgress()
        runCatching { banglaModel = NextWordModel.loadBangla() }
        onProgress()
    }
}
