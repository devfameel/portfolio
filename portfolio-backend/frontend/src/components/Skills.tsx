import { Braces, Coffee, Database, Layers3, Leaf } from 'lucide-react'
import { publicAsset } from '../api/backend'
import type { Skill } from '../data/publicPortfolio'

function categoryName(category: string) {
  if (category === category.toUpperCase()) return category.charAt(0) + category.slice(1).toLowerCase()
  return category
}

function skillIcon(name: string) {
  const skill = name.toLowerCase()
  if (skill.includes('jpa')) return Layers3
  if (skill.includes('spring')) return Leaf
  if (skill.includes('java')) return Coffee
  if (skill.includes('sql')) return Database
  return Braces
}

export function Skills({ skills }: { skills: Skill[] }) {
  const categories = [...new Set(skills.map(skill => skill.category))]
  return <section className="section skills-section" tabIndex={-1} aria-labelledby="skills-title">
    <div className="section-inner skills-layout">
      <div className="skills-copy"><h2 id="skills-title">My skills<span className="mint">.</span></h2></div>
      {skills.length > 0 ? <>
        <ul className="skill-orbits" aria-label="Technology skills" data-animate>{skills.map((skill, i) => {
          const Icon = skillIcon(skill.name)
          return <li className={'orb orb-' + (i % 4)} key={skill.name + i}>
            {publicAsset(skill.photoUrl) ? <img src={publicAsset(skill.photoUrl)} loading="lazy" alt="" /> : <Icon aria-hidden="true" />}
            <span>{skill.name}</span></li>
        })}</ul>
        <div className="skill-groups">{categories.map(category => <div key={category}>
          <h3>{categoryName(category)}</h3><ul className="tags">{skills.filter(s => s.category === category).map((s, i) => <li key={s.name + i}>{s.name}</li>)}</ul>
        </div>)}</div>
      </> : <p className="empty-state">Skills will appear here when published.</p>}
    </div>
  </section>
}
