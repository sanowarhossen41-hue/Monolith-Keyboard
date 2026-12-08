package com.monolith.keyboard.suggest

/**
 * On-device Gen Z slang engine with two distinct modes (zero reaction emojis):
 * 1. [suggestForEnglish]: Used on the standard English keyboard. Never does prefix autocomplete
 *    or auto-replace; only offers contextual slang suggestions on matching full words/phrases
 *    and protects typed Gen Z slang from being autocorrected away.
 * 2. [autocompleteForGenZ]: Used on the dedicated `English (Gen Z)` layout. Full 220+ slang
 *    prefix autocomplete (with space-bar auto-completion for slang prefixes), 145+ vibe upgrades,
 *    and 85+ next-word phrase predictions.
 */
object GenZSuggester {

    private val VIBE_UPGRADES: Map<String, List<String>> = mapOf(
        "really" to listOf("fr", "frfr", "deadass"),
        "honestly" to listOf("ngl", "tbh", "icl"),
        "truth" to listOf("no cap", "facts", "real talk"),
        "true" to listOf("real", "facts", "no cap"),
        "seriously" to listOf("deadass", "fr", "be so fr"),
        "literally" to listOf("deadass", "fr", "literally me"),
        "cool" to listOf("fire", "clean", "valid"),
        "awesome" to listOf("goated", "peak", "absolute cinema"),
        "amazing" to listOf("peak", "goated", "bussin"),
        "great" to listOf("goated", "fire", "W"),
        "good" to listOf("valid", "bussin", "fire"),
        "best" to listOf("goated", "peak", "generational"),
        "perfect" to listOf("peak", "ate", "10/10"),
        "masterpiece" to listOf("absolute cinema", "peak", "generational"),
        "bad" to listOf("mid", "cooked", "L"),
        "boring" to listOf("mid", "dry", "npc"),
        "mediocre" to listOf("mid", "washed", "dry"),
        "weird" to listOf("sus", "unhinged", "wild"),
        "awful" to listOf("cooked", "diabolical", "L"),
        "terrible" to listOf("cooked", "washed", "0/10"),
        "crazy" to listOf("unhinged", "wildin", "diabolical"),
        "wild" to listOf("unhinged", "diabolical", "crazy work"),
        "insane" to listOf("diabolical", "unhinged", "crazy work"),
        "evil" to listOf("diabolical", "devious", "menace"),
        "funny" to listOf("im dead", "crying", "lmfao"),
        "hilarious" to listOf("im dead", "crying", "screaming"),
        "friend" to listOf("bestie", "twin", "fam"),
        "friends" to listOf("gang", "fam", "moots"),
        "bro" to listOf("bruh", "twin", "fam"),
        "dude" to listOf("bro", "fam", "dawg"),
        "love" to listOf("lowkey love", "obsessed", "pookie"),
        "crush" to listOf("pookie", "situationship", "down bad"),
        "yes" to listOf("bet", "say less", "valid"),
        "yeah" to listOf("bet", "fr", "aight"),
        "okay" to listOf("bet", "aight", "say less"),
        "ok" to listOf("bet", "aight", "valid"),
        "no" to listOf("nah", "no cap", "no shot"),
        "never" to listOf("aint no way", "no shot", "nah"),
        "stop" to listOf("chill", "be fr", "pack it up"),
        "lie" to listOf("cap", "capping", "sus"),
        "lying" to listOf("capping", "cap", "gaslighting"),
        "fake" to listOf("cap", "performative", "npc"),
        "angry" to listOf("pressed", "salty", "crashing out"),
        "mad" to listOf("pressed", "crashing out", "tweaking"),
        "annoyed" to listOf("pressed", "pmo", "ick"),
        "annoying" to listOf("pmo", "cringe", "doing too much"),
        "upset" to listOf("pressed", "salty", "crashing out"),
        "tired" to listOf("cooked", "drained", "bed rotting"),
        "exhausted" to listOf("cooked", "ded", "over it"),
        "done" to listOf("cooked", "joever", "over it"),
        "smart" to listOf("goated", "big brain", "locked in"),
        "genius" to listOf("goated", "him", "big brain"),
        "talented" to listOf("goated", "built different", "him"),
        "charm" to listOf("rizz", "aura", "motion"),
        "flirt" to listOf("rizz", "rizzing", "aura"),
        "confident" to listOf("nonchalant", "aura", "standing on business"),
        "calm" to listOf("nonchalant", "chill", "demure"),
        "polite" to listOf("very demure", "very mindful", "valid"),
        "agree" to listOf("real", "valid", "facts"),
        "understand" to listOf("felt", "say less", "clocked"),
        "noticed" to listOf("clocked", "caught in 4k", "peeped"),
        "caught" to listOf("caught in 4k", "clocked", "cooked"),
        "gossip" to listOf("tea", "lore", "deep lore"),
        "drama" to listOf("tea", "lore", "plot twist"),
        "story" to listOf("lore", "tea", "canon event"),
        "history" to listOf("lore", "deep lore", "roman empire"),
        "brag" to listOf("flex", "aura farming", "glazing"),
        "bragging" to listOf("flexing", "glazing", "aura farming"),
        "praising" to listOf("glazing", "hyping", "fanboying"),
        "focused" to listOf("locked in", "cooking", "standing on business"),
        "working" to listOf("locked in", "grinding", "cooking"),
        "studying" to listOf("locked in", "cooked", "grinding"),
        "failed" to listOf("cooked", "fumbled", "L"),
        "ruined" to listOf("cooked", "fumbled", "washed"),
        "lost" to listOf("fumbled", "choked", "took the L"),
        "mistake" to listOf("fumble", "skill issue", "aura debt"),
        "win" to listOf("W", "massive W", "ate"),
        "won" to listOf("W", "cleared", "goated"),
        "clutch" to listOf("clutch", "goated", "built different"),
        "embarrassing" to listOf("cringe", "ick", "aura -1000"),
        "awkward" to listOf("ick", "cringe", "side eye"),
        "suspicious" to listOf("sus", "shady", "red flag"),
        "secretly" to listOf("lowkey", "on the dl", "highkey"),
        "kinda" to listOf("lowkey", "kinda", "vibe"),
        "slightly" to listOf("lowkey", "kinda", "soft"),
        "very" to listOf("highkey", "deadass", "mad"),
        "money" to listOf("bread", "bag", "motion"),
        "rich" to listOf("boujee", "got motion", "bag"),
        "expensive" to listOf("boujee", "taxing", "crazy work"),
        "outfit" to listOf("fit", "drip", "fit check"),
        "style" to listOf("drip", "aesthetic", "clean"),
        "clothes" to listOf("fit", "drip", "aesthetic"),
        "delusional" to listOf("delulu", "copium", "reaching"),
        "dramatic" to listOf("unhinged", "extra", "main character"),
        "leave" to listOf("dip", "bounce", "gtg"),
        "leaving" to listOf("dipping", "heading out", "dip"),
        "arrive" to listOf("pull up", "slide", "spawn"),
        "coming" to listOf("pulling up", "sliding", "omw"),
        "wait" to listOf("hol up", "chill", "let him cook"),
        "what" to listOf("wdym", "huh", "be fr"),
        "why" to listOf("wdym", "why tho", "be so fr"),
        "because" to listOf("cuz", "bc", "lowkey"),
        "probably" to listOf("prolly", "prob", "lowkey"),
        "definitely" to listOf("def", "no cap", "100%"),
        "obviously" to listOf("obv", "fr", "duh"),
        "about" to listOf("abt", "bout", "lowkey"),
        "going" to listOf("finna", "boutta", "gonna"),
        "want" to listOf("wanna", "finna", "tryna"),
        "trying" to listOf("tryna", "locked in", "cooking"),
        "think" to listOf("tbh", "ngl", "imo"),
        "opinion" to listOf("hot take", "valid take", "imo"),
        "food" to listOf("bussin", "eats", "fire"),
        "delicious" to listOf("bussin", "fire", "slaps"),
        "music" to listOf("slaps", "banger", "fire"),
        "song" to listOf("banger", "slaps", "peak"),
        "look" to listOf("peep", "fit check", "vibe"),
        "sorry" to listOf("mb", "my bad", "oops"),
        "thanks" to listOf("ty", "tysm", "appreciate u"),
        "please" to listOf("pls", "plz", "begging"),
        "message" to listOf("dm", "hmu", "ping"),
        "ignore" to listOf("ghost", "ghosting", "mute"),
        "ignored" to listOf("ghosted", "left on read", "cooked"),
        "lazy" to listOf("bed rotting", "rotting", "afk"),
        "scrolling" to listOf("doomscrolling", "chronically online", "brainrot"),
        "obsessed" to listOf("parasocial", "living rent free", "down bad"),
        "desperate" to listOf("down bad", "simp", "glazing"),
        "popular" to listOf("viral", "clout", "mainstream"),
        "easy" to listOf("ez", "light work", "free"),
        "hard" to listOf("cooked", "crazy work", "sweaty"),
        "respect" to listOf("aura", "valid", "real"),
        "serious" to listOf("deadass", "standing on business", "locked in"),
        "relax" to listOf("chill", "touch grass", "vibe"),
        "outside" to listOf("touch grass", "irl", "outside"),
        "real" to listOf("fr", "realest", "valid"),
        "throw" to listOf("yeet", "fumble", "choke"),
    )

    private val SLANG_VOCAB: List<String> = listOf(
        "fr", "frfr", "ngl", "tbh", "icl", "pmo", "ts", "rn", "wdym", "iykyk", "imo", "imho", "smh",
        "mb", "ty", "tysm", "abt", "cuz", "bc", "idk", "idc", "lmao", "lmfao", "omg", "brb", "gtg",
        "ttyl", "wyd", "wya", "hmu", "omw", "fyi", "fomo", "irl", "pov", "tldr", "ootd", "grwm", "fyp",
        "oomf", "moots", "afk", "gg", "ggs", "ez", "op", "ong",
        "lowkey", "highkey", "deadass", "no cap", "cap", "capping", "bet", "say less", "aight", "nah",
        "bruh", "bro", "fam", "twin", "bestie", "pookie", "homie", "dawg", "gang", "chat",
        "cooked", "cooking", "let him cook", "let her cook", "locked in", "crashing out", "crashout",
        "aura", "aura farming", "aura debt", "rizz", "rizzler", "unspoken rizz",
        "peak", "mid", "fire", "goated", "goat", "bussin", "slaps", "banger", "valid", "real", "realest",
        "facts", "fax", "based", "real talk", "no shot", "no lies detected", "preach",
        "delulu", "solulu", "delulu is the solulu", "copium", "hopium",
        "unhinged", "diabolical", "devious", "menace", "wildin", "tweaking", "trippin", "feral",
        "pressed", "salty", "savage", "cold", "crazy work", "diabolical work", "light work",
        "ate", "ate and left no crumbs", "slay", "serving", "cleared", "devoured", "glow up", "periodt", "mother",
        "cringe", "ick", "sus", "shady", "npc", "ratio", "ratioed", "washed", "fumbled", "fumble", "choked",
        "glazing", "glazer", "simp", "hater", "clout", "clout chasing", "performative",
        "vibe", "vibe check", "vibing", "aesthetic", "era", "core", "coded", "pilled",
        "main character", "side character", "canon event", "roman empire", "rent free", "living rent free",
        "tea", "spill the tea", "lore", "deep lore", "plot twist", "side eye", "bombastic side eye",
        "red flag", "green flag", "beige flag", "ghosting", "ghosted", "breadcrumbing", "situationship",
        "talking stage", "soft launch", "hard launch", "gaslight", "gatekeep", "girlboss", "love bombing", "trauma dump",
        "drip", "fit", "fit check", "clean", "fresh", "boujee", "extra", "flex", "flexing", "motion", "bag", "bread",
        "finna", "boutta", "prolly", "gonna", "wanna", "gotta", "tryna", "peep", "peeped",
        "im dead", "crying", "screaming", "sheesh", "yeet", "dip", "dipping", "bounce", "pull up", "slide",
        "touch grass", "be fr", "be so fr", "aint no way", "hol up", "brainrot", "sigma", "skibidi",
        "mewing", "looksmaxxing", "big brain", "smooth brain", "hits different", "understood the assignment",
        "its giving", "giving", "not me", "literally me", "type beat", "on god", "stand on business", "standing on business",
        "clock it", "clocked", "caught in 4k", "down bad", "built different", "generational", "absolute cinema",
        "we are so back", "joever", "chefs kiss", "massive W", "common L", "rare W", "take the L",
        "hot take", "valid take", "skill issue", "rage quit", "clutch", "carried", "nerfed", "buffed", "meta",
        "chronically online", "doomscrolling", "bed rotting", "rotting", "parasocial",
        "girl math", "boy math", "very demure", "very mindful", "brat", "nonchalant", "chalant",
    )

    private val SLANG_SET: Set<String> = SLANG_VOCAB.map { it.lowercase() }.toSet()

    private val NEXT_WORDS: Map<String, List<String>> = mapOf(
        "no" to listOf("cap", "shot", "way"),
        "be" to listOf("fr", "so fr", "real"),
        "so" to listOf("fr", "cooked", "real"),
        "let" to listOf("him cook", "me cook", "her cook"),
        "bro" to listOf("fr", "is cooked", "nah"),
        "bruh" to listOf("fr", "nah", "moment"),
        "this" to listOf("is peak", "slaps", "hits different"),
        "that" to listOf("is crazy", "was peak", "lowkey"),
        "im" to listOf("dead", "cooked", "crying"),
        "i'm" to listOf("dead", "cooked", "crying"),
        "its" to listOf("giving", "peak", "joever"),
        "it's" to listOf("giving", "peak", "joever"),
        "say" to listOf("less", "fr", "word"),
        "on" to listOf("god", "fr", "point"),
        "main" to listOf("character", "vibe", "era"),
        "side" to listOf("eye", "character", "quest"),
        "touch" to listOf("grass", "base"),
        "rent" to listOf("free"),
        "canon" to listOf("event", "lore"),
        "roman" to listOf("empire"),
        "aura" to listOf("farming", "debt", "+1000"),
        "locked" to listOf("in"),
        "crashing" to listOf("out"),
        "vibe" to listOf("check"),
        "fit" to listOf("check"),
        "red" to listOf("flag", "flags"),
        "green" to listOf("flag", "flags"),
        "beige" to listOf("flag", "flags"),
        "lowkey" to listOf("fire", "valid", "cooked"),
        "highkey" to listOf("fire", "peak", "cooked"),
        "deadass" to listOf("bro", "fr", "tho"),
        "ngl" to listOf("bro", "lowkey", "this"),
        "tbh" to listOf("bro", "lowkey", "fr"),
        "icl" to listOf("bro", "ts", "lowkey"),
        "fr" to listOf("tho", "no cap", "bro"),
        "ate" to listOf("and left no crumbs", "that"),
        "not" to listOf("me", "gonna lie"),
        "aint" to listOf("no way"),
        "ain't" to listOf("no way"),
        "we" to listOf("are so back", "are cooked", "locked in"),
        "you" to listOf("cooked", "ate", "valid"),
        "u" to listOf("cooked", "good", "valid"),
        "my" to listOf("roman empire", "bad", "era"),
        "absolute" to listOf("cinema", "peak"),
        "crazy" to listOf("work"),
        "diabolical" to listOf("work"),
        "light" to listOf("work"),
        "skill" to listOf("issue"),
        "caught" to listOf("in 4k"),
        "down" to listOf("bad"),
        "built" to listOf("different"),
        "standing" to listOf("on business"),
        "stand" to listOf("on business"),
        "clock" to listOf("it", "that"),
        "spill" to listOf("the tea"),
        "deep" to listOf("lore"),
        "soft" to listOf("launch"),
        "hard" to listOf("launch"),
        "talking" to listOf("stage"),
        "love" to listOf("bombing"),
        "trauma" to listOf("dump"),
        "clout" to listOf("chasing"),
        "bed" to listOf("rotting"),
        "girl" to listOf("math"),
        "boy" to listOf("math"),
        "very" to listOf("demure", "mindful"),
        "big" to listOf("brain"),
        "smooth" to listOf("brain"),
        "common" to listOf("L", "W"),
        "massive" to listOf("W", "L"),
        "rare" to listOf("W", "L"),
        "hot" to listOf("take"),
        "valid" to listOf("take"),
        "delulu" to listOf("is the solulu"),
        "chronically" to listOf("online"),
        "rage" to listOf("quit"),
        "type" to listOf("beat"),
        "hits" to listOf("different"),
        "understood" to listOf("the assignment"),
        "pull" to listOf("up"),
        "hol" to listOf("up"),
        "glow" to listOf("up"),
        "pack" to listOf("it up"),
        "left" to listOf("on read", "no crumbs"),
        "got" to listOf("motion"),
        "living" to listOf("rent free"),
    )

    fun suggestForEnglish(typed: String, baseEnglish: WordSuggestions, limit: Int = 3): WordSuggestions {
        if (typed.isEmpty()) return baseEnglish
        val lower = typed.lowercase()
        val isKnownSlang = lower in SLANG_SET
        val vibeMatches = VIBE_UPGRADES[lower]?.filterNot { it.equals(typed, ignoreCase = true) }.orEmpty()

        if (vibeMatches.isEmpty() && !isKnownSlang) return baseEnglish

        val autoCorrect = if (isKnownSlang) null else baseEnglish.autoCorrect
        val merged = LinkedHashSet<String>()
        if (autoCorrect != null) {
            merged.add(autoCorrect)
            vibeMatches.take(1).forEach { merged.add(it) }
            baseEnglish.candidates.forEach { if (merged.size < limit) merged.add(it) }
        } else {
            vibeMatches.take(2).forEach { merged.add(it) }
            baseEnglish.candidates.forEach { if (merged.size < limit) merged.add(it) }
            vibeMatches.forEach { if (merged.size < limit) merged.add(it) }
        }

        return baseEnglish.copy(
            candidates = merged.take(limit),
            autoCorrect = autoCorrect,
            typedIsKnown = baseEnglish.typedIsKnown || isKnownSlang,
        )
    }

    fun autocompleteForGenZ(typed: String, baseEnglish: WordSuggestions, limit: Int = 3): WordSuggestions {
        if (typed.isEmpty()) return WordSuggestions.EMPTY
        val lower = typed.lowercase()
        val isKnownSlang = lower in SLANG_SET

        val vibeMatches = VIBE_UPGRADES[lower]?.filterNot { it.equals(typed, ignoreCase = true) }.orEmpty()
        val prefixMatches = ArrayList<String>()
        for (word in SLANG_VOCAB) {
            if (word.startsWith(lower) && word != lower) {
                prefixMatches.add(word)
                if (prefixMatches.size >= limit + 1) break
            }
        }

        val merged = LinkedHashSet<String>()
        prefixMatches.forEach { if (merged.size < limit) merged.add(it) }
        vibeMatches.forEach { if (merged.size < limit) merged.add(it) }

        val userAllLower = typed.all { !it.isUpperCase() }
        for (c in baseEnglish.candidates) {
            if (merged.size >= limit) break
            val candidate = if (userAllLower) c.lowercase() else c
            if (candidate != typed) merged.add(candidate)
        }

        val autoComplete: String? = if (!isKnownSlang && !baseEnglish.typedIsKnown && typed.length >= 3) {
            prefixMatches.firstOrNull()
        } else {
            null
        }

        return WordSuggestions(
            typed = typed,
            candidates = merged.take(limit),
            autoCorrect = autoComplete,
            typedIsKnown = baseEnglish.typedIsKnown || isKnownSlang,
            emoji = emptyList(),
        )
    }

    fun blendNextWords(previous: String?, baseNext: List<String>, limit: Int = 3): List<String> {
        val prev = previous?.lowercase()?.trim()
        if (prev.isNullOrEmpty()) return baseNext
        val genZNext = NEXT_WORDS[prev] ?: return baseNext

        val merged = LinkedHashSet<String>()
        genZNext.take(1).forEach { merged.add(it) }
        baseNext.take(1).forEach { merged.add(it) }
        genZNext.drop(1).forEach { if (merged.size < limit) merged.add(it) }
        baseNext.drop(1).forEach { if (merged.size < limit) merged.add(it) }
        return merged.take(limit)
    }
}
