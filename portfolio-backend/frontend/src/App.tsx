import { lazy, Suspense, useEffect, useRef, useState } from 'react'
import { ArrowDownRight, ArrowUpRight, Download, MapPin, RotateCw } from 'lucide-react'
import { fetchPortfolio, publicAsset, usePublishedApi } from './api/backend'
import { publicPortfolio, type Portfolio } from './data/publicPortfolio'
import { Brand, Navigation } from './components/Navigation'
import { Projects } from './components/Projects'
import { Skills } from './components/Skills'
import { Background } from './components/Background'
import { Contact } from './components/Contact'
import { StudioArt } from './components/StudioArt'

const AdminApp = lazy(() => import('./AdminApp').then(module => ({ default: module.AdminApp })))

export function App() {
  return /^\/(admin|login|register)(\/|$)/.test(location.pathname)
    ? <Suspense fallback={<main className="loading-screen">Opening your workspace…</main>}><AdminApp /></Suspense>
    : <PublicPortfolio />
}

function PublicPortfolio() {
  const [portfolio, setPortfolio] = useState<Portfolio | null>(usePublishedApi ? null : publicPortfolio)
  const [error, setError] = useState('')
  const [retry, setRetry] = useState(0)
  const main = useRef<HTMLElement>(null)
  const [failedPortrait, setFailedPortrait] = useState<string>()

  useEffect(() => {
    if (!usePublishedApi) return
    const controller = new AbortController()
    setError('')
    fetchPortfolio(controller.signal).then(setPortfolio).catch(e => {
      if (!controller.signal.aborted) setError(e instanceof Error ? e.message : 'Could not load the published portfolio.')
    })
    return () => controller.abort()
  }, [retry])

  useEffect(() => {
    if (!main.current || window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
    let context: { revert: () => void } | undefined
    let cancelled = false
    Promise.all([import('gsap'), import('gsap/ScrollTrigger')]).then(([gsapModule, triggerModule]) => {
      if (cancelled || !main.current) return
      const gsap = gsapModule.gsap
      const ScrollTrigger = triggerModule.ScrollTrigger
      gsap.registerPlugin(ScrollTrigger)
      context = gsap.context(() => {
        const sections = gsap.utils.toArray<HTMLElement>('.journey-scene')
        sections.forEach((section, index) => {
          const art = section.querySelector<HTMLElement>('.scene-art')
          const copy = section.querySelector<HTMLElement>('.scene-copy')
          if (!art || !copy || index === 0) return
          gsap.fromTo(art, { x: 120, opacity: .3 }, { x: 0, opacity: 1, ease: 'none', scrollTrigger: { trigger: section, start: 'top bottom', end: 'top 12%', scrub: true } })
          gsap.fromTo(copy, { y: 70, opacity: .45 }, { y: 0, opacity: 1, ease: 'none', scrollTrigger: { trigger: section, start: 'top 80%', end: 'top 30%', scrub: true } })
        })
      }, main)
    }).catch(() => undefined)
    return () => { cancelled = true; context?.revert() }
  }, [portfolio])

  if (usePublishedApi && !portfolio) return <main className="loading-screen" aria-live="polite"><p>{error || 'Opening the studio…'}</p>{error && <button className="primary-button" onClick={() => setRetry(value => value + 1)}>Retry <RotateCw size={16} /></button>}</main>

  const data = portfolio!
  const profile = data.profile
  const portrait = publicAsset(data.photoUrl)
  const resume = publicAsset(data.resumeUrl)
  const name = profile.name.trim() || 'Portfolio'
  const sections = [
    { id: 'skills', title: 'Skills', render: <Skills skills={data.skills} /> },
    { id: 'experience', title: 'Experience & education', render: <Background data={data} /> },
    { id: 'projects', title: 'Projects', render: <Projects projects={data.projects} /> },
  ]
  return <>
    <a className="skip-link" href="#main">Skip to content</a>
    <Navigation name={name} />
    <main id="main" ref={main} tabIndex={-1}>
      <section id="studio" className="journey-scene journey-home" aria-labelledby="name">
        <div className="scene-copy home-copy"><p className="eyebrow">A little corner of my world</p><h1 id="name">{name}<span className="accent">.</span></h1>
          {profile.title && <p className="scene-role">{profile.title}</p>}{profile.bio && <p className="scene-bio">{profile.bio}</p>}
          <div className="hero-actions">{resume && <a className="primary-button" href={resume} target="_blank" rel="noreferrer"><Download size={17} /> Résumé</a>}<a className="warm-link" href="#projects">Explore my work <ArrowDownRight size={17} /></a></div>
          {profile.location && <p className="scene-location"><MapPin size={16} />{profile.location}</p>}
        </div>
        <div className="scene-art home-art" aria-label="Portrait">{portrait && portrait !== failedPortrait ? <img src={portrait} alt={name} fetchPriority="high" onError={() => setFailedPortrait(portrait)} /> : <StudioArt scene="introduction" />}</div>
        <a className="scroll-cue" href="#skills">Scroll to explore <span>↓</span></a>
      </section>
      {sections.map((section, i) => <section id={section.id} key={section.id} className={'journey-scene journey-content journey-' + section.id}>
        <div className="scene-art supporting-art" aria-hidden="true"><img src={'/assets/avatar/' + ['studio-about.webp','studio-closing.webp','studio-work.webp'][i]} alt="" loading="lazy" /></div>
        <div className="scene-copy content-copy"><span className="scene-index">0{i + 1} / THE STUDIO</span><h2>{section.title}<span className="accent">.</span></h2><div className="section-data">{section.render}</div></div>
      </section>)}
      <section id="contact" className="journey-scene journey-contact"><div className="scene-art supporting-art" aria-hidden="true"><img src="/assets/avatar/studio-closing.webp" alt="" loading="lazy" /></div><div className="scene-copy content-copy"><span className="scene-index">04 / SAY HELLO</span><Contact contact={data.contact} /></div></section>
    </main>
    <footer className="studio-footer"><Brand name={name} /><span>© {new Date().getFullYear()} {name}</span><a href="#studio">Back to top <ArrowUpRight size={15} /></a></footer>
  </>
}
