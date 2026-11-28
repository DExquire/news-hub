import { defineStore } from 'pinia'
import { api, type Article, type ArticleInput, type Stats } from '../api'

export const useNewsStore = defineStore('news', {
  state: () => ({
    articles: [] as Article[],
    stats: null as Stats | null,
    category: '' as string, // '' = all sections
    status: '' as string, // '' = all statuses
    query: '' as string,
    page: 0,
    size: 24,
    totalElements: 0,
    totalPages: 0,
    loading: false,
    error: '' as string
  }),
  getters: {
    // The lead/cover story: newest featured PUBLISHED article, else first PUBLISHED, else first in list.
    lead(s): Article | null {
      if (!s.articles.length) return null
      const published = s.articles.filter((a) => a.status === 'PUBLISHED')
      const pool = published.length ? published : s.articles
      return pool.find((a) => a.featured) ?? pool[0]
    }
  },
  actions: {
    async load() {
      this.loading = true
      this.error = ''
      try {
        const p = await api.list({
          category: this.category,
          status: this.status,
          q: this.query,
          page: this.page,
          size: this.size
        })
        this.articles = p.content
        this.totalElements = p.totalElements
        this.totalPages = p.totalPages
      } catch (e) {
        this.error = (e as Error).message || String(e)
        this.articles = []
      } finally {
        this.loading = false
      }
    },
    async loadStats() {
      try {
        this.stats = await api.stats()
      } catch {
        /* stats are decorative; never block the front page */
      }
    },
    async refresh() {
      await Promise.all([this.load(), this.loadStats()])
    },
    async setCategory(c: string) {
      this.category = c
      this.page = 0
      await this.load()
    },
    async setStatus(s: string) {
      this.status = s
      this.page = 0
      await this.load()
    },
    async setQuery(q: string) {
      this.query = q
      this.page = 0
      await this.load()
    },
    async goToPage(p: number) {
      if (p < 0 || p >= this.totalPages) return
      this.page = p
      await this.load()
    },
    async save(id: number | null, input: ArticleInput) {
      if (id == null) await api.create(input)
      else await api.update(id, input)
      await this.refresh()
    },
    async remove(id: number) {
      await api.remove(id)
      await this.refresh()
    }
  }
})
