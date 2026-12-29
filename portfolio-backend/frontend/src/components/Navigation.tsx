import { useEffect, useRef, useState } from 'react'
import { ArrowUpRight, Menu, X } from 'lucide-react'

const sections = [['studio', 'Home'], ['skills', 'Skills'], ['experience', 'Experience'], ['projects', 'Projects']] as const

export function Brand({ name }: { name: string }) {
  return <a className="brand" href="#studio" aria-label={name + ' — back to the studio'}>
    <span className="brand-mark" aria-hidden="true">fy<span>.</span></span>
    <span>{name}</span>
  </a>
}

export function Navigation({ name }: { name: string }) {
  const [open, setOpen] = useState(false)
  const [active, setActive] = useState('studio')
  const head = useRef<HTMLElement>(null)
  const toggle = useRef<HTMLButtonElement>(null)

  useEffect(() => {
    let frame = 0
    const trackSection = () => {
      frame = 0
      const threshold = Math.min(window.innerHeight * .35, 250)
      const ids = [...sections.map(([id]) => id), 'contact'].filter(id => document.getElementById(id))
      let current = 'studio'
      for (const id of ids) {
        if (document.getElementById(id)!.getBoundingClientRect().top <= threshold) current = id
      }
      if (window.scrollY + window.innerHeight >= document.documentElement.scrollHeight - 3) current = 'contact'
      setActive(current)
    }
    const onScroll = () => { if (!frame) frame = requestAnimationFrame(trackSection) }
    trackSection()
    window.addEventListener('scroll', onScroll, { passive: true })
    window.addEventListener('resize', onScroll)
    return () => {
      cancelAnimationFrame(frame)
      window.removeEventListener('scroll', onScroll)
      window.removeEventListener('resize', onScroll)
    }
  }, [])

  useEffect(() => {
    if (!open) return
    const closeOnEscape = (event: KeyboardEvent) => {
      if (event.key === 'Escape') { setOpen(false); toggle.current?.focus() }
    }
    const closeOutside = (event: PointerEvent) => {
      if (!head.current?.contains(event.target as Node)) setOpen(false)
    }
    const desktop = window.matchMedia('(min-width: 760px)')
    const closeOnDesktop = () => { if (desktop.matches) setOpen(false) }
    document.addEventListener('keydown', closeOnEscape)
    document.addEventListener('pointerdown', closeOutside)
    desktop.addEventListener('change', closeOnDesktop)
    return () => {
      document.removeEventListener('keydown', closeOnEscape)
      document.removeEventListener('pointerdown', closeOutside)
      desktop.removeEventListener('change', closeOnDesktop)
    }
  }, [open])

  return <header className="site-header" ref={head} onBlur={event => {
    if (open && event.relatedTarget && !head.current?.contains(event.relatedTarget as Node)) setOpen(false)
  }}>
    <div className="nav-inner" onClick={event => {
      if ((event.target as HTMLElement).closest('a')) setOpen(false)
    }}>
      <Brand name={name} />
      <button className="menu-toggle icon-button" aria-controls="primary-nav" aria-expanded={open}
        aria-label={open ? 'Close navigation' : 'Open navigation'} ref={toggle} onClick={() => setOpen(!open)}>
        {open ? <X /> : <Menu />}
      </button>
      <nav id="primary-nav" className={'main-nav' + (open ? ' is-open' : '')} aria-label="Main navigation">
        {sections.map(([id, label]) => <a key={id} href={'#' + id} aria-current={active === id ? 'location' : undefined}>{label}</a>)}
        <a className="mobile-contact" href="#contact" aria-current={active === 'contact' ? 'location' : undefined}>Contact</a>
      </nav>
      <a className="header-contact" href="#contact" aria-current={active === 'contact' ? 'location' : undefined}>Get in touch <ArrowUpRight size={16} /></a>
    </div>
  </header>
}
