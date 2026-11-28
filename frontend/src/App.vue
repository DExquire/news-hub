<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useNewsStore } from './stores/news'
import { useAuthStore } from './stores/auth'
import { useI18n } from './i18n'
import { theme, toggleTheme } from './theme'
import LoginView from './components/LoginView.vue'
import ArticleEditor from './components/ArticleEditor.vue'
import SelectBox from './components/SelectBox.vue'
import { CATEGORIES, type Article, type ArticleInput } from './api'
import { coverFor } from './covers'

const store = useNewsStore()
const auth = useAuthStore()
const { t, locale, setLocale } = useI18n()

const searchText = ref('')
const reader = ref<Article | null>(null)
const showEditor = ref(false)
const editing = ref<Article | null>(null)

// Load the edition once authenticated (reads require a valid JWT).
watch(
  () => auth.isAuthed,
  (v) => { if (v) store.refresh() },
  { immediate: true }
)

/* ---- front-page composition ---- */
const lead = computed(() => store.lead)
const gridArticles = computed(() => {
  const l = lead.value
  return store.articles.filter((a) => !l || a.id !== l.id)
})

/* ---- navigation ---- */
const sections = computed(() => [
  { value: '', label: t('nav.all') },
  ...CATEGORIES.map((c) => ({ value: c, label: t('nav.' + c) }))
])
const statusOptions = computed(() => [
  { value: '', label: t('toolbar.allStatuses') },
  { value: 'PUBLISHED', label: t('status.PUBLISHED') },
  { value: 'DRAFT', label: t('status.DRAFT') },
  { value: 'ARCHIVED', label: t('status.ARCHIVED') }
])

/* ---- date / text helpers ---- */
function fmtDate(iso: string | null, withTime = false): string {
  if (!iso) return ''
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return ''
  const opts: Intl.DateTimeFormatOptions = withTime
    ? { year: 'numeric', month: 'long', day: 'numeric', hour: '2-digit', minute: '2-digit' }
    : { year: 'numeric', month: 'long', day: 'numeric' }
  return new Intl.DateTimeFormat(locale.value === 'de' ? 'de-DE' : 'en-US', opts).format(d)
}
const today = computed(() =>
  new Intl.DateTimeFormat(locale.value === 'de' ? 'de-DE' : 'en-US', {
    weekday: 'long', year: 'numeric', month: 'long', day: 'numeric'
  }).format(new Date())
)
function initial(c: string): string { return c.charAt(0).toUpperCase() }
function catLabel(c: string): string { return t('cat.' + c) }

/* ---- interactions ---- */
let searchTimer: ReturnType<typeof setTimeout> | undefined
function onSearch() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => store.setQuery(searchText.value.trim()), 300)
}
function pickSection(v: string) { store.setCategory(v) }

function openReader(a: Article) { reader.value = a }
function closeReader() { reader.value = null }

function openNew() { editing.value = null; showEditor.value = true }
function openEdit(a: Article) { editing.value = a; showEditor.value = true; reader.value = null }
function closeEditor() { showEditor.value = false; editing.value = null }

async function onSave(id: number | null, input: ArticleInput) {
  await store.save(id, input)
  closeEditor()
}
async function onDelete(id: number) {
  await store.remove(id)
  closeEditor()
}
</script>

<template>
  <LoginView v-if="!auth.isAuthed" />

  <div v-else class="paper">
    <!-- ===================== MASTHEAD ===================== -->
    <header class="masthead">
      <div class="masthead-inner">
        <!-- utility strip -->
        <div class="utility">
          <span class="edition">{{ today }}</span>
          <div class="u-right">
            <button class="ghost ticon" @click="toggleTheme()"
              :title="theme === 'dark' ? t('masthead.theme.light') : t('masthead.theme.dark')">
              {{ theme === 'dark' ? '☀' : '☾' }}
            </button>
            <div class="langsw">
              <button class="ghost" :class="{ active: locale === 'en' }" @click="setLocale('en')">EN</button>
              <button class="ghost" :class="{ active: locale === 'de' }" @click="setLocale('de')">DE</button>
            </div>
            <span class="userchip">{{ auth.username }} <span class="role">{{ auth.role }}</span></span>
            <button class="ghost" @click="auth.logout()">{{ t('masthead.logout') }}</button>
          </div>
        </div>

        <!-- wordmark -->
        <div class="wordmark-row">
          <h1 class="wordmark"><span class="the">The</span>News Hub</h1>
          <div class="tagline">{{ t('masthead.tagline') }}</div>
        </div>

        <!-- section nav -->
        <nav class="sectionnav">
          <div class="nav-scroll">
            <button
              v-for="s in sections"
              :key="s.value || 'all'"
              class="navlink"
              :class="{ active: store.category === s.value }"
              @click="pickSection(s.value)">
              {{ s.label }}
            </button>
          </div>
          <div class="nav-write" v-if="auth.canWrite">
            <button class="accent" @click="openNew()">{{ t('masthead.write') }}</button>
          </div>
        </nav>
      </div>
    </header>

    <!-- ===================== EDITION ===================== -->
    <main class="edition">
      <p v-if="store.error" class="banner-err">{{ store.error }}</p>

      <!-- by the numbers -->
      <section class="bythenumbers" v-if="store.stats">
        <span class="btn-title">{{ t('stats.title') }}</span>
        <div class="btn-item"><span class="n">{{ store.stats.total }}</span><span class="l">{{ t('stats.total') }}</span></div>
        <div class="btn-item"><span class="n">{{ store.stats.published }}</span><span class="l">{{ t('stats.published') }}</span></div>
        <div class="btn-item"><span class="n">{{ store.stats.drafts }}</span><span class="l">{{ t('stats.drafts') }}</span></div>
      </section>

      <!-- lead / cover story -->
      <section v-if="lead" class="lead" :class="'cat-' + lead.category">
        <div class="lead-body">
          <div class="lead-leadin">
            <span class="star" v-if="lead.featured">★ </span>{{ t('cover.lead') }}
          </div>
          <div class="kicker">{{ catLabel(lead.category) }}</div>
          <h2 @click="openReader(lead)" style="cursor:pointer">{{ lead.title }}</h2>
          <p class="dek">{{ lead.summary }}</p>
          <div class="lead-meta">
            <span class="byline"><span class="name">{{ t('article.by') }} {{ lead.author }}</span></span>
            <span class="byline"><span class="dot-sep">·</span>{{ fmtDate(lead.publishedAt ?? lead.createdAt) }}</span>
            <span v-if="lead.status !== 'PUBLISHED'" class="statuspill" :class="lead.status">{{ t('status.' + lead.status) }}</span>
          </div>
          <div class="lead-meta" style="margin-top:14px">
            <button class="readlink" @click="openReader(lead)">
              {{ t('article.read') }}
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
            </button>
            <button v-if="auth.canWrite" class="story-edit" @click="openEdit(lead)">{{ t('article.edit') }}</button>
          </div>
        </div>

        <!-- cover block: image or typographic -->
        <div
          class="lead-cover"
          :class="coverFor(lead) ? 'has-img' : 'typographic'"
          :style="coverFor(lead) ? { backgroundImage: `url('${coverFor(lead)}')` } : undefined"
          @click="openReader(lead)">
          <div v-if="!coverFor(lead)" class="quote">
            <span class="mark">&ldquo;</span>{{ lead.summary || lead.title }}
          </div>
          <div v-else class="cover-tag">{{ catLabel(lead.category) }}</div>
        </div>
      </section>

      <!-- more stories -->
      <h4 class="more-head" v-if="gridArticles.length">{{ t('article.more') }}</h4>
      <section class="grid" v-if="gridArticles.length">
        <article
          v-for="a in gridArticles"
          :key="a.id"
          class="story"
          :class="'cat-' + a.category"
          @click="openReader(a)">
          <div
            class="story-thumb"
            :class="{ typo: !coverFor(a) }"
            :style="coverFor(a) ? { backgroundImage: `url('${coverFor(a)}')` } : undefined">
            <span v-if="!coverFor(a)">{{ initial(a.category) }}</span>
          </div>
          <div class="kicker">{{ catLabel(a.category) }}</div>
          <h3>{{ a.title }}</h3>
          <p class="excerpt">{{ a.summary }}</p>
          <div class="story-meta">
            <span class="byline">
              <span class="name">{{ a.author }}</span>
              <span class="dot-sep">·</span>{{ fmtDate(a.publishedAt ?? a.createdAt) }}
            </span>
            <span style="display:inline-flex;gap:8px;align-items:center" @click.stop>
              <span v-if="a.featured" class="featflag">{{ t('article.featured') }}</span>
              <span v-if="a.status !== 'PUBLISHED'" class="statuspill" :class="a.status">{{ t('status.' + a.status) }}</span>
              <button v-if="auth.canWrite" class="story-edit" @click="openEdit(a)">{{ t('article.edit') }}</button>
            </span>
          </div>
        </article>
      </section>

      <!-- empty / loading -->
      <div v-if="!lead && !gridArticles.length" class="empty">
        {{ store.loading ? t('common.loading') : t('empty.none') }}
      </div>

      <!-- pagination -->
      <div class="pager" v-if="store.totalPages > 1">
        <button class="secondary" :disabled="store.page <= 0" @click="store.goToPage(store.page - 1)">{{ t('page.prev') }}</button>
        <span class="pginfo">{{ t('page.label') }} {{ store.page + 1 }} {{ t('page.of') }} {{ store.totalPages }}</span>
        <button class="secondary" :disabled="store.page >= store.totalPages - 1" @click="store.goToPage(store.page + 1)">{{ t('page.next') }}</button>
      </div>

      <!-- toolbar (search + status filter) -->
      <div class="toolbar" style="margin-top:46px;border-bottom:none;border-top:1px solid var(--rule);padding-top:22px">
        <span class="filters-label">{{ t('toolbar.filters') }}</span>
        <div class="search">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M21 21l-4-4"/></svg>
          <input v-model="searchText" :placeholder="t('toolbar.search')" @input="onSearch" />
        </div>
        <SelectBox
          :model-value="store.status"
          :options="statusOptions"
          @update:model-value="store.setStatus($event)"
          style="width:190px" />
      </div>
    </main>

    <!-- ===================== READER MODAL ===================== -->
    <div class="overlay" v-if="reader" @click.self="closeReader()">
      <article class="modal reader" :class="'cat-' + reader.category" @click.stop>
        <div class="modal-top">
          <div class="kicker">{{ catLabel(reader.category) }}</div>
          <button class="x-btn" @click="closeReader()" :aria-label="t('reader.close')">✕</button>
        </div>
        <h1>{{ reader.title }}</h1>
        <p class="dek" v-if="reader.summary">{{ reader.summary }}</p>
        <div class="r-meta">
          <span class="byline"><span class="name">{{ t('article.by') }} {{ reader.author }}</span></span>
          <span class="byline"><span class="dot-sep">·</span>{{ fmtDate(reader.publishedAt ?? reader.createdAt, true) }}</span>
          <span v-if="reader.featured" class="featflag">{{ t('article.featured') }}</span>
          <span v-if="reader.status !== 'PUBLISHED'" class="statuspill" :class="reader.status">{{ t('status.' + reader.status) }}</span>
          <span style="flex:1"></span>
          <button v-if="auth.canWrite" class="story-edit" @click="openEdit(reader)">{{ t('article.edit') }}</button>
        </div>
        <div
          class="hero"
          :class="{ typo: !coverFor(reader) }"
          :style="coverFor(reader) ? { backgroundImage: `url('${coverFor(reader)}')` } : undefined">
          <span v-if="!coverFor(reader)">{{ initial(reader.category) }}</span>
        </div>
        <div class="body">{{ reader.content }}</div>
      </article>
    </div>

    <!-- ===================== EDITOR MODAL ===================== -->
    <div class="overlay" v-if="showEditor && auth.canWrite" @click.self="closeEditor()">
      <ArticleEditor
        :model="editing"
        :can-delete="auth.isAdmin"
        @save="onSave"
        @cancel="closeEditor()"
        @delete="onDelete" />
    </div>
  </div>
</template>
