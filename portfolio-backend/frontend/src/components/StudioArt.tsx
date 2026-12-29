import { useState, type CSSProperties } from 'react'
import { avatarAssets } from '../data/publicPortfolio'

type Scene = 'introduction' | 'about' | 'workstation' | 'closing'

const descriptions: Record<Scene, string> = {
  introduction: 'A 3D portrait of Fameel in his navy hoodie at a lamp-lit studio desk.',
  about: 'Fameel taking a coffee break in his studio.',
  workstation: 'Over Fameel’s shoulder at his open laptop beside the brass desk lamp.',
  closing: 'Fameel standing beside his desk and the warm lamp in the night studio.',
}

export function StudioArt({ scene }: { scene: Scene }) {
  const [failed, setFailed] = useState(false)
  const hero = scene === 'introduction'
  if (failed) {
    return <div className={'studio-fallback scene-' + scene} role="img" aria-label="A softly lit FY desk figure in Fameel’s studio">
      <div className="fallback-figure"><b>FY</b></div><div className="fallback-laptop" /><div className="fallback-lamp" />
    </div>
  }
  const wall = scene === 'about' ? { '--wall': 'url(' + avatarAssets.about + ')' } as CSSProperties : undefined
  return <picture className={'studio-art scene-' + scene} style={wall}>
    {hero && <source media="(max-width: 759px)" srcSet={avatarAssets.introductionMobile} />}
    {scene === 'about' && <source media="(min-width: 760px) and (prefers-reduced-motion: no-preference)" srcSet={avatarAssets.aboutFigure} />}
    <img src={avatarAssets[scene]} alt={descriptions[scene]} decoding="async" loading={hero ? 'eager' : 'lazy'}
      fetchPriority={hero ? 'high' : 'auto'} onError={() => setFailed(true)} />
  </picture>
}
