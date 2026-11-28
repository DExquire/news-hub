/* ------------------------------------------------------------------ *
 * News Hub — typed API client.
 * Base /api. JWT bearer token handling (token in localStorage).
 * Paginated reads return a Spring-style PageResponse; callers read .content.
 * ------------------------------------------------------------------ */

export type Category = 'WORLD' | 'TECH' | 'BUSINESS' | 'SPORTS' | 'CULTURE' | 'SCIENCE'
export type Status = 'DRAFT' | 'PUBLISHED' | 'ARCHIVED'

export const CATEGORIES: Category[] = ['WORLD', 'TECH', 'BUSINESS', 'SPORTS', 'CULTURE', 'SCIENCE']
export const STATUSES: Status[] = ['DRAFT', 'PUBLISHED', 'ARCHIVED']

export interface Article {
  id: number
  title: string
  slug: string
  summary: string
  content: string
  author: string
  category: Category
  status: Status
  featured: boolean
  heroImageUrl: string | null
  publishedAt: string | null
  createdAt: string
  updatedAt: string
}

/* Shape sent on create/update (server assigns id/slug/timestamps). */
export interface ArticleInput {
  title: string
  summary: string
  content: string
  author: string
  category: Category
  status: Status
  featured: boolean
  heroImageUrl: string | null
}

export interface Page<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface CategoryCount {
  category: Category
  count: number
}

export interface Stats {
  total: number
  published: number
  drafts: number
  byCategory: CategoryCount[]
}

export interface AuthResult {
  token: string
  username: string
  role: string
}

export interface ListParams {
  category?: string
  status?: string
  q?: string
  page?: number
  size?: number
}

const API_BASE = import.meta.env.VITE_API_BASE || '/api'
const BASE = `${API_BASE}/articles`

/* ---- JWT token handling ---- */
let token: string | null = localStorage.getItem('token')
export function setToken(t: string | null) {
  token = t
  if (t) localStorage.setItem('token', t)
  else localStorage.removeItem('token')
}
export function getToken() {
  return token
}

function headers(withBody = false): Record<string, string> {
  const h: Record<string, string> = {}
  if (withBody) h['Content-Type'] = 'application/json'
  if (token) h['Authorization'] = `Bearer ${token}`
  return h
}

async function json<T>(r: Response): Promise<T> {
  if (!r.ok) {
    let msg = `${r.status} ${r.statusText}`
    try {
      const body = await r.json()
      if (body?.message) msg = body.message
    } catch {
      /* ignore non-JSON error bodies */
    }
    throw new Error(msg)
  }
  return r.status === 204 ? (undefined as T) : r.json()
}

export const auth = {
  login: (username: string, password: string) =>
    fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    }).then(json<AuthResult>)
}

export const api = {
  list: (params: ListParams = {}) => {
    const u = new URLSearchParams()
    if (params.category) u.set('category', params.category)
    if (params.status) u.set('status', params.status)
    if (params.q) u.set('q', params.q)
    u.set('page', String(params.page ?? 0))
    u.set('size', String(params.size ?? 24))
    return fetch(`${BASE}?${u.toString()}`, { headers: headers() }).then(json<Page<Article>>)
  },
  get: (id: number) => fetch(`${BASE}/${id}`, { headers: headers() }).then(json<Article>),
  stats: () => fetch(`${BASE}/stats`, { headers: headers() }).then(json<Stats>),
  create: (a: ArticleInput) =>
    fetch(BASE, { method: 'POST', headers: headers(true), body: JSON.stringify(a) }).then(json<Article>),
  update: (id: number, a: ArticleInput) =>
    fetch(`${BASE}/${id}`, { method: 'PUT', headers: headers(true), body: JSON.stringify(a) }).then(json<Article>),
  remove: (id: number) => fetch(`${BASE}/${id}`, { method: 'DELETE', headers: headers() }).then(json<void>)
}
