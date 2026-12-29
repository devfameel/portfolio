// Public portfolio contracts and the empty, offline-safe state.
export const avatarAssets = {
  introduction: '/assets/avatar/studio-intro.webp',
  introductionMobile: '/assets/avatar/studio-intro-mobile.webp',
  about: '/assets/avatar/studio-about.webp',
  aboutFigure: '/assets/avatar/studio-about-figure.webp',
  workstation: '/assets/avatar/studio-work.webp',
  closing: '/assets/avatar/studio-closing.webp',
}

export interface Project {
  id: string | number; title: string; description: string; techStack: string[]; featured: boolean; imageUrls: string[]
  githubUrl?: string | null; liveUrl?: string | null; preview?: 'api'
}
export interface Skill { name: string; category: string; level?: string; photoUrl?: string | null }
export interface Portfolio {
  profile: { name: string; title: string; bio: string; location?: string | null }
  photoUrl?: string | null; resumeUrl?: string | null; projects: Project[]; skills: Skill[]
  experiences: { id: number; role: string; company: string; startDate: string; endDate?: string | null; responsibilities: string[]; imageUrl?: string | null }[]
  education: { id: number; institution: string; degree: string; startYear: number; endYear?: number | null; description?: string | null; certificateUrl?: string | null }[]
  achievements: { id: number; title: string; description?: string | null; achievedOn?: string | null; linkUrl?: string | null }[]
  blogPosts: { id: number; title: string; content: string }[]
  testimonials: { id: number; authorName: string; authorRole?: string | null; quote: string }[]
  contact: { email?: string | null; linkedInUrl?: string | null; githubUrl?: string | null; socialLinks: string[] }
}
export const publicPortfolio: Portfolio = {
  profile: { name: '', title: '', bio: '' }, projects: [], skills: [], experiences: [], education: [],
  achievements: [], blogPosts: [], testimonials: [], contact: { socialLinks: [] },
}
