import { ref } from 'vue'

export type Locale = 'en' | 'de'

const stored = localStorage.getItem('locale') as Locale | null
export const locale = ref<Locale>(stored ?? 'en')

type Dict = Record<string, string>

const messages: Record<Locale, Dict> = {
  en: {
    'common.loading': 'Loading…',
    'common.save': 'Save',
    'common.cancel': 'Cancel',
    'common.close': 'Close',
    'common.delete': 'Delete',

    'masthead.tagline': 'Independent reporting, around the clock',
    'masthead.theme.light': 'Light mode',
    'masthead.theme.dark': 'Dark mode',
    'masthead.logout': 'Sign out',
    'masthead.write': 'Compose',
    'masthead.edition': 'Digital Edition',

    'nav.all': 'Front Page',
    'nav.WORLD': 'World',
    'nav.TECH': 'Technology',
    'nav.BUSINESS': 'Business',
    'nav.SPORTS': 'Sports',
    'nav.CULTURE': 'Culture',
    'nav.SCIENCE': 'Science',

    'cat.WORLD': 'World',
    'cat.TECH': 'Technology',
    'cat.BUSINESS': 'Business',
    'cat.SPORTS': 'Sports',
    'cat.CULTURE': 'Culture',
    'cat.SCIENCE': 'Science',

    'status.DRAFT': 'Draft',
    'status.PUBLISHED': 'Published',
    'status.ARCHIVED': 'Archived',

    'cover.lead': 'Lead Story',
    'article.by': 'By',
    'article.featured': 'Featured',
    'article.read': 'Read the full story',
    'article.edit': 'Edit',
    'article.more': 'More from the newsroom',

    'stats.title': 'The edition, by the numbers',
    'stats.total': 'Stories filed',
    'stats.published': 'In print',
    'stats.drafts': 'On the desk',

    'toolbar.search': 'Search headlines…',
    'toolbar.allSections': 'All sections',
    'toolbar.allStatuses': 'All statuses',
    'toolbar.filters': 'Newsroom filters',

    'page.prev': 'Previous',
    'page.next': 'Next',
    'page.of': 'of',
    'page.label': 'Page',

    'empty.none': 'No stories match this view yet.',
    'empty.draft': 'Nothing on the desk for this section.',

    'reader.updated': 'Last updated',
    'reader.close': 'Close reader',

    'editor.new': 'Compose a story',
    'editor.edit': 'Edit story',
    'editor.subtitleNew': 'Draft a new article for the edition',
    'editor.subtitleEdit': 'Revise an existing article',
    'editor.title': 'Headline',
    'editor.titlePh': 'A headline that earns the front page',
    'editor.summary': 'Dek / summary',
    'editor.summaryPh': 'One or two sentences that set up the story',
    'editor.content': 'Body',
    'editor.contentPh': 'Write the article…',
    'editor.author': 'Byline',
    'editor.authorPh': 'Reporter name',
    'editor.category': 'Section',
    'editor.status': 'Status',
    'editor.featured': 'Feature on the front page',
    'editor.heroImage': 'Hero image URL',
    'editor.heroImagePh': 'https://… (optional)',
    'editor.deleteConfirm': 'Permanently delete this story?',

    'login.subtitle': 'Sign in to the newsroom',
    'login.username': 'Username',
    'login.password': 'Password',
    'login.signIn': 'Sign in',
    'login.signingIn': 'Signing in…',
    'login.showPassword': 'Show password',
    'login.hidePassword': 'Hide password',
    'login.demo': 'admin / admin123 · editor / editor123 · reader / reader123'
  },
  de: {
    'common.loading': 'Lädt…',
    'common.save': 'Speichern',
    'common.cancel': 'Abbrechen',
    'common.close': 'Schließen',
    'common.delete': 'Löschen',

    'masthead.tagline': 'Unabhängige Berichterstattung, rund um die Uhr',
    'masthead.theme.light': 'Heller Modus',
    'masthead.theme.dark': 'Dunkler Modus',
    'masthead.logout': 'Abmelden',
    'masthead.write': 'Verfassen',
    'masthead.edition': 'Digitale Ausgabe',

    'nav.all': 'Titelseite',
    'nav.WORLD': 'Welt',
    'nav.TECH': 'Technik',
    'nav.BUSINESS': 'Wirtschaft',
    'nav.SPORTS': 'Sport',
    'nav.CULTURE': 'Kultur',
    'nav.SCIENCE': 'Wissen',

    'cat.WORLD': 'Welt',
    'cat.TECH': 'Technik',
    'cat.BUSINESS': 'Wirtschaft',
    'cat.SPORTS': 'Sport',
    'cat.CULTURE': 'Kultur',
    'cat.SCIENCE': 'Wissen',

    'status.DRAFT': 'Entwurf',
    'status.PUBLISHED': 'Veröffentlicht',
    'status.ARCHIVED': 'Archiviert',

    'cover.lead': 'Leitartikel',
    'article.by': 'Von',
    'article.featured': 'Empfohlen',
    'article.read': 'Ganzen Artikel lesen',
    'article.edit': 'Bearbeiten',
    'article.more': 'Mehr aus der Redaktion',

    'stats.title': 'Die Ausgabe in Zahlen',
    'stats.total': 'Beiträge erfasst',
    'stats.published': 'Veröffentlicht',
    'stats.drafts': 'In Arbeit',

    'toolbar.search': 'Schlagzeilen suchen…',
    'toolbar.allSections': 'Alle Ressorts',
    'toolbar.allStatuses': 'Alle Status',
    'toolbar.filters': 'Redaktionsfilter',

    'page.prev': 'Zurück',
    'page.next': 'Weiter',
    'page.of': 'von',
    'page.label': 'Seite',

    'empty.none': 'Noch keine Beiträge für diese Ansicht.',
    'empty.draft': 'Nichts in Arbeit für dieses Ressort.',

    'reader.updated': 'Zuletzt aktualisiert',
    'reader.close': 'Leseansicht schließen',

    'editor.new': 'Beitrag verfassen',
    'editor.edit': 'Beitrag bearbeiten',
    'editor.subtitleNew': 'Einen neuen Artikel für die Ausgabe entwerfen',
    'editor.subtitleEdit': 'Einen bestehenden Artikel überarbeiten',
    'editor.title': 'Schlagzeile',
    'editor.titlePh': 'Eine Schlagzeile für die Titelseite',
    'editor.summary': 'Teaser / Zusammenfassung',
    'editor.summaryPh': 'Ein bis zwei Sätze, die den Beitrag einleiten',
    'editor.content': 'Text',
    'editor.contentPh': 'Artikel schreiben…',
    'editor.author': 'Autorenzeile',
    'editor.authorPh': 'Name der Reporterin / des Reporters',
    'editor.category': 'Ressort',
    'editor.status': 'Status',
    'editor.featured': 'Auf der Titelseite hervorheben',
    'editor.heroImage': 'Titelbild-URL',
    'editor.heroImagePh': 'https://… (optional)',
    'editor.deleteConfirm': 'Diesen Beitrag endgültig löschen?',

    'login.subtitle': 'In der Redaktion anmelden',
    'login.username': 'Benutzername',
    'login.password': 'Passwort',
    'login.signIn': 'Anmelden',
    'login.signingIn': 'Anmeldung…',
    'login.showPassword': 'Passwort anzeigen',
    'login.hidePassword': 'Passwort verbergen',
    'login.demo': 'admin / admin123 · editor / editor123 · reader / reader123'
  }
}

export function setLocale(l: Locale) {
  locale.value = l
  localStorage.setItem('locale', l)
}

// Reading locale.value here makes any template calling t() reactive to language changes.
export function t(key: string): string {
  return messages[locale.value][key] ?? messages.en[key] ?? key
}

export function useI18n() {
  return { t, locale, setLocale }
}
