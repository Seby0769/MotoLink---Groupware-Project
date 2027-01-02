import '../shell.js'
import { api } from '../api.js'
import { nameOf } from '../people.js'
import { listen } from '../realtime.js'
import { $, drawIcons, escapeHtml, icon, mapsUrl, toast } from '../ui.js'

const HOLD_MS = 3000
const COUNTDOWN_SECONDS = 3

// ---------- Locatia ----------

let position = null // { latitude, longitude }, mereu cea mai noua

navigator.geolocation?.watchPosition(({ coords }) => {
  position = { latitude: coords.latitude, longitude: coords.longitude }
  $('#location').textContent = `${coords.latitude.toFixed(5)}, ${coords.longitude.toFixed(5)}`
  $('#map-link').href = mapsUrl(coords.latitude, coords.longitude)
  $('#map-link').hidden = false
}, () => {
  if (!position) $('#location').textContent = 'Nu am putut afla locația. Verifică permisiunea GPS.'
}, { enableHighAccuracy: true, timeout: 15000 })
if (!navigator.geolocation) $('#location').textContent = 'Browserul nu suportă localizarea GPS.'

// ---------- Butonul tinut apasat 3 secunde ----------

const button = $('#sos')
let holdTimer = null

function startHold() {
  if (holdTimer) return
  if (!$('input[name=type]:checked')) return toast('Alege întâi ce s-a întâmplat.')
  button.classList.add('holding') // CSS umple inelul in 3 secunde
  $('#sos-hint').textContent = 'Nu ridica degetul…'
  navigator.vibrate?.(50)
  holdTimer = setTimeout(() => { cancelHold(); startCountdown() }, HOLD_MS)
}

function cancelHold() {
  clearTimeout(holdTimer)
  holdTimer = null
  button.classList.remove('holding')
  $('#sos-hint').textContent = 'Ține apăsat 3 secunde'
}

button.addEventListener('pointerdown', startHold)
for (const event of ['pointerup', 'pointerleave', 'pointercancel', 'blur']) button.addEventListener(event, cancelHold)
button.addEventListener('contextmenu', (event) => event.preventDefault()) // meniul de la apasare lunga pe telefon
button.addEventListener('keydown', (event) => {
  if (event.key !== ' ' && event.key !== 'Enter') return
  event.preventDefault()
  if (!event.repeat) startHold()
})
button.addEventListener('keyup', cancelHold)

// ---------- Numaratoarea inversa ----------

const countdown = $('#countdown')
let countdownTimer = null

function startCountdown() {
  let left = COUNTDOWN_SECONDS
  $('#seconds').textContent = left
  countdown.showModal()
  navigator.vibrate?.([200, 100, 200])
  countdownTimer = setInterval(() => {
    left -= 1
    $('#seconds').textContent = left
    if (left === 0) { countdown.close(); send() }
  }, 1000)
}
countdown.addEventListener('close', () => clearInterval(countdownTimer))
$('#cancel').addEventListener('click', () => countdown.close())

// ---------- Trimiterea si rezultatul ----------

const result = $('#result')
let active = null // alerta mea activa

function openResult(title, text) {
  $('#result-title').textContent = title
  $('#result-text').textContent = text
  $('#retry').hidden = Boolean(active)
  $('#close-alert').textContent = active ? 'Sunt bine, închide alerta' : 'Înapoi'
  if (!result.open) result.showModal()
}

async function send() {
  if (!position) {
    return openResult('Alerta nu a plecat', 'Nu știm unde ești, deci nu am putut anunța pe nimeni. Sună la 112.')
  }
  openResult('Trimitem alerta…', 'Nu închide aplicația.')
  $('#retry').disabled = true
  try {
    showAlert(await api.post('/sos', { type: $('input[name=type]:checked').value, ...position }))
  } catch (error) {
    openResult('Alerta nu a plecat', `${error.message} Nu a fost anunțat nimeni. Sună la 112.`)
  } finally {
    $('#retry').disabled = false
  }
}
$('#retry').addEventListener('click', send)

function showAlert(alert) {
  active = alert
  const count = alert.recipients.length
  if (count === 0) {
    openResult('Sună acum la 112', 'Nu ai încă prieteni în aplicație, deci nu a fost anunțat nimeni.')
  } else {
    openResult('Alertă trimisă', `${count === 1 ? 'Un prieten primește' : `${count} prieteni primesc`} locația ta. Serviciile de urgență nu sunt anunțate: pentru ele sună la 112.`)
  }
  const row = (iconName, name, detail) =>
    `<span class="tile-icon">${icon(iconName)}</span><span><strong>${escapeHtml(name)}</strong>${escapeHtml(detail)}</span>`

  $('#people').innerHTML = alert.recipients.map(({ user, seenAt }) =>
    `<div>${row(seenAt ? 'check' : 'timer', nameOf(user), seenAt ? 'A văzut alerta' : 'Încă nu a văzut alerta')}</div>`).join('')
    + alert.emergencyContacts.map(({ name, phone }) =>
      `<a href="tel:${phone.replaceAll(' ', '')}">${row('phone', `Sună: ${name}`, phone)}</a>`).join('')
  $('#people').hidden = $('#people').childElementCount === 0
  drawIcons()
}

$('#close-alert').addEventListener('click', async () => {
  if (active) {
    await api.post(`/sos/${active.id}/close`)
    active = null
    $('#people').hidden = true
    toast('Alertă închisă. Prietenii au fost anunțați.')
  }
  result.close()
})
// Tasta Esc nu inchide fereastra, ca alerta sa nu ramana activa din greseala
result.addEventListener('cancel', (event) => event.preventDefault())

// Alerta activa dinainte (pagina redeschisa) si confirmarile "Am vazut" ale prietenilor
listen('sos-status', (alert) => { if (alert.active) showAlert(alert) }, async () => {
  try {
    showAlert(await api.get('/sos/active'))
  } catch (error) {
    if (error.status !== 404) throw error // 404 = nu am o alerta activa
  }
})
