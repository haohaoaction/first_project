import { createI18n } from 'vue-i18n'
import zhCN from './locales/zh-CN'
import zhTW from './locales/zh-TW'
import enUS from './locales/en-US'
import jaJP from './locales/ja-JP'
import koKR from './locales/ko-KR'
import msMY from './locales/ms-MY'
import deDE from './locales/de-DE'
import frFR from './locales/fr-FR'

const i18n = createI18n({
    legacy: false, // Use Composition API
    locale: localStorage.getItem('lang') || 'zh-CN', // Default locale
    fallbackLocale: 'en-US',
    messages: {
        'zh-CN': zhCN,
        'zh-TW': zhTW,
        'en-US': enUS,
        'ja-JP': jaJP,
        'ko-KR': koKR,
        'ms-MY': msMY,
        'de-DE': deDE,
        'fr-FR': frFR
    }
})

export default i18n