package com.monolith.keyboard.data

import android.content.Context
import com.monolith.keyboard.suggest.HistorySnapshot
import com.monolith.keyboard.suggest.HistoryStore
import com.monolith.keyboard.suggest.Language
import com.monolith.keyboard.suggest.LearnedBigram
import com.monolith.keyboard.suggest.LearnedTrigram
import com.monolith.keyboard.suggest.LearnedWord
import com.monolith.keyboard.suggest.PersonalWord
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

/**
 * Saves learning to Room without ever blocking typing: every change is queued and written
 * in order on a background thread. Writes stay in the order they were made, so a
 * "clear" is never overtaken by an older update.
 */
@Singleton
class RoomHistoryStore @Inject constructor(private val dao: HistoryDao) : HistoryStore {

    private val writes = Channel<suspend () -> Unit>(Channel.UNLIMITED)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        scope.launch {
            for (write in writes) {
                // A failed write loses one learning update; it must never crash the keyboard.
                runCatching { write() }
            }
        }
    }

    private fun enqueue(write: suspend () -> Unit) {
        writes.trySend(write)
    }

    override fun saveWord(word: LearnedWord) = enqueue {
        dao.upsertWord(LearnedWordEntity(word.language.storageKey, word.word.lowercase(), word.word, word.count, word.lastUsed, word.weight))
    }

    override fun saveBigram(bigram: LearnedBigram) = enqueue {
        dao.upsertBigram(
            LearnedBigramEntity(
                bigram.language.storageKey, bigram.previous.lowercase(), bigram.word.lowercase(), bigram.word, bigram.count,
                bigram.lastUsed, bigram.weight,
            ),
        )
    }

    override fun saveTrigram(trigram: LearnedTrigram) = enqueue {
        dao.upsertTrigram(
            LearnedTrigramEntity(
                trigram.language.storageKey, trigram.previous2.lowercase(), trigram.previous.lowercase(), trigram.word.lowercase(),
                trigram.word, trigram.count, trigram.lastUsed, trigram.weight,
            ),
        )
    }

    override fun deleteBigram(language: Language, previous: String, word: String) = enqueue {
        dao.deleteBigram(language.storageKey, previous.lowercase(), word.lowercase())
    }

    override fun deleteTrigram(language: Language, previous2: String, previous: String, word: String) = enqueue {
        dao.deleteTrigram(language.storageKey, previous2.lowercase(), previous.lowercase(), word.lowercase())
    }

    override fun saveSelection(roman: String, bangla: String) = enqueue {
        dao.upsertSelection(AvroSelectionEntity(roman, bangla))
    }

    override fun savePersonal(word: PersonalWord, present: Boolean) = enqueue {
        val key = word.word.lowercase()
        if (present) {
            dao.upsertPersonal(PersonalWordEntity(word.language.storageKey, key, word.word, System.currentTimeMillis()))
        } else {
            dao.deletePersonal(word.language.storageKey, key)
        }
    }

    override fun deleteLearned(language: Language, word: String) = enqueue {
        dao.deleteWord(language.storageKey, word.lowercase())
        dao.deleteBigramsTo(language.storageKey, word.lowercase())
        dao.deleteTrigramsTo(language.storageKey, word.lowercase())
    }

    override fun clearLearned() = enqueue {
        dao.clearWords()
        dao.clearBigrams()
        dao.clearTrigrams()
        dao.clearSelections()
    }

    /** Reads everything stored, for [com.monolith.keyboard.suggest.UserHistory.load]. Call off the main thread. */
    suspend fun loadSnapshot(): HistorySnapshot = HistorySnapshot(
        words = dao.allWords().mapNotNull { e ->
            Language.fromStorageKey(e.language)?.let { LearnedWord(it, e.word, e.count, e.lastUsed, e.weight) }
        },
        bigrams = dao.allBigrams().mapNotNull { e ->
            Language.fromStorageKey(e.language)?.let { LearnedBigram(it, e.previous, e.word, e.count, e.lastUsed, e.weight) }
        },
        trigrams = dao.allTrigrams().mapNotNull { e ->
            Language.fromStorageKey(e.language)?.let { LearnedTrigram(it, e.previous2, e.previous, e.word, e.count, e.lastUsed, e.weight) }
        },
        selections = dao.allSelections().associate { it.roman to it.bangla },
        personal = dao.allPersonal().mapNotNull { e ->
            Language.fromStorageKey(e.language)?.let { PersonalWord(it, e.word) }
        },
    )
}

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MonolithDatabase = MonolithDatabase.create(context)

    @Provides
    fun provideHistoryDao(db: MonolithDatabase): HistoryDao = db.history()

    @Provides
    fun provideClipboardDao(db: MonolithDatabase): ClipboardDao = db.clipboard()

    @Provides
    fun provideSnippetDao(db: MonolithDatabase): SnippetDao = db.snippets()

    @Provides
    fun provideEmojiDao(db: MonolithDatabase): EmojiDao = db.emoji()

    @Provides
    fun provideThemeDao(db: MonolithDatabase): ThemeDao = db.themes()
}
