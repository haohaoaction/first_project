<template>
  <el-dropdown @command="handleCommand" trigger="click" popper-class="lang-dropdown">
    <span class="el-dropdown-link">
      <span :class="['fi', currentFlag, 'flag-icon']"></span>
      <span class="lang-text">{{ currentLangLabel }}</span>
      <el-icon class="el-icon--right"><arrow-down /></el-icon>
    </span>
    <template #dropdown>
      <el-dropdown-menu class="custom-dropdown">
        <el-dropdown-item v-for="lang in languages" :key="lang.code" :command="lang.code">
          <span :class="['fi', lang.flag, 'menu-flag']"></span>
          {{ lang.label }}
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ArrowDown } from '@element-plus/icons-vue'

const { locale } = useI18n()

const languages = [
  { code: 'zh-CN', label: '简体中文', flag: 'fi-cn' },
  { code: 'zh-TW', label: '繁體中文', flag: 'fi-hk' },
  { code: 'en-US', label: 'English', flag: 'fi-us' },
  { code: 'ja-JP', label: '日本語', flag: 'fi-jp' },
  { code: 'ko-KR', label: '한국어', flag: 'fi-kr' },
  { code: 'ms-MY', label: 'Melayu', flag: 'fi-my' },
  { code: 'de-DE', label: 'Deutsch', flag: 'fi-de' },
  { code: 'fr-FR', label: 'Français', flag: 'fi-fr' }
]

const currentLangLabel = computed(() => {
  const lang = languages.find(l => l.code === locale.value)
  return lang ? lang.label : 'Language'
})

const currentFlag = computed(() => {
  const lang = languages.find(l => l.code === locale.value)
  return lang ? lang.flag : 'fi-earth'
})

const handleCommand = (command) => {
  locale.value = command
  localStorage.setItem('lang', command)
  // Force reload to update all components and fetch new data with correct language header
  window.location.reload()
}
</script>

<style scoped>
.el-dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
  color: #6c6c6c; /* Match nav text color */
  font-size: 12px;
}
.el-dropdown-link:hover {
  color: #f22e00;
}
.flag-icon {
  margin-right: 5px;
  font-size: 14px;
}
.lang-text {
  margin-right: 2px;
}
/* Dropdown styles */
.menu-flag {
  margin-right: 8px;
  width: 16px;
}
</style>