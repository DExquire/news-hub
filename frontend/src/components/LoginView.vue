<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useI18n } from '../i18n'
import { theme, toggleTheme } from '../theme'

const auth = useAuthStore()
const { t, locale, setLocale } = useI18n()
const username = ref('admin')
const password = ref('admin123')
const showPassword = ref(false)

async function submit() {
  await auth.login(username.value.trim(), password.value)
}
</script>

<template>
  <div class="login-wrap">
    <div class="login-controls">
      <button type="button" class="ghost ticon" @click="toggleTheme()"
        :title="theme === 'dark' ? t('masthead.theme.light') : t('masthead.theme.dark')">
        {{ theme === 'dark' ? '☀' : '☾' }}
      </button>
      <div class="langsw">
        <button type="button" class="ghost" :class="{ active: locale === 'en' }" @click="setLocale('en')">EN</button>
        <button type="button" class="ghost" :class="{ active: locale === 'de' }" @click="setLocale('de')">DE</button>
      </div>
    </div>

    <form class="login-card" @submit.prevent="submit">
      <div class="login-head">
        <div class="rule-top"></div>
        <h1 class="wordmark"><span class="the">The</span>News Hub</h1>
        <div class="rule-bottom"></div>
        <p class="sub">{{ t('login.subtitle') }}</p>
      </div>

      <div class="field">
        <label>{{ t('login.username') }}</label>
        <input v-model="username" autocomplete="username" required />
      </div>
      <div class="field">
        <label>{{ t('login.password') }}</label>
        <div class="pwd">
          <input v-model="password" :type="showPassword ? 'text' : 'password'" autocomplete="current-password" required />
          <button type="button" class="eye" @click="showPassword = !showPassword"
            :title="showPassword ? t('login.hidePassword') : t('login.showPassword')"
            :aria-label="showPassword ? t('login.hidePassword') : t('login.showPassword')">
            <svg v-if="!showPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7-10-7-10-7Z"/><circle cx="12" cy="12" r="3"/></svg>
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3l18 18"/><path d="M10.6 10.6a3 3 0 0 0 4.2 4.2"/><path d="M9.9 4.2A10.9 10.9 0 0 1 12 4c6.5 0 10 7 10 7a18.5 18.5 0 0 1-3.2 4.2M6.6 6.6A18.5 18.5 0 0 0 2 11s3.5 7 10 7a10.9 10.9 0 0 0 3-.4"/></svg>
          </button>
        </div>
      </div>

      <p v-if="auth.error" class="err">{{ auth.error }}</p>

      <button type="submit" class="accent submit" :disabled="auth.loading">
        {{ auth.loading ? t('login.signingIn') : t('login.signIn') }}
      </button>

      <p class="hint">{{ t('login.demo') }}</p>
    </form>
  </div>
</template>

<style scoped>
.login-wrap { min-height: 100vh; display: grid; place-items: center; padding: 20px; position: relative; }
.login-controls { position: absolute; top: 18px; right: 20px; display: flex; align-items: center; gap: 6px; }
.langsw { display: inline-flex; }
.langsw .ghost { padding: 6px 7px; font-size: 11px; font-weight: 700; }
.langsw .ghost.active { text-decoration: underline; text-underline-offset: 3px; text-decoration-thickness: 2px; }
.ticon { font-size: 14px; padding: 6px 9px; }

.login-card {
  width: 100%; max-width: 400px; background: var(--panel); border: 1px solid var(--rule-strong);
  border-radius: 6px; padding: 34px 32px; display: flex; flex-direction: column; gap: 16px;
  box-shadow: 0 30px 70px -40px rgba(10,8,4,.6);
}
.login-head { text-align: center; margin-bottom: 6px; }
.rule-top, .rule-bottom { height: 1px; background: var(--rule-ink); }
.rule-bottom { margin-top: -2px; }
.wordmark {
  font-family: var(--serif-display); font-weight: 900; font-size: 40px; letter-spacing: -0.02em;
  line-height: 1; margin: 12px 0; color: var(--ink);
}
.wordmark .the { font-style: italic; font-weight: 500; font-size: .42em; vertical-align: middle; margin-right: .16em; color: var(--muted); }
.sub { font-family: var(--sans); font-size: 11.5px; letter-spacing: .14em; text-transform: uppercase; color: var(--muted); margin: 14px 0 0; }

.field { display: grid; gap: 6px; }
.field label { font-family: var(--sans); font-size: 12px; font-weight: 600; color: var(--muted); }
.pwd { position: relative; }
.pwd input { padding-right: 42px; }
.eye {
  position: absolute; right: 4px; top: 50%; transform: translateY(-50%); background: transparent; border: none;
  padding: 7px; cursor: pointer; color: var(--dim); display: grid; place-items: center;
}
.eye:hover { color: var(--accent); opacity: 1; }
.eye svg { width: 18px; height: 18px; }
.err { color: var(--danger); font-family: var(--sans); font-size: 13px; margin: 0; }
.submit { margin-top: 4px; padding: 12px; }
.hint { font-family: var(--sans); font-size: 11.5px; color: var(--dim); margin: 2px 0 0; text-align: center; letter-spacing: .01em; }
</style>
