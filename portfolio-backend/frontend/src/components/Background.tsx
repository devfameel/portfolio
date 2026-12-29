import { ArrowUpRight, Plus } from 'lucide-react'
import { publicAsset, webLink } from '../api/backend'
import type { Portfolio } from '../data/publicPortfolio'

function dateLabel(value?: string | null) {
  if (!value) return 'Present'
  const date = new Date(value + 'T12:00:00Z')
  return Number.isNaN(date.valueOf()) ? value : date.toLocaleDateString('en', { month: 'short', year: 'numeric', timeZone: 'UTC' })
}

export function Background({ data }: { data: Portfolio }) {
  const work = data.experiences.filter(e => e.role && e.company && e.startDate)
  const schools = data.education.filter(e => e.degree && e.institution && e.startYear)
  const achievements = data.achievements.filter(a => a.title)
  const posts = data.blogPosts.filter(p => p.title && p.content)
  const quotes = data.testimonials.filter(t => t.authorName && t.quote)
  if (!(work.length || schools.length || achievements.length || posts.length || quotes.length)) return <p className="empty-state">Experience and education will appear here when published.</p>
  return <div className="background-content section-inner">
    {work.length > 0 && <section><h2>Experience</h2><ol className="timeline">{work.map(e => <li key={e.id}>
      <div className="timeline-date">{dateLabel(e.startDate)} – {dateLabel(e.endDate)}</div><div>
        <h3>{e.role}</h3><p>{e.company}</p>
        {e.responsibilities.length > 0 && <ul>{e.responsibilities.map((r, i) => <li key={i}>{r}</li>)}</ul>}
        {publicAsset(e.imageUrl) && <img loading="lazy" src={publicAsset(e.imageUrl)} alt={e.company + ' experience'} />}
      </div></li>)}</ol></section>}
    {schools.length > 0 && <section><h2>Education &amp; certificates</h2><ol className="timeline">{schools.map(e => <li key={e.id}>
      <div className="timeline-date">{e.startYear} – {e.endYear ?? 'Present'}</div><div><h3>{e.degree}</h3><p>{e.institution}</p>
        {e.description && <p>{e.description}</p>}
        {webLink(e.certificateUrl) && <a className="text-link" href={webLink(e.certificateUrl)} target="_blank" rel="noreferrer">View certificate <ArrowUpRight size={16} /></a>}
      </div></li>)}</ol></section>}
    {achievements.length > 0 && <section><h2>Achievements</h2><ol className="timeline">{achievements.map(a => <li key={a.id}>
      <div className="timeline-date">{a.achievedOn && dateLabel(a.achievedOn)}</div><div><h3>{a.title}</h3>{a.description && <p>{a.description}</p>}
        {webLink(a.linkUrl) && <a className="text-link" href={webLink(a.linkUrl)} target="_blank" rel="noreferrer">View achievement <ArrowUpRight size={16} /></a>}
      </div></li>)}</ol></section>}
    {posts.length > 0 && <section><h2>Blog posts</h2>{posts.map(p => <details key={p.id}><summary>{p.title} <Plus size={18} /></summary><p>{p.content}</p></details>)}</section>}
    {quotes.length > 0 && <section><h2>Testimonials</h2>{quotes.map(t => <figure className="quote" key={t.id}>
      <blockquote>“{t.quote}”</blockquote><figcaption>{t.authorName}{t.authorRole && ' · ' + t.authorRole}</figcaption></figure>)}</section>}
  </div>
}
