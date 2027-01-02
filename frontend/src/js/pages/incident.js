import '../shell.js'
import { api } from '../api.js'
import { createMap, pin } from '../map.js'
import { $, drawIcons, icon, onSubmit } from '../ui.js'

// ---------- Locul incidentului: GPS-ul, sau o apasare pe harta ----------

const map = createMap('map')
let marker = null
let chosen = false

function setPlace(latlng) {
  if (marker) marker.setLatLng(latlng)
  else marker = pin(latlng, 'incident', icon('triangle-alert')).addTo(map)
  drawIcons()
}
map.on('click', ({ latlng }) => { chosen = true; setPlace(latlng) })

navigator.geolocation?.getCurrentPosition(({ coords }) => {
  if (chosen) return // userul a ales deja alt loc
  setPlace([coords.latitude, coords.longitude])
  map.setView(marker.getLatLng(), 16)
}, () => {}, { enableHighAccuracy: true, timeout: 15000 })

// ---------- Trimitere ----------

const form = $('#incident')
onSubmit(form, async (data) => {
  if (!marker) {
    $('.form-error', form).textContent = 'Apasă pe hartă locul incidentului.'
    return
  }
  const { lat, lng } = marker.getLatLng()
  const incident = await api.post('/incidents', { ...Object.fromEntries(data), latitude: lat, longitude: lng })
  $('#see').href = `harta.html#incidents-${incident.id}`
  form.hidden = true
  $('#done').hidden = false
})
$('#again').addEventListener('click', () => window.location.reload())
