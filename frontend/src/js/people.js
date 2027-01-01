import { escapeHtml } from './ui.js'

export const nameOf = (user) => user.displayName || user.username

// Initiala numelui, acoperita de poza de profil daca exista
export const avatar = (user) => `
  <span class="avatar">${escapeHtml(nameOf(user)[0].toUpperCase())}<img src="/api/users/${user.id}/photo" alt="" onerror="this.remove()"></span>`
