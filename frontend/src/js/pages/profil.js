import '../shell.js'
import { api } from '../api.js'
import { levels } from '../labels.js'
import { avatar, nameOf } from '../people.js'
import { shrinkPhoto } from '../photo.js'
import { meReady } from '../session.js'
import { $, drawIcons, escapeHtml, formatKm, icon, onSubmit, toast } from '../ui.js'

let me = await meReady

// ---------- Profil ----------

function show() {
  $('#avatar').innerHTML = avatar(me)
  $('#name').textContent = nameOf(me)
  $('#username').textContent = `@${me.username}`
  $('#city').textContent = me.city ?? ''
  $('#bio').textContent = me.bio ?? ''
  $('#motorcycle').textContent = me.motorcycle || 'Adaugă motocicleta ta din „Editează profilul”.'
  $('#level').textContent = me.experienceLevel ? `Nivel: ${levels[me.experienceLevel].toLowerCase()}` : ''
}

const dialog = $('#edit')
const form = $('#edit-form')
$('#open-edit').addEventListener('click', () => {
  for (const name of ['displayName', 'motorcycle', 'city', 'bio', 'experienceLevel']) {
    form.elements[name].value = me[name] ?? ''
  }
  dialog.showModal()
})
$('#close-edit').addEventListener('click', () => dialog.close())
onSubmit(form, async (data) => {
  const profile = Object.fromEntries(data)
  me = await api.put('/users/me', { ...profile, experienceLevel: profile.experienceLevel || null })
  show()
  dialog.close()
  toast('Profil salvat')
})

$('#photo').addEventListener('change', async ({ target }) => {
  const photo = await shrinkPhoto(target.files[0])
  target.value = ''
  if (!photo) return toast('Fișierul ales nu este o imagine.')
  const data = new FormData()
  data.append('file', photo, 'profil.jpg')
  await api.put('/users/me/photo', data)
  window.location.reload() // browserul tine minte poza veche la aceeasi adresa
})

$('#logout').addEventListener('click', async () => {
  await api.post('/auth/logout')
  window.location.replace('login.html')
})

// ---------- Contacte de urgenta ----------

async function loadContacts() {
  const contacts = await api.get('/emergency-contacts')
  $('#contacts').innerHTML = contacts.map((contact) => `
    <div>
      <span class="tile-icon">${icon('phone')}</span>
      <span class="grow"><strong>${escapeHtml(contact.name)}</strong>${
        escapeHtml([contact.relation, contact.phone].filter(Boolean).join(' · '))}</span>
      <button type="button" class="btn-icon" data-id="${contact.id}"
              aria-label="Șterge contactul ${escapeHtml(contact.name)}">${icon('trash-2')}</button>
    </div>`).join('')
  $('#contacts').hidden = contacts.length === 0
  drawIcons()
}

$('#contacts').addEventListener('click', async ({ target }) => {
  const button = target.closest('[data-id]')
  if (!button || !window.confirm('Ștergi acest contact de urgență?')) return
  await api.delete(`/emergency-contacts/${button.dataset.id}`)
  await loadContacts()
})

const contactDialog = $('#contact')
$('#open-contact').addEventListener('click', () => contactDialog.showModal())
$('#close-contact').addEventListener('click', () => contactDialog.close())
onSubmit($('#contact-form'), async (data) => {
  await api.post('/emergency-contacts', Object.fromEntries(data))
  $('#contact-form').reset()
  contactDialog.close()
  await loadContacts()
})

// ---------- Cifre ----------

async function loadStats() {
  const stats = await api.get('/users/me/stats')
  $('#friends').textContent = stats.friends
  $('#rides').textContent = stats.rides
  $('#km').textContent = formatKm(stats.totalKm)
  $('#favorites').textContent = stats.favorites
}

show()
await Promise.all([loadContacts(), loadStats()])
