<script setup lang="ts">
import { computed, reactive, watch } from 'vue'
import { useI18n } from '../i18n'
import SelectBox from './SelectBox.vue'
import { CATEGORIES, STATUSES, type Article, type ArticleInput, type Category, type Status } from '../api'

const props = defineProps<{ model: Article | null; canDelete: boolean }>()
const emit = defineEmits<{
  (e: 'save', id: number | null, input: ArticleInput): void
  (e: 'cancel'): void
  (e: 'delete', id: number): void
}>()
const { t } = useI18n()

interface FormState {
  title: string
  summary: string
  content: string
  author: string
  category: Category
  status: Status
  featured: boolean
  heroImageUrl: string
}

const empty = (): FormState => ({
  title: '',
  summary: '',
  content: '',
  author: '',
  category: 'WORLD',
  status: 'DRAFT',
  featured: false,
  heroImageUrl: ''
})

const form = reactive<FormState>(empty())

watch(
  () => props.model,
  (m) => {
    if (m) {
      form.title = m.title
      form.summary = m.summary
      form.content = m.content
      form.author = m.author
      form.category = m.category
      form.status = m.status
      form.featured = m.featured
      form.heroImageUrl = m.heroImageUrl ?? ''
    } else {
      Object.assign(form, empty())
    }
  },
  { immediate: true }
)

const categoryOptions = computed(() =>
  CATEGORIES.map((c) => ({ value: c, label: t('cat.' + c) }))
)
const statusOptions = computed(() =>
  STATUSES.map((s) => ({ value: s, label: t('status.' + s) }))
)

function submit() {
  const input: ArticleInput = {
    title: form.title.trim(),
    summary: form.summary.trim(),
    content: form.content,
    author: form.author.trim(),
    category: form.category,
    status: form.status,
    featured: form.featured,
    heroImageUrl: form.heroImageUrl.trim() ? form.heroImageUrl.trim() : null
  }
  emit('save', props.model?.id ?? null, input)
}

function onDelete() {
  if (props.model?.id != null && confirm(t('editor.deleteConfirm'))) {
    emit('delete', props.model.id)
  }
}
</script>

<template>
  <form class="modal" @submit.prevent="submit" @click.stop>
    <div class="modal-top">
      <div>
        <h3>{{ model ? t('editor.edit') : t('editor.new') }}</h3>
        <p class="sub">{{ model ? t('editor.subtitleEdit') : t('editor.subtitleNew') }}</p>
      </div>
      <button type="button" class="x-btn" @click="emit('cancel')" :aria-label="t('common.close')">✕</button>
    </div>

    <div class="form-grid">
      <div class="field">
        <label>{{ t('editor.title') }}</label>
        <input v-model="form.title" :placeholder="t('editor.titlePh')" required />
      </div>

      <div class="field">
        <label>{{ t('editor.summary') }}</label>
        <textarea v-model="form.summary" :placeholder="t('editor.summaryPh')" rows="2"></textarea>
      </div>

      <div class="field">
        <label>{{ t('editor.content') }}</label>
        <textarea v-model="form.content" :placeholder="t('editor.contentPh')" rows="7"></textarea>
      </div>

      <div class="field-row">
        <div class="field flex-1">
          <label>{{ t('editor.author') }}</label>
          <input v-model="form.author" :placeholder="t('editor.authorPh')" required />
        </div>
        <div class="field flex-1">
          <label>{{ t('editor.category') }}</label>
          <SelectBox :model-value="form.category" :options="categoryOptions" @update:model-value="form.category = $event as Category" />
        </div>
      </div>

      <div class="field-row">
        <div class="field flex-1">
          <label>{{ t('editor.status') }}</label>
          <SelectBox :model-value="form.status" :options="statusOptions" @update:model-value="form.status = $event as Status" />
        </div>
        <div class="field flex-1">
          <label>{{ t('editor.heroImage') }}</label>
          <input v-model="form.heroImageUrl" :placeholder="t('editor.heroImagePh')" />
        </div>
      </div>

      <div class="toggle-row">
        <button type="button" class="toggle" :class="{ on: form.featured }" role="switch"
          :aria-checked="form.featured" @click="form.featured = !form.featured">
          <span class="knob"></span>
        </button>
        <span class="tlabel">{{ t('editor.featured') }}</span>
      </div>

      <div class="form-actions">
        <button type="submit" class="accent">{{ t('common.save') }}</button>
        <button type="button" class="secondary" @click="emit('cancel')">{{ t('common.cancel') }}</button>
        <span class="spacer"></span>
        <button v-if="canDelete && model" type="button" class="danger" @click="onDelete">{{ t('common.delete') }}</button>
      </div>
    </div>
  </form>
</template>
