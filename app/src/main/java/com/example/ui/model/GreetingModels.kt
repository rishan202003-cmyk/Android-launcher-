package com.example.ui.model

data class GreetingLanguage(
  val id: String,
  val languageName: String,
  val nativeLabel: String,
  val greetingWord: String,
  val worldWord: String,
  val pronunciation: String,
  val punctuationEnd: String = "!",
  val isRtl: Boolean = false,
) {
  fun formatGreeting(recipient: String?): String {
    val target = recipient?.trim().takeUnless { it.isNullOrEmpty() } ?: worldWord
    return "$greetingWord, $target$punctuationEnd"
  }
}

val SupportedGreetings: List<GreetingLanguage> = listOf(
  GreetingLanguage(
    id = "en",
    languageName = "English",
    nativeLabel = "English",
    greetingWord = "Hello",
    worldWord = "World",
    pronunciation = "huh-LOH",
  ),
  GreetingLanguage(
    id = "es",
    languageName = "Spanish",
    nativeLabel = "Español",
    greetingWord = "¡Hola",
    worldWord = "Mundo",
    pronunciation = "OH-lah",
  ),
  GreetingLanguage(
    id = "fr",
    languageName = "French",
    nativeLabel = "Français",
    greetingWord = "Bonjour",
    worldWord = "le monde",
    pronunciation = "bohn-ZHOOR",
  ),
  GreetingLanguage(
    id = "ja",
    languageName = "Japanese",
    nativeLabel = "日本語",
    greetingWord = "こんにちは",
    worldWord = "世界",
    pronunciation = "kohn-nee-chee-wah",
    punctuationEnd = "！",
  ),
  GreetingLanguage(
    id = "hi",
    languageName = "Hindi",
    nativeLabel = "हिन्दी",
    greetingWord = "नमस्ते",
    worldWord = "दुनिया",
    pronunciation = "nuh-mus-TAY",
  ),
  GreetingLanguage(
    id = "ko",
    languageName = "Korean",
    nativeLabel = "한국어",
    greetingWord = "안녕하세요",
    worldWord = "세상아",
    pronunciation = "ahn-nyung-hah-seh-yo",
  ),
  GreetingLanguage(
    id = "sw",
    languageName = "Swahili",
    nativeLabel = "Kiswahili",
    greetingWord = "Habari",
    worldWord = "Dunia",
    pronunciation = "hah-BAH-ree",
  ),
  GreetingLanguage(
    id = "ar",
    languageName = "Arabic",
    nativeLabel = "العربية",
    greetingWord = "مرحباً",
    worldWord = "بالعالم",
    pronunciation = "mar-HA-ban",
    isRtl = true,
  ),
)

data class HelloWorldUiState(
  val selectedLanguage: GreetingLanguage = SupportedGreetings.first(),
  val customName: String = "",
  val waveCount: Int = 0,
  val wavePulseId: Int = 0,
  val showPersonalizeDialog: Boolean = false,
  val darkModeOverride: Boolean? = null,
)
