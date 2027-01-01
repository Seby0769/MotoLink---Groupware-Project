import '../shell.js'
import { api } from '../api.js'
import { avatar, nameOf } from '../people.js'
import { listen } from '../realtime.js'
import { $, drawIcons, escapeHtml, icon, toast } from '../ui.js'

const riding = new Set() // id-urile prietenilor aflati acum in Live Ride

const button = (action, id, label, style = '') =>
  `<button type="button" class="btn ${style}" data-action="${action}" data-id="${id}">${label}</button>`

const person = (user, buttons) => `
  <article class="card friend">
    ${avatar(user)}
    <div>
      <h3>${escapeHtml(nameOf(user))}</h3>
      <span class="meta">@${escapeHtml(user.username)}</span>
      ${user.motorcycle ? `<span class="meta">${escapeHtml(user.motorcycle)}</span>` : ''}
      ${user.city ? `<span class="meta">${icon('map-pin')}${escapeHtml(user.city)}</span>` : ''}
      ${riding.has(user.id) ? '<a href="harta.html" class="pill">Pe drum acum</a>' : ''}
    </div>
    ${buttons}
  </article>`

// ---------- Prieteni si cereri ----------

let friends = []
let requests = []

function show() {
  $('#requests').innerHTML = requests.map(({ id, user, state }) => person(user, state === 'REQUEST_RECEIVED'
    ? button('accept', id, 'Acceptă', 'btn-primary') + button('reject', id, 'Refuză')
    : button('cancel', id, 'Anulează cererea'))).join('')
  $('#requests-section').hidden = requests.length === 0

  $('#friends').innerHTML = friends.map((user) => person(user,
    `<button type="button" class="btn-icon" data-action="remove" data-id="${user.id}"
             aria-label="Șterge prietenul ${escapeHtml(nameOf(user))}">${icon('trash-2')}</button>`)).join('')
  $('#empty').hidden = friends.length > 0
  drawIcons()
}

async function load() {
  [friends, requests] = await Promise.all([api.get('/friends'), api.get('/friends/requests')])
  show()
}

// ---------- Cautare ----------

let searchTimer
$('#search').addEventListener('input', () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(search, 300) // cautam cand userul se opreste din scris
})

async function search() {
  const query = $('#search').value.trim()
  const results = query.length < 2 ? [] : await api.get(`/friends/search?q=${encodeURIComponent(query)}`)
  if (query !== $('#search').value.trim()) return // intre timp s-a scris altceva

  $('#results').innerHTML = results.map(({ user, state }) => person(user, {
    NONE: button('add', user.id, 'Adaugă', 'btn-primary'),
    REQUEST_SENT: '<span class="meta">Cerere trimisă</span>',
    REQUEST_RECEIVED: '<span class="meta">Ți-a trimis o cerere</span>',
    FRIENDS: '<span class="meta">Prieten</span>',
  }[state])).join('')
  $('#no-results').hidden = query.length < 2 || results.length > 0
  drawIcons()
}

// ---------- Butoane ----------

const actions = {
  add: async (id) => { await api.post('/friends/requests', { userId: id }); toast('Cerere trimisă') },
  accept: async (id) => { await api.post(`/friends/requests/${id}/accept`); toast('Acum sunteți prieteni') },
  reject: (id) => api.delete(`/friends/requests/${id}`),
  cancel: (id) => api.delete(`/friends/requests/${id}`),
  remove: (id) => api.delete(`/friends/${id}`),
}

$('main').addEventListener('click', async ({ target }) => {
  const clicked = target.closest('[data-action]')
  if (!clicked) return
  const { action, id } = clicked.dataset
  if (action === 'remove' && !window.confirm('Ștergi acest prieten? Nu vă veți mai vedea cursele și alertele SOS.')) return
  clicked.disabled = true
  try {
    await actions[action](Number(id))
  } finally {
    await Promise.all([load(), search()])
  }
})

await load()

// ---------- Cine e pe drum ----------

listen('rides', ({ user, ride }) => {
  if (riding.has(user.id) === ride.active) return
  if (ride.active) riding.add(user.id)
  else riding.delete(user.id)
  show()
}, async () => {
  const rides = await api.get('/rides/friends')
  riding.clear()
  for (const { user } of rides) riding.add(user.id)
  show()
})
