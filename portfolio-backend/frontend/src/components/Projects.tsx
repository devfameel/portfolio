import { useState } from 'react'
import { ArrowLeft, ArrowRight, ArrowUpRight, Code2, Folder, Github, Mail, UserRound } from 'lucide-react'
import { publicAsset, webLink } from '../api/backend'
import type { Project } from '../data/publicPortfolio'
import { StudioArt } from './StudioArt'

const modules = [{ label: 'Profile', icon: UserRound }, { label: 'Projects', icon: Folder }, { label: 'Contact', icon: Mail }]

function LaptopPreview({ project }: { project: Project }) {
  const src = publicAsset(project.imageUrls?.[0])
  const [failedSrc, setFailedSrc] = useState<string>()
  const isApi = project.preview === 'api' || project.title === 'Portfolio Backend API'
  return <div className="work-scene" data-camera>
    <div className="work-stage">
      <StudioArt scene="workstation" />
      <div className="laptop-preview" data-preview-for={project.title}>
        {src && src !== failedSrc ? <img className="project-image" src={src} loading="lazy" alt={project.title + ' preview'} onError={() => setFailedSrc(src)} /> :
          <div className="screen-interface">
            <div className="screen-toolbar" aria-hidden="true"><i /><i /><i /></div>
            <strong><Code2 aria-hidden="true" /><span>{isApi ? 'API overview' : project.title}</span></strong>
            {isApi ? <ul>{modules.map(({ label, icon: Icon }) => <li key={label}><Icon aria-hidden="true" />{label}</li>)}</ul> :
              <div className="screen-stack">{project.techStack.slice(0, 3).join(' · ')}</div>}
          </div>}
      </div>
    </div>
  </div>
}

export function Projects({ projects }: { projects: Project[] }) {
  const [index, setIndex] = useState(0)
  const ordered = [...projects].sort((a, b) => Number(b.featured) - Number(a.featured))
  const current = Math.min(index, Math.max(0, ordered.length - 1))
  const project = ordered[current]
  return <section className="section projects-section" tabIndex={-1} aria-labelledby="projects-title">
    <div className="section-inner">
      <div className="section-heading">
        <h2 id="projects-title">Featured projects<span className="mint">.</span></h2>
        {ordered.length > 1 && <div className="project-controls">
          <span className="mono" aria-live="polite">{current + 1} / {ordered.length}</span>
          <button type="button" className="icon-button" aria-label="Previous project" onClick={() => setIndex((current + ordered.length - 1) % ordered.length)}><ArrowLeft size={19} /></button>
          <button type="button" className="icon-button" aria-label="Next project" onClick={() => setIndex((current + 1) % ordered.length)}><ArrowRight size={19} /></button>
        </div>}
      </div>
      {project ? <article className="project-card">
        <LaptopPreview project={project} />
        <div className="project-details" aria-live="polite">
          <div className="project-type"><Folder size={17} aria-hidden="true" /> {project.preview === 'api' || project.title === 'Portfolio Backend API' ? 'Backend development' : 'Project'}</div>
          <h3>{project.title}</h3>
          <p>{project.description}</p>
          <ul className="tags" aria-label="Technology stack">{project.techStack.map((tech, i) => <li key={tech + i}>{tech}</li>)}</ul>
          <div className="links">
            {webLink(project.githubUrl) && <a href={webLink(project.githubUrl)} target="_blank" rel="noreferrer"><Github size={17} /> GitHub <ArrowUpRight size={15} /></a>}
            {webLink(project.liveUrl) && <a href={webLink(project.liveUrl)} target="_blank" rel="noreferrer">Live demo <ArrowUpRight size={16} /></a>}
          </div>
        </div>
      </article> : <p className="empty-state">Projects will appear here when published.</p>}
    </div>
  </section>
}
