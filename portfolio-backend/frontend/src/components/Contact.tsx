import { useRef, useState, type FormEvent } from 'react'
import { ArrowUpRight, Check, Github, Linkedin, Link2, Mail, Send } from 'lucide-react'
import { contactOwnerId, submitContact, webLink, type ContactMessage } from '../api/backend'
import type { Portfolio } from '../data/publicPortfolio'

const emptyMessage: ContactMessage = { senderName: '', senderEmail: '', message: '' }

export function Contact({ contact }: { contact: Portfolio['contact'] }) {
  const [draft, setDraft] = useState(emptyMessage)
  const [state, setState] = useState<'idle' | 'sending' | 'error' | 'success'>('idle')
  const [feedback, setFeedback] = useState('')
  const busy = useRef(false)
  const ownerId = contactOwnerId
  const configured = ownerId !== null
  const socialLinks = (contact.socialLinks || []).map(webLink).filter((url): url is string => Boolean(url))
  const email = contact.email?.trim()
  const mailto = email && /^[^\s@?&]+@[^\s@?&]+\.[^\s@?&]+$/.test(email) ? 'mailto:' + encodeURIComponent(email).replace('%40', '@') : undefined
  const hasLinks = Boolean(mailto || webLink(contact.linkedInUrl) || webLink(contact.githubUrl) || socialLinks.length)

  function change(key: keyof ContactMessage, value: string) {
    setDraft(current => ({ ...current, [key]: value }))
    if (state !== 'idle') { setState('idle'); setFeedback('') }
  }

  async function send(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!ownerId || busy.current) return
    const message = { senderName: draft.senderName.trim(), senderEmail: draft.senderEmail.trim(), message: draft.message.trim() }
    if (!message.senderName || !message.message) {
      setState('error'); setFeedback('Please enter your name and a message.'); return
    }
    busy.current = true
    setState('sending')
    setFeedback('Sending your message…')
    try {
      await submitContact(ownerId, message)
      setDraft(emptyMessage)
      setState('success'); setFeedback('Message sent. Thank you for getting in touch.')
    } catch (error) {
      setState('error'); setFeedback(error instanceof Error ? error.message : 'Something went wrong. Please try again.')
    } finally {
      busy.current = false
    }
  }

  return <section className="section contact-section" tabIndex={-1} aria-labelledby="contact-title">
    <div className="section-inner contact-layout">
      <div className="contact-intro"><h2 id="contact-title">Get in touch<span className="mint">.</span></h2>
        <p>Send a message or use one of the published contact links.</p>
        {hasLinks && <div className="links contact-links">
          {mailto && <a href={mailto}><Mail size={17} /> Email me <ArrowUpRight size={14} /></a>}
          {webLink(contact.linkedInUrl) && <a href={webLink(contact.linkedInUrl)} target="_blank" rel="noreferrer"><Linkedin size={16} /> LinkedIn</a>}
          {webLink(contact.githubUrl) && <a href={webLink(contact.githubUrl)} target="_blank" rel="noreferrer"><Github size={16} /> GitHub</a>}
          {socialLinks.map((url, i) => <a href={url} key={url + i} target="_blank" rel="noreferrer"><Link2 size={16} />{new URL(url).hostname}</a>)}
        </div>}
      </div>
      <form className="contact-form" onSubmit={send} aria-label="Contact Fameel" aria-busy={state === 'sending'}>
        <fieldset disabled={!configured || state === 'sending'}>
          <div className="form-row">
            <label>Your name<input name="senderName" autoComplete="name" required maxLength={150} value={draft.senderName}
              onChange={e => change('senderName', e.target.value)} /></label>
            <label>Email address<input name="senderEmail" type="email" autoComplete="email" required maxLength={254} value={draft.senderEmail}
              onChange={e => change('senderEmail', e.target.value)} /></label>
          </div>
          <label>Message<textarea name="message" rows={5} required maxLength={4000} value={draft.message}
            onChange={e => change('message', e.target.value)} /></label>
          {configured && <button className="primary-button" type="submit">{state === 'sending' ? 'Sending…' : 'Send message'} <Send size={16} /></button>}
        </fieldset>
        {configured ? <p className={'form-status ' + state} role="status" aria-live="polite">{state === 'success' && <Check size={18} />}{feedback}</p> :
          <p className="form-offline"><Mail size={17} /> {hasLinks ? 'The form is offline. You can reach me through the contact links.' : 'The contact form is currently offline.'}</p>}
      </form>
    </div>
  </section>
}
