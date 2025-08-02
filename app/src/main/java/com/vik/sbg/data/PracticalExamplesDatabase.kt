package com.vik.sbg.data

import com.vik.sbg.domain.model.ExampleCategory
import com.vik.sbg.domain.model.ShlokExample

object PracticalExamplesDatabase {
    
    fun getPracticalMeaningForShlok(chapter: Int, shlokNumber: Int): String {
        return when {
            chapter == 1 && shlokNumber == 1 -> "जब हम किसी महत्वपूर्ण निर्णय के सामने होते हैं, तो हमारे मन में अनेक प्रश्न उठते हैं। यह श्लोक हमें सिखाता है कि किसी भी स्थिति में सही जानकारी प्राप्त करना कितना महत्वपूर्ण है।"
            chapter == 1 && shlokNumber == 2 -> "जब हम किसी चुनौती का सामना करते हैं, तो हमें अपने गुरु या मार्गदर्शक की सलाह लेनी चाहिए। यह श्लोक हमें सिखाता है कि कठिन समय में अनुभवी लोगों की सलाह कितनी महत्वपूर्ण होती है।"
            chapter == 1 && shlokNumber == 3 -> "यह श्लोक हमें सिखाता है कि हमारे शिष्य या छात्र भी हमसे बेहतर हो सकते हैं। यह गुरु-शिष्य के संबंध की सुंदरता को दर्शाता है।"
            chapter == 1 && shlokNumber == 4 -> "हर व्यक्ति में कुछ विशेष गुण होते हैं। हमें दूसरों के गुणों को पहचानना और उनका सम्मान करना चाहिए।"
            chapter == 1 && shlokNumber == 5 -> "विविधता में एकता का संदेश। अलग-अलग लोगों के साथ मिलकर काम करने से बड़े लक्ष्य प्राप्त किए जा सकते हैं।"
            chapter == 1 && shlokNumber == 6 -> "युवा पीढ़ी की ऊर्जा और क्षमताओं को पहचानना महत्वपूर्ण है। उन्हें अवसर देना चाहिए।"
            chapter == 1 && shlokNumber == 7 -> "अपनी टीम के सदस्यों का परिचय और उनकी क्षमताओं को जानना महत्वपूर्ण है।"
            chapter == 1 && shlokNumber == 8 -> "अनुभवी लोगों की मौजूदगी टीम को मजबूत बनाती है। उनका सम्मान करना चाहिए।"
            chapter == 1 && shlokNumber == 9 -> "समर्पित लोगों की टीम सबसे मजबूत होती है। जब लोग अपना सर्वस्व समर्पित करते हैं।"
            chapter == 1 && shlokNumber == 10 -> "हर टीम की अपनी ताकत होती है। हमें अपनी कमजोरियों को पहचानना और ताकतों को बढ़ाना चाहिए।"
            chapter == 2 && shlokNumber == 47 -> "यह श्लोक हमें सिखाता है कि हमें अपने कर्म पर ध्यान देना चाहिए, फल पर नहीं। जब हम सिर्फ परिणाम के बारे में सोचते हैं, तो हम तनाव में आ जाते हैं।"
            chapter == 3 && shlokNumber == 35 -> "हर व्यक्ति का अपना स्वभाव होता है। हमें दूसरों को अपने अनुसार बदलने की कोशिश नहीं करनी चाहिए।"
            chapter == 4 && shlokNumber == 11 -> "जैसे-जैसे लोग भगवान की ओर मुड़ते हैं, वैसे-वैसे भगवान भी उनकी ओर मुड़ते हैं। यह श्लोक हमें सिखाता है कि हमारी सोच और कर्म हमारे जीवन को निर्धारित करते हैं।"
            else -> "इस श्लोक का व्यावहारिक अर्थ यह है कि हमें अपने जीवन में धर्म के मार्ग पर चलना चाहिए और अपने कर्तव्यों का पालन करना चाहिए।"
        }
    }
    
    fun getExamplesForShlok(chapter: Int, shlokNumber: Int): List<ShlokExample> {
        val examples = when {
            chapter == 1 && shlokNumber == 1 -> listOf(
                ShlokExample(
                    title = "कार्यस्थल में निर्णय लेते समय",
                    description = "जब आप कार्यालय में किसी महत्वपूर्ण प्रोजेक्ट के बारे में निर्णय ले रहे हों, तो पहले सभी तथ्यों को जानें। जैसे धृतराष्ट्र ने संजय से पूछा कि क्या हो रहा है, वैसे ही आप भी सही जानकारी प्राप्त करें।",
                    category = ExampleCategory.PROFESSIONAL_LIFE
                ),
                ShlokExample(
                    title = "पारिवारिक मुद्दों में",
                    description = "जब परिवार में कोई विवाद हो, तो पहले सभी पक्षों की बात सुनें। बिना जानकारी के कोई निर्णय न लें।",
                    category = ExampleCategory.RELATIONSHIPS
                )
            )
            chapter == 1 && shlokNumber == 2 -> listOf(
                ShlokExample(
                    title = "व्यवसाय में सलाह लेना",
                    description = "जब आप कोई नया व्यवसाय शुरू कर रहे हों, तो अनुभवी उद्यमियों से सलाह लें। उनका अनुभव आपकी यात्रा को आसान बना सकता है।",
                    category = ExampleCategory.PROFESSIONAL_LIFE
                ),
                ShlokExample(
                    title = "शैक्षिक निर्णय",
                    description = "कैरियर के चुनाव में अपने शिक्षकों और काउंसलर्स की सलाह लें। उनका मार्गदर्शन आपको सही दिशा दिखा सकता है।",
                    category = ExampleCategory.PERSONAL_LIFE
                )
            )
            chapter == 1 && shlokNumber == 3 -> listOf(
                ShlokExample(
                    title = "शिक्षक-छात्र संबंध",
                    description = "एक अच्छा शिक्षक वह है जो अपने छात्रों की सफलता से खुश होता है। जब आपका छात्र आपसे बेहतर प्रदर्शन करे, तो उस पर गर्व करें।",
                    category = ExampleCategory.LEADERSHIP
                ),
                ShlokExample(
                    title = "कार्यस्थल में टीम लीडरशिप",
                    description = "एक अच्छा लीडर वह है जो अपनी टीम के सदस्यों को आगे बढ़ने में मदद करता है। उनकी सफलता में अपनी सफलता देखें।",
                    category = ExampleCategory.PROFESSIONAL_LIFE
                )
            )
            chapter == 1 && shlokNumber == 4 -> listOf(
                ShlokExample(
                    title = "टीम में विविधता",
                    description = "हर सदस्य की अलग-अलग क्षमताएं होती हैं। उन्हें पहचानें और उनका उपयोग करें।",
                    category = ExampleCategory.PROFESSIONAL_LIFE
                ),
                ShlokExample(
                    title = "परिवार में सदस्यों की भूमिका",
                    description = "हर सदस्य का अपना योगदान होता है। सभी की भूमिका महत्वपूर्ण है।",
                    category = ExampleCategory.RELATIONSHIPS
                )
            )
            chapter == 1 && shlokNumber == 5 -> listOf(
                ShlokExample(
                    title = "विभिन्न संस्कृतियों का सम्मान",
                    description = "अलग-अलग पृष्ठभूमि के लोगों के साथ काम करते समय उनकी संस्कृति का सम्मान करें।",
                    category = ExampleCategory.RELATIONSHIPS
                ),
                ShlokExample(
                    title = "विविध विचारों का लाभ",
                    description = "अलग-अलग दृष्टिकोण से समस्याओं का समाधान मिलता है।",
                    category = ExampleCategory.DECISION_MAKING
                )
            )
            chapter == 2 && shlokNumber == 47 -> listOf(
                ShlokExample(
                    title = "परीक्षा की तैयारी",
                    description = "परीक्षा में अच्छे अंक लाने के बजाय, पढ़ाई पर ध्यान दें। जब आप सीखने पर ध्यान देते हैं, तो अंक अपने आप अच्छे आते हैं।",
                    category = ExampleCategory.PERSONAL_LIFE
                ),
                ShlokExample(
                    title = "व्यवसाय में सफलता",
                    description = "लाभ कमाने के बजाय, ग्राहकों की सेवा पर ध्यान दें। जब आप अच्छी सेवा देते हैं, तो लाभ अपने आप आता है।",
                    category = ExampleCategory.PROFESSIONAL_LIFE
                )
            )
            chapter == 3 && shlokNumber == 35 -> listOf(
                ShlokExample(
                    title = "पारिवारिक संबंध",
                    description = "हर सदस्य का अपना स्वभाव होता है। उन्हें बदलने की कोशिश न करें, बल्कि उनके गुणों को समझें।",
                    category = ExampleCategory.RELATIONSHIPS
                ),
                ShlokExample(
                    title = "टीम में काम करना",
                    description = "हर सहकर्मी का अपना तरीका होता है। उन्हें अपने अनुसार बदलने की कोशिश न करें।",
                    category = ExampleCategory.PROFESSIONAL_LIFE
                )
            )
            else -> listOf(
                ShlokExample(
                    title = "दैनिक जीवन में",
                    description = "हर दिन अपने कर्तव्यों का पालन करें और धर्म के मार्ग पर चलें।",
                    category = ExampleCategory.DAILY_CHALLENGES
                )
            )
        }
        
        // Ensure all examples have valid data
        return examples.map { example ->
            ShlokExample(
                title = example.title.ifEmpty { "उदाहरण" },
                description = example.description.ifEmpty { "व्यावहारिक उदाहरण" },
                category = example.category
            )
        }
    }
    
    fun getLifeLessonsForShlok(chapter: Int, shlokNumber: Int): List<String> {
        return when {
            chapter == 1 && shlokNumber == 1 -> listOf(
                "सही जानकारी के बिना कोई निर्णय न लें",
                "किसी भी स्थिति में पहले तथ्यों को समझें",
                "अपने कर्तव्य के प्रति जागरूक रहें"
            )
            chapter == 1 && shlokNumber == 2 -> listOf(
                "कठिन समय में अनुभवी लोगों की सलाह लें",
                "अपने गुरु का सम्मान करें",
                "चुनौतियों का सामना बुद्धिमानी से करें"
            )
            chapter == 1 && shlokNumber == 3 -> listOf(
                "अपने शिष्यों की सफलता पर गर्व करें",
                "दूसरों को आगे बढ़ने में मदद करें",
                "विनम्रता से सीखें और सिखाएं"
            )
            chapter == 1 && shlokNumber == 4 -> listOf(
                "दूसरों के गुणों को पहचानें",
                "विविधता का सम्मान करें",
                "सभी की योग्यता को महत्व दें"
            )
            chapter == 1 && shlokNumber == 5 -> listOf(
                "एकता में विविधता को स्वीकार करें",
                "अलग-अलग लोगों के साथ मिलकर काम करें",
                "सभी का योगदान महत्वपूर्ण है"
            )
            chapter == 2 && shlokNumber == 47 -> listOf(
                "कर्म पर ध्यान दें, फल पर नहीं",
                "अपना काम पूरी लगन से करें",
                "परिणाम की चिंता न करें"
            )
            chapter == 3 && shlokNumber == 35 -> listOf(
                "दूसरों को अपने अनुसार बदलने की कोशिश न करें",
                "हर व्यक्ति के स्वभाव का सम्मान करें",
                "विविधता को स्वीकार करें"
            )
            else -> listOf(
                "धर्म के मार्ग पर चलें",
                "अपने कर्तव्यों का पालन करें",
                "दूसरों की भलाई के लिए काम करें"
            )
        }
    }
} 