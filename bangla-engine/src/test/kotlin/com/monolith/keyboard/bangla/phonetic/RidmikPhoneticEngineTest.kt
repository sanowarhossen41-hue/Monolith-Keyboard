package com.monolith.keyboard.bangla.phonetic

import org.junit.Assert.assertEquals
import org.junit.Test

class RidmikPhoneticEngineTest {

    @Test fun `core Ridmik phonetic words and conjuncts`() {
        assertEquals("আমি", RidmikPhoneticEngine.convert("ami"))
        assertEquals("আমার", RidmikPhoneticEngine.convert("amar"))
        assertEquals("বাংলা", RidmikPhoneticEngine.convert("bangla"))
        assertEquals("ভালবাসি", RidmikPhoneticEngine.convert("bhalobasi"))
        assertEquals("ভালোবাসি", RidmikPhoneticEngine.convert("bhalObasi"))
        assertEquals("আমিও", RidmikPhoneticEngine.convert("amio"))
        assertEquals("ক্ষ", RidmikPhoneticEngine.convert("kkh"))
        assertEquals("জ্ঞ", RidmikPhoneticEngine.convert("gg"))
        assertEquals("ঞ্জ", RidmikPhoneticEngine.convert("nj"))
        assertEquals("প্র", RidmikPhoneticEngine.convert("pr"))
        assertEquals("ব্য", RidmikPhoneticEngine.convert("by"))
        assertEquals("কর্ম", RidmikPhoneticEngine.convert("korrm"))
        assertEquals("র\u200d্য", RidmikPhoneticEngine.convert("ry"))
    }

    @Test fun `Ridmik-specific shortcuts not in desktop Avro`() {
        assertEquals("ৎ", RidmikPhoneticEngine.convert("TH"))
        assertEquals("হঠাৎ", RidmikPhoneticEngine.convert("hoThaTH"))
        assertEquals("\u09CD\u200c", RidmikPhoneticEngine.convert("hs"))
        assertEquals("চাঁদ", RidmikPhoneticEngine.convert("cacbd"))
        assertEquals("আঁ", RidmikPhoneticEngine.convert("acb"))
        assertEquals("আঁ", RidmikPhoneticEngine.convert("avv"))
        assertEquals("আঁ", RidmikPhoneticEngine.convert("aqq"))
        assertEquals("ঃ", RidmikPhoneticEngine.convert("vvv"))
        assertEquals("য়", RidmikPhoneticEngine.convert("y"))
        assertEquals("ওয়া", RidmikPhoneticEngine.convert("wa"))
    }

    @Test fun `Ridmik digits and punctuation`() {
        assertEquals("২০২৬", RidmikPhoneticEngine.convert("2026"))
        assertEquals("আমি।", RidmikPhoneticEngine.convert("ami."))
        assertEquals("আমি।", RidmikPhoneticEngine.convert("ami|"))
        assertEquals("৳১০০", RidmikPhoneticEngine.convert("$100"))
    }
}
