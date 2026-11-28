/* ------------------------------------------------------------------ *
 * Cover image resolver.
 *
 * Every article gets a real photograph from the web (picsum.photos),
 * chosen with a stable per-article seed so the same story always shows
 * the same photo. A user-provided external image (set in the editor)
 * is honoured as-is. Bundled SVG art is kept as an offline fallback
 * (svgCoverFor) that App.vue can swap in on image load error.
 * ------------------------------------------------------------------ */
import type { Article } from './api'

import climateSummit from './assets/covers/climate-summit.svg'
import processors from './assets/covers/processors.svg'
import centralBank from './assets/covers/central-bank.svg'
import cupUpset from './assets/covers/cup-upset.svg'
import modernistDesign from './assets/covers/modernist-design.svg'
import cosmicWeb from './assets/covers/cosmic-web.svg'
import floodDefences from './assets/covers/flood-defences.svg'
import openSourceAi from './assets/covers/open-source-ai.svg'
import greenBonds from './assets/covers/green-bonds.svg'

const byName: Record<string, string> = {
  'climate-summit.svg': climateSummit,
  'processors.svg': processors,
  'central-bank.svg': centralBank,
  'cup-upset.svg': cupUpset,
  'modernist-design.svg': modernistDesign,
  'cosmic-web.svg': cosmicWeb,
  'flood-defences.svg': floodDefences,
  'open-source-ai.svg': openSourceAi,
  'green-bonds.svg': greenBonds,
}

const byCategory: Record<string, string> = {
  WORLD: climateSummit,
  TECH: processors,
  BUSINESS: centralBank,
  SPORTS: cupUpset,
  CULTURE: modernistDesign,
  SCIENCE: cosmicWeb,
}

type ArticleLike =
  | (Pick<Article, 'heroImageUrl' | 'category'> & { id?: number | string; slug?: string })
  | null
  | undefined

/* Primary cover: a real photo from the web, one stable photo per article. */
export function coverFor(a: ArticleLike): string | null {
  if (!a) return null
  const h = a.heroImageUrl
  // Honour a genuine external image a user set themselves (not our dead demo placeholder).
  if (h && /^https?:\/\//i.test(h) && !h.includes('images.news-hub.dev') && !h.includes('picsum.photos')) {
    return h
  }
  const seed = encodeURIComponent(String(a.id ?? a.slug ?? a.category ?? 'news'))
  return `https://picsum.photos/seed/news-${seed}/1200/750`
}

/* Offline/error fallback: bundled SVG art, matched by seeded filename then category. */
export function svgCoverFor(a: ArticleLike): string | null {
  if (!a) return null
  const name = (a.heroImageUrl || '').split('/').pop() || ''
  if (byName[name]) return byName[name]
  return (a.category && byCategory[a.category]) || null
}
