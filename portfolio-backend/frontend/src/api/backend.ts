import type { Portfolio } from '../data/publicPortfolio'

export const apiBase = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').trim().replace(/\/+$/, '')
const ownerSetting = (import.meta.env.VITE_CONTACT_OWNER_ID || '').trim()
export const contactOwnerId: string | null = /^[1-9]\d*$/.test(ownerSetting) ? ownerSetting : null
export const usePublishedApi = import.meta.env.VITE_PORTFOLIO_SOURCE !== 'local'

export function webLink(value?: string | null): string | undefined {
  if (!value) return undefined
  try {
    const url = new URL(value)
    return ['https:', 'http:'].includes(url.protocol) ? url.href : undefined
  } catch {
    return undefined
  }
}

// Images and PDFs are same-origin public assets or links from the public controller.
export function publicAsset(value?: string | null): string | undefined {
  if (!value) return undefined
  if (value.startsWith('/api/public/portfolio/')) return apiBase + value
  if (value.startsWith('/') && !value.startsWith('//') && !value.includes('\\')) return value
  return webLink(value)
}

export async function fetchPortfolio(signal: AbortSignal): Promise<Portfolio> {
  const response = await fetch(apiBase + '/api/public/portfolio', {
    signal: AbortSignal.any([signal, AbortSignal.timeout(12000)]), credentials: 'omit',
  })
  if (response.status === 404) throw new Error('This portfolio has not been published yet.')
  if (!response.ok) throw new Error('The portfolio is temporarily unavailable. Please try again.')
  const data = await response.json() as Portfolio
  if (![data.projects, data.skills, data.experiences, data.education, data.achievements, data.blogPosts, data.testimonials].every(Array.isArray)) {
    throw new Error('Incomplete public portfolio response')
  }
  return {
    ...data,
    profile: { name: data.profile?.name || '', title: data.profile?.title || '', bio: data.profile?.bio || '', location: data.profile?.location },
    contact: data.contact || { socialLinks: [] },
    projects: data.projects || [], skills: data.skills || [], experiences: data.experiences || [], education: data.education || [],
    achievements: data.achievements || [], blogPosts: data.blogPosts || [], testimonials: data.testimonials || [],
  }
}

export interface ContactMessage {
  senderName: string
  senderEmail: string
  message: string
}

export async function submitContact(ownerId: string, payload: ContactMessage): Promise<void> {
  const controller = new AbortController()
  const timer = window.setTimeout(() => controller.abort(), 12000)
  try {
    const response = await fetch(apiBase + '/api/contact/' + encodeURIComponent(ownerId) + '/messages', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ senderName: payload.senderName, senderEmail: payload.senderEmail, message: payload.message }),
      credentials: 'omit',
      signal: controller.signal,
    })
    if (response.status === 201) return
    if (response.status === 400) throw new Error('Please check your name, email, and message.')
    if (response.status === 404) throw new Error('This inbox is unavailable. Your message is still here.')
    throw new Error('The server could not accept your message. Please try again.')
  } catch (error) {
    if (error instanceof TypeError || controller.signal.aborted) {
      throw new Error('Couldn’t reach the studio. Your message is still here. Please try again.')
    }
    throw error
  } finally {
    window.clearTimeout(timer)
  }
}
