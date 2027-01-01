// Alertele SOS primite de la prieteni, afisate deasupra oricarei pagini
import { api } from './api.js'
import { sosTypes } from './labels.js'
import { nameOf } from './people.js'
import { listen } from './realtime.js'
import { $, drawIcons, escapeHtml, icon, mapsUrl, timeAgo } from './ui.js'

const box = document.createElement('div')
box.className = 'friend-alerts'
box.setAttribute('role', 'alert')
$('.topbar').after(box)

const alerts = new Map()
// Dupa "Am vazut", alerta ramane doar in pagina Prieteni, pana o inchide cel care a trimis-o
const keepSeen = document.body.dataset.tab === 'prieteni'

function show() {
  const visible = [...alerts.values()].filter((alert) => !alert.seenAt || keepSeen)
  box.innerHTML = visible.map((alert) => `
    <div class="banner banner-danger">
      ${icon('siren')}
      <div>
        <strong>${escapeHtml(nameOf(alert.user))} are nevoie de ajutor</strong>
        <p>${sosTypes[alert.type]} · ${timeAgo(alert.createdAt)}</p>
        <div class="banner-actions">
          <a href="${mapsUrl(alert.latitude, alert.longitude)}" target="_blank" rel="noopener" class="btn btn-primary">Vezi unde este</a>
          ${alert.seenAt ? '' : `<button type="button" class="btn" data-seen="${alert.id}">Am văzut</button>`}
        </div>
      </div>
    </div>`).join('')
  drawIcons()
}

function receive(alert) {
  if (alert.active) alerts.set(alert.id, alert)
  else alerts.delete(alert.id)
  show()
}

box.addEventListener('click', async ({ target }) => {
  if (target.dataset.seen) receive(await api.post(`/sos/${target.dataset.seen}/seen`))
})

listen('sos', (alert) => { receive(alert); if (alert.active) navigator.vibrate?.([300, 100, 300]) }, async () => {
  const received = await api.get('/sos/received')
  alerts.clear()
  for (const alert of received) alerts.set(alert.id, alert)
  show()
})
