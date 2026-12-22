package com.example.model

/**
 * Structured representation of a single chat message.
 *
 * Predefined sample messages include an offline Telugu translation.
 * Newly composed user messages leave [teluguText] null so translation is optional.
 */
data class ChatMessage(
    val id: String,
    val sender: String,
    val englishText: String,
    val teluguText: String? = null,
    val isFromMe: Boolean,
    val timestamp: String,
    val isTranslated: Boolean = false,
) {
    val hasTranslation: Boolean
        get() = !teluguText.isNullOrBlank()

    val displayedText: String
        get() = if (isTranslated && hasTranslation) teluguText!! else englishText
}

/** Predefined offline sample conversation required for Mini Chat. */
object SampleMessages {
    val initial: List<ChatMessage> = listOf(
        ChatMessage(
            id = "msg_1",
            sender = "Ravi",
            englishText = "Good morning!",
            teluguText = "శుభోదయం!",
            isFromMe = false,
            timestamp = "09:41 AM",
        ),
        ChatMessage(
            id = "msg_2",
            sender = "Me",
            englishText = "How are you?",
            teluguText = "మీరు ఎలా ఉన్నారు?",
            isFromMe = true,
            timestamp = "09:42 AM",
        ),
        ChatMessage(
            id = "msg_3",
            sender = "Ravi",
            englishText = "I am fine, thank you.",
            teluguText = "నేను బాగున్నాను, ధన్యవాదాలు.",
            isFromMe = false,
            timestamp = "09:43 AM",
        ),
        ChatMessage(
            id = "msg_4",
            sender = "Ravi",
            englishText = "Are you coming to the meeting?",
            teluguText = "మీరు సమావేశానికి వస్తున్నారా?",
            isFromMe = false,
            timestamp = "09:44 AM",
        ),
        ChatMessage(
            id = "msg_5",
            sender = "Me",
            englishText = "Yes, I will be there at 10.",
            teluguText = "అవును, నేను 10 గంటలకు అక్కడ ఉంటాను.",
            isFromMe = true,
            timestamp = "09:45 AM",
        ),
    )
}
