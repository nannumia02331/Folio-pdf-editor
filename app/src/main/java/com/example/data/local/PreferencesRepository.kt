package com.example.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AudioBarPosition
import com.example.model.CommentBadgeColors
import com.example.model.CommentIconStyle
import com.example.model.CompressionPreset
import com.example.model.CustomStampItem
import com.example.model.DefaultCustomStamps
import com.example.model.DefaultNoteBoxStyles
import com.example.model.NoteBoxStyle
import com.example.model.ReadingTheme
import com.example.model.ThemeMode
import com.example.model.VoiceBadgeColors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.folioDataStore: DataStore<Preferences> by preferencesDataStore(name = "foliopdf_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val defaultReadingTheme: ReadingTheme = ReadingTheme.PAPER,
    val defaultCompression: CompressionPreset = CompressionPreset.BALANCED,
    val defaultCommentIcon: CommentIconStyle = CommentIconStyle.CHAT_BUBBLE,
    val defaultCommentColorArgb: Long = CommentBadgeColors.first(),
    val defaultCommentSizeRatio: Float = 0.062f,
    val defaultCommentShowCircle: Boolean = true,
    val defaultVoiceColorArgb: Long = VoiceBadgeColors.first(),
    val defaultVoiceSizeRatio: Float = 0.09f,
    val defaultVoiceShowCircle: Boolean = true,
    val audioBarPosition: AudioBarPosition = AudioBarPosition.RIGHT,
    val defaultTextFontPath: String = "",
    val defaultCommentFontPath: String = "",
    val toolbarOrder: List<String> = emptyList(),
    val lastReadPages: Map<String, Int> = emptyMap(),
    val stamps: List<CustomStampItem> = DefaultCustomStamps,
    val noteBoxStyles: List<NoteBoxStyle> = DefaultNoteBoxStyles,
    val activeNoteBoxStyleId: String = DefaultNoteBoxStyles.first().id,
    val hasPin: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = ""
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val READING_THEME = stringPreferencesKey("reading_theme")
        val COMPRESSION = stringPreferencesKey("compression")
        val COMMENT_ICON = stringPreferencesKey("comment_icon")
        val COMMENT_COLOR = longPreferencesKey("comment_color")
        val COMMENT_SIZE = floatPreferencesKey("comment_size_ratio")
        val COMMENT_SHOW_CIRCLE = booleanPreferencesKey("comment_show_circle")
        val VOICE_COLOR = longPreferencesKey("voice_color")
        val VOICE_SIZE = floatPreferencesKey("voice_size_ratio")
        val VOICE_SHOW_CIRCLE = booleanPreferencesKey("voice_show_circle")
        val AUDIO_BAR_POSITION = stringPreferencesKey("audio_bar_position")
        val TEXT_FONT_PATH = stringPreferencesKey("text_font_path")
        val COMMENT_FONT_PATH = stringPreferencesKey("comment_font_path")
        val TOOLBAR_ORDER = stringPreferencesKey("toolbar_order")
        val LAST_READ_PAGES = stringPreferencesKey("last_read_pages")
        val CUSTOM_STAMPS_JSON = stringPreferencesKey("custom_stamps_json")
        val NOTE_BOX_STYLES_JSON = stringPreferencesKey("note_box_styles_json")
        val ACTIVE_NOTE_BOX_STYLE_ID = stringPreferencesKey("active_note_box_style_id")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
    }

    val preferencesFlow: Flow<UserPreferences> = context.folioDataStore.data.map { prefs ->
        val hash = prefs[Keys.PIN_HASH].orEmpty()
        val salt = prefs[Keys.PIN_SALT].orEmpty()
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.ENGLISH,
            defaultReadingTheme = prefs[Keys.READING_THEME]?.let { runCatching { ReadingTheme.valueOf(it) }.getOrNull() }
                ?: ReadingTheme.PAPER,
            defaultCompression = prefs[Keys.COMPRESSION]?.let { runCatching { CompressionPreset.valueOf(it) }.getOrNull() }
                ?: CompressionPreset.BALANCED,
            defaultCommentIcon = CommentIconStyle.fromName(prefs[Keys.COMMENT_ICON]),
            defaultCommentColorArgb = prefs[Keys.COMMENT_COLOR] ?: CommentBadgeColors.first(),
            defaultCommentSizeRatio = (prefs[Keys.COMMENT_SIZE] ?: 0.062f).coerceIn(0.022f, 0.18f),
            defaultCommentShowCircle = prefs[Keys.COMMENT_SHOW_CIRCLE] ?: true,
            defaultVoiceColorArgb = prefs[Keys.VOICE_COLOR] ?: VoiceBadgeColors.first(),
            defaultVoiceSizeRatio = (prefs[Keys.VOICE_SIZE] ?: 0.09f).coerceIn(0.028f, 0.28f),
            defaultVoiceShowCircle = prefs[Keys.VOICE_SHOW_CIRCLE] ?: true,
            audioBarPosition = AudioBarPosition.fromName(prefs[Keys.AUDIO_BAR_POSITION]),
            defaultTextFontPath = prefs[Keys.TEXT_FONT_PATH].orEmpty(),
            defaultCommentFontPath = prefs[Keys.COMMENT_FONT_PATH].orEmpty(),
            toolbarOrder = prefs[Keys.TOOLBAR_ORDER]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                .orEmpty(),
            lastReadPages = decodeLastReadPages(prefs[Keys.LAST_READ_PAGES]),
            stamps = prefs[Keys.CUSTOM_STAMPS_JSON]?.let { decodeStamps(it) } ?: DefaultCustomStamps,
            noteBoxStyles = prefs[Keys.NOTE_BOX_STYLES_JSON]?.let { decodeNoteBoxStyles(it) }
                ?.takeIf { it.isNotEmpty() } ?: DefaultNoteBoxStyles,
            activeNoteBoxStyleId = prefs[Keys.ACTIVE_NOTE_BOX_STYLE_ID]
                ?.takeIf { it.isNotBlank() } ?: DefaultNoteBoxStyles.first().id,
            hasPin = hash.isNotBlank() && salt.isNotBlank(),
            pinHash = hash,
            pinSalt = salt
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.folioDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.folioDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setDefaultReadingTheme(theme: ReadingTheme) {
        context.folioDataStore.edit { it[Keys.READING_THEME] = theme.name }
    }

    suspend fun setDefaultCompression(preset: CompressionPreset) {
        context.folioDataStore.edit { it[Keys.COMPRESSION] = preset.name }
    }

    suspend fun setDefaultCommentIcon(icon: CommentIconStyle) {
        context.folioDataStore.edit { it[Keys.COMMENT_ICON] = icon.name }
    }

    suspend fun setDefaultCommentColor(colorArgb: Long) {
        context.folioDataStore.edit { it[Keys.COMMENT_COLOR] = colorArgb }
    }

    suspend fun setDefaultCommentSizeRatio(ratio: Float) {
        context.folioDataStore.edit { it[Keys.COMMENT_SIZE] = ratio.coerceIn(0.022f, 0.18f) }
    }

    suspend fun setDefaultCommentShowCircle(showCircle: Boolean) {
        context.folioDataStore.edit { it[Keys.COMMENT_SHOW_CIRCLE] = showCircle }
    }

    suspend fun setDefaultVoiceColor(colorArgb: Long) {
        context.folioDataStore.edit { it[Keys.VOICE_COLOR] = colorArgb }
    }

    suspend fun setDefaultVoiceSizeRatio(ratio: Float) {
        context.folioDataStore.edit { it[Keys.VOICE_SIZE] = ratio.coerceIn(0.028f, 0.28f) }
    }

    suspend fun setDefaultVoiceShowCircle(showCircle: Boolean) {
        context.folioDataStore.edit { it[Keys.VOICE_SHOW_CIRCLE] = showCircle }
    }

    suspend fun setAudioBarPosition(position: AudioBarPosition) {
        context.folioDataStore.edit { it[Keys.AUDIO_BAR_POSITION] = position.name }
    }

    suspend fun setDefaultTextFontPath(path: String) {
        context.folioDataStore.edit { it[Keys.TEXT_FONT_PATH] = path }
    }

    suspend fun setDefaultCommentFontPath(path: String) {
        context.folioDataStore.edit { it[Keys.COMMENT_FONT_PATH] = path }
    }

    suspend fun setToolbarOrder(order: List<String>) {
        context.folioDataStore.edit {
            it[Keys.TOOLBAR_ORDER] = order.filter { key -> key.isNotBlank() }.joinToString(",")
        }
    }

    suspend fun setLastReadPage(docId: String, pageIndex: Int) {
        if (docId.isBlank()) return
        val safePage = pageIndex.coerceAtLeast(0)
        context.folioDataStore.edit { prefs ->
            val current = decodeLastReadPages(prefs[Keys.LAST_READ_PAGES]).toMutableMap()
            if (current[docId] == safePage) return@edit
            current[docId] = safePage
            val obj = JSONObject()
            current.forEach { (id, idx) -> obj.put(id, idx) }
            prefs[Keys.LAST_READ_PAGES] = obj.toString()
        }
    }

    private fun decodeLastReadPages(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                result[k] = obj.optInt(k, 0).coerceAtLeast(0)
            }
            result
        }.getOrDefault(emptyMap())
    }

    suspend fun saveStamps(stamps: List<CustomStampItem>) {
        val encoded = encodeStamps(stamps)
        context.folioDataStore.edit { it[Keys.CUSTOM_STAMPS_JSON] = encoded }
    }

    suspend fun saveNoteBoxStyles(styles: List<NoteBoxStyle>) {
        val encoded = encodeNoteBoxStyles(styles)
        context.folioDataStore.edit { it[Keys.NOTE_BOX_STYLES_JSON] = encoded }
    }

    suspend fun setActiveNoteBoxStyleId(id: String) {
        context.folioDataStore.edit { it[Keys.ACTIVE_NOTE_BOX_STYLE_ID] = id }
    }

    private fun encodeStamps(stamps: List<CustomStampItem>): String {
        val arr = JSONArray()
        stamps.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("label", s.label)
                    put("text", s.text)
                    put("color", s.colorArgb)
                    put("isImg", s.isImage)
                    put("imgPath", s.imagePath)
                    put("opacity", s.opacity.toDouble())
                }
            )
        }
        return arr.toString()
    }

    private fun decodeStamps(raw: String): List<CustomStampItem> = runCatching {
        val arr = JSONArray(raw)
        val out = mutableListOf<CustomStampItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                CustomStampItem(
                    id = o.optString("id", "stamp_$i"),
                    label = o.optString("label", "Stamp"),
                    text = o.optString("text", ""),
                    colorArgb = o.optLong("color", 0xFF1E7E63L),
                    isImage = o.optBoolean("isImg", false),
                    imagePath = o.optString("imgPath", ""),
                    opacity = o.optDouble("opacity", 1.0).toFloat().coerceIn(0.1f, 1f)
                )
            )
        }
        out
    }.getOrDefault(DefaultCustomStamps)

    private fun encodeNoteBoxStyles(styles: List<NoteBoxStyle>): String {
        val arr = JSONArray()
        styles.forEach { st ->
            arr.put(
                JSONObject().apply {
                    put("id", st.id)
                    put("name", st.name)
                    put("bg", st.bgColorArgb)
                    put("bgEnd", st.bgEndColorArgb)
                    put("border", st.borderColorArgb)
                    put("bw", st.borderWidthDp.toDouble())
                    put("cr", st.cornerRadiusDp.toDouble())
                    put("tc", st.textColorArgb)
                    put("op", st.opacity.toDouble())
                    put("bar", st.showAccentBar)
                    put("sh", st.showShadow)
                    put("bi", st.isBuiltIn)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeNoteBoxStyles(raw: String): List<NoteBoxStyle> = runCatching {
        val arr = JSONArray(raw)
        val out = mutableListOf<NoteBoxStyle>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                NoteBoxStyle(
                    id = o.optString("id", "note_style_$i"),
                    name = o.optString("name", "Style"),
                    bgColorArgb = o.optLong("bg", 0xFFFFFAF0L),
                    bgEndColorArgb = o.optLong("bgEnd", 0xFFFFEFD8L),
                    borderColorArgb = o.optLong("border", 0xFFE05219L),
                    borderWidthDp = o.optDouble("bw", 1.6).toFloat().coerceIn(0f, 5f),
                    cornerRadiusDp = o.optDouble("cr", 20.0).toFloat().coerceIn(0f, 36f),
                    textColorArgb = o.optLong("tc", 0xFF1F242DL),
                    opacity = o.optDouble("op", 1.0).toFloat().coerceIn(0.25f, 1f),
                    showAccentBar = o.optBoolean("bar", true),
                    showShadow = o.optBoolean("sh", true),
                    isBuiltIn = o.optBoolean("bi", false)
                )
            )
        }
        out
    }.getOrDefault(DefaultNoteBoxStyles)

    suspend fun setPin(pin: String) {
        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hashB64 = hashPin(pin, saltB64)
        context.folioDataStore.edit {
            it[Keys.PIN_SALT] = saltB64
            it[Keys.PIN_HASH] = hashB64
        }
    }

    suspend fun clearPin() {
        context.folioDataStore.edit {
            it.remove(Keys.PIN_SALT)
            it.remove(Keys.PIN_HASH)
        }
    }

    fun verifyPin(pin: String, prefs: UserPreferences): Boolean {
        if (!prefs.hasPin) return true
        return hashPin(pin, prefs.pinSalt) == prefs.pinHash
    }

    private fun hashPin(pin: String, saltB64: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(Base64.decode(saltB64, Base64.NO_WRAP))
        val digest = md.digest(pin.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(digest, Base64.NO_WRAP)
    }
}
