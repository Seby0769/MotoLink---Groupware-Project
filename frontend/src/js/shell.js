// Partile comune ale paginilor cu user logat: bara de jos, meniul "+", alertele SOS si Live Ride.
// Fiecare pagina spune ce tab e activ prin <body data-tab="harta">.
import './base.js'
import './friend-alerts.js'
import './ride.js'
import './session.js'
import { ApiError } from './api.js'
import { $, drawIcons, icon, toast } from './ui.js'

const tabs = [
  ['acasa', 'index.html', 'house', 'Acasă'],
  ['prieteni', 'prieteni.html', 'users', 'Prieteni'],
  null, // locul butonului "+"
  ['harta', 'harta.html', 'map', 'Hartă'],
  ['profil', 'profil.html', 'user-round', 'Profil'],
]

const activeTab = document.body.dataset.tab
const tabLink = ([id, href, iconName, label]) =>
  `<a href="${href}" ${id === activeTab ? 'aria-current="page"' : ''}>${icon(iconName)}<span>${label}</span></a>`

document.body.insertAdjacentHTML('beforeend', `
  <nav class="tabbar" aria-label="Meniu principal">
    ${tabs.map((tab) => tab ? tabLink(tab)
      : `<button type="button" class="tab-add" popovertarget="quick-menu" aria-label="Adaugă">${icon('plus')}</button>`).join('')}
  </nav>
  <div id="quick-menu" class="quick-menu" popover>
    <a href="incident.html">${icon('triangle-alert')}<span><strong>Raportează incident</strong>Anunță un pericol pe drum</span></a>
    <a href="favorite.html">${icon('map-pin-plus')}<span><strong>Adaugă loc favorit</strong>Salvează un loc pentru mai târziu</span></a>
    <a href="live-ride.html">${icon('route')}<span><strong>Pornește o cursă</strong>Înregistrează drumul cu Live Ride</span></a>
  </div>`)

$('#quick-menu').addEventListener('toggle', (event) => {
  $('.tab-add').classList.toggle('open', event.newState === 'open')
})

drawIcons()

// O eroare de la server pe care pagina nu a tratat-o ea insasi apare ca mesaj scurt
function showError(error, event) {
  if (!(error instanceof ApiError)) return
  event.preventDefault()
  toast(error.message)
}
window.addEventListener('unhandledrejection', (event) => showError(event.reason, event))
window.addEventListener('error', (event) => showError(event.error, event))
