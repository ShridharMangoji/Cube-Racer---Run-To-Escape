package com.example.core

data class LocalizedLabels(
    val play: String,
    val levels: String,
    val shop: String,
    val settings: String,
    val paused: String,
    val resume: String,
    val restart: String,
    val mainMenu: String,
    val levelSelect: String,
    val garage: String,
    val select: String,
    val selected: String,
    val buy: String,
    val upgrade: String,
    val music: String,
    val sound: String,
    val vibration: String,
    val language: String,
    val quality: String,
    val sensitivity: String,
    val back: String,
    val gameOver: String,
    val levelComplete: String,
    val score: String,
    val coinsEarned: String,
    val bestScore: String,
    val distance: String,
    val retry: String,
    val home: String,
    val nextLevel: String,
    val dailyReward: String,
    val missions: String,
    val resetProgress: String,
    val privacyOptions: String
)

object GameStrings {
    fun get(lang: LanguageOption): LocalizedLabels = when (lang) {
        LanguageOption.EN -> LocalizedLabels(
            "PLAY", "LEVELS", "SHOP", "SETTINGS", "PAUSED", "RESUME", "RESTART",
            "MAIN MENU", "LEVEL SELECT", "CUBE GARAGE", "SELECT", "EQUIPPED", "BUY",
            "UPGRADE", "MUSIC", "SOUND", "VIBRATION", "LANGUAGE", "GRAPHICS",
            "SENSITIVITY", "BACK", "GAME OVER", "LEVEL COMPLETE!", "SCORE",
            "COINS EARNED", "BEST SCORE", "DISTANCE", "RETRY", "HOME", "NEXT LEVEL",
            "DAILY REWARD", "MISSIONS", "RESET PROGRESS", "AD PRIVACY"
        )
        LanguageOption.ES -> LocalizedLabels(
            "JUGAR", "NIVELES", "TIENDA", "AJUSTES", "PAUSA", "REANUDAR", "REINICIAR",
            "MENÚ", "NIVELES", "GARAJE", "ELEGIR", "EQUIPADO", "COMPRAR",
            "MEJORAR", "MÚSICA", "SONIDO", "VIBRACIÓN", "IDIOMA", "GRÁFICOS",
            "SENSIBILIDAD", "ATRÁS", "FIN DEL JUEGO", "¡NIVEL COMPLETADO!", "PUNTOS",
            "MONEDAS", "RÉCORD", "DISTANCIA", "REINTENTAR", "INICIO", "SIGUIENTE",
            "PREMIO DIARIO", "MISIONES", "REINICIAR DATOS", "PRIVACIDAD"
        )
        LanguageOption.FR -> LocalizedLabels(
            "JOUER", "NIVEAUX", "BOUTIQUE", "OPTIONS", "PAUSE", "REPRENDRE", "REJOUER",
            "MENU", "NIVEAUX", "GARAGE", "CHOISIR", "ÉQUIPÉ", "ACHETER",
            "AMÉLIORER", "MUSIQUE", "SON", "VIBRATION", "LANGUE", "QUALITÉ",
            "SENSIBILITÉ", "RETOUR", "PERDU", "NIVEAU RÉUSSI !", "SCORE",
            "PIÈCES", "RECORD", "DISTANCE", "RÉESSAYER", "ACCUEIL", "SUIVANT",
            "BONUS JOUR", "MISSIONS", "RÉINITIALISER", "CONFIDENTIALITÉ"
        )
        LanguageOption.DE -> LocalizedLabels(
            "SPIELEN", "LEVEL", "SHOP", "OPTIONEN", "PAUSE", "WEITER", "NEUSTART",
            "HAUPTMENÜ", "LEVEL-AUSWAHL", "GARAGE", "WÄHLEN", "AKTIV", "KAUFEN",
            "UPGRADE", "MUSIK", "TON", "VIBRATION", "SPRACHE", "GRAFIK",
            "EMPFINDLICHKEIT", "ZURÜCK", "GAME OVER", "LEVEL GESCHAFFT!", "PUNKTE",
            "MÜNZEN", "BESTWERT", "DISTANZ", "NOCHMAL", "START", "NÄCHSTES",
            "TAGESBONUS", "MISSIONEN", "ZURÜCKSETZEN", "DATENSCHUTZ"
        )
        LanguageOption.PT -> LocalizedLabels(
            "JOGAR", "FASES", "LOJA", "AJUSTES", "PAUSADO", "VOLTAR", "REINICIAR",
            "MENU", "FASES", "GARAGEM", "ESCOLHER", "EQUIPADO", "COMPRAR",
            "MELHORAR", "MÚSICA", "SOM", "VIBRAÇÃO", "IDIOMA", "GRÁFICOS",
            "SENSIBILIDADE", "VOLTAR", "FIM DE JOGO", "FASE COMPLETA!", "PONTOS",
            "MOEDAS", "RECORDE", "DISTÂNCIA", "TENTAR", "INÍCIO", "PRÓXIMA",
            "BÔNUS DIÁRIO", "MISSÕES", "LIMPAR DADOS", "PRIVACIDADE"
        )
        LanguageOption.HI -> LocalizedLabels(
            "खेलें", "लेवल", "शॉप", "सेटिंग्स", "रुका हुआ", "जारी रखें", "पुनः प्रारंभ",
            "मेनू", "लेवल चुनें", "क्यूब गैराज", "चुनें", "चुना गया", "खरीदें",
            "अपग्रेड", "संगीत", "ध्वनि", "वाइब्रेशन", "भाषा", "ग्राफ़िक्स",
            "संवेदनशीलता", "वापस", "गेम ओवर", "लेवल पूरा!", "स्कोर",
            "सिक्के", "बेस्ट स्कोर", "दूरी", "फिर से", "होम", "अगला लेवल",
            "दैनिक इनाम", "मिशन", "डेटा रीसेट", "प्राइवेसी"
        )
        LanguageOption.JA -> LocalizedLabels(
            "プレイ", "ステージ", "ショップ", "設定", "一時停止", "再開", "やり直し",
            "メニュー", "ステージ選択", "ガレージ", "選択", "装備中", "購入",
            "強化", "BGM", "効果音", "振動", "言語", "画質",
            "感度", "戻る", "ゲームオーバー", "クリア！", "スコア",
            "コイン", "ハイスコア", "距離", "リトライ", "ホーム", "次へ",
            "デイリー", "ミッション", "初期化", "プライバシー"
        )
    }
}
