import '../shell.js'
import { api } from '../api.js'
import { facilities, facilityIcons, incidentTypes, levels, roadConditions, routeTypes } from '../labels.js'
import { createMap, dot, L, pin, ROUTE_STYLE } from '../map.js'
import { nameOf } from '../people.js'
import { listen } from '../realtime.js'
import { meReady } from '../session.js'
import { $, $$, drawIcons, escapeHtml, formatKm, icon, timeAgo, toast } from '../ui.js'

const map = createMap('map')
const routeLayer = L.featureGroup().addTo(map)
const form = $('#filters')
const sheet = $('#filter-sheet')
const MAX_DISTANCE = form.elements.distance.max

// Lista nu contine punctele si facilitatile, asa ca cerem si detaliile fiecarui traseu.
// Filtrarea se face apoi aici, ca panoul sa arate pe loc cate trasee raman.
async function loadRoutes() {
  const list = await api.get('/routes')
  const routes = await Promise.all(list.map(({ id }) => api.get(`/routes/${id}`)))
  return routes.map((route) => ({ ...route, points: route.points.map((point) => [point.latitude, point.longitude]) }))
}
let routes = []

// ---------- Filtrare ----------

function filteredRoutes() {
  const data = new FormData(form)
  const type = $('input[name=type]:checked').value
  return routes.filter((route) =>
    (type === 'all' || route.routeType === type)
    && (data.get('difficulty') === 'all' || route.difficulty === data.get('difficulty'))
    && (data.get('road') === 'all' || route.roadCondition === data.get('road'))
    && route.lengthKm <= Number(data.get('distance'))
    && data.getAll('facilities').every((facility) => route.facilities.includes(facility)))
}

function updateSheet() {
  const count = filteredRoutes().length
  $('#distance-value').textContent = `${form.elements.distance.value} km`
  $('#apply').textContent = count === 1 ? 'Arată un traseu' : `Arată ${count} trasee`
}

function countActiveFilters() {
  const data = new FormData(form)
  return (data.get('difficulty') !== 'all') + (data.get('road') !== 'all')
    + (data.get('distance') !== MAX_DISTANCE) + data.getAll('facilities').length
}

// ---------- Trasee ----------

function showRoutes() {
  const found = filteredRoutes()
  routeLayer.clearLayers()

  $('#count').textContent = found.length === 1 ? 'Un traseu găsit' : `${found.length} trasee găsite`
  $('#empty').hidden = found.length > 0
  $('#filter-count').textContent = countActiveFilters() || ''
  $('#routes').innerHTML = found.map((route) => `
    <li><button type="button" class="route" data-id="${route.id}">
      <span class="route-head"><strong>${escapeHtml(route.name)}</strong><b>${formatKm(route.lengthKm)} km</b></span>
      <span class="meta">${[routeTypes[route.routeType], levels[route.difficulty], roadConditions[route.roadCondition]].join(' · ')}</span>
      <span class="facilities">${route.facilities.map((name) =>
        `<span>${icon(facilityIcons[name])}${facilities[name]}</span>`).join('')}</span>
    </button></li>`).join('')
  drawIcons()

  for (const route of found) {
    route.line = L.polyline(route.points, ROUTE_STYLE).on('click', () => selectRoute(route)).addTo(routeLayer)
    dot(route.points[0], 'route').addTo(routeLayer)
    dot(route.points.at(-1), 'route').addTo(routeLayer)
  }
  for (const button of $$('.route')) {
    button.addEventListener('click', () => selectRoute(found.find(({ id }) => id === Number(button.dataset.id))))
  }
  if (found.length) map.fitBounds(routeLayer.getBounds(), { padding: [40, 40] })
}

// Traseul ales ramane rosu, celelalte se estompeaza
function selectRoute(route) {
  routeLayer.eachLayer((layer) => layer.setStyle?.({ opacity: 0.25 }))
  route.line.setStyle({ opacity: 1 }).bringToFront()
  map.fitBounds(route.line.getBounds(), { padding: [50, 50] })
  for (const button of $$('.route')) button.classList.toggle('selected', Number(button.dataset.id) === route.id)
  $('.route.selected').scrollIntoView({ block: 'nearest' })
}

for (const input of $$('input[name=type]')) input.addEventListener('change', showRoutes)
$('#open-filters').addEventListener('click', () => { updateSheet(); sheet.showModal() })
form.addEventListener('input', updateSheet)
form.addEventListener('reset', () => setTimeout(updateSheet)) // dupa ce browserul goleste campurile
sheet.addEventListener('close', showRoutes)
sheet.addEventListener('click', (event) => event.target === sheet && sheet.close()) // apasare in afara panoului

// ---------- Locuri ----------

const markers = {} // 'spots-3' -> marker; aceleasi nume ca in adresa paginii (harta.html#spots-3)

function addSpot(spot) {
  const marker = pin([spot.latitude, spot.longitude], 'spot', icon('map-pin')).addTo(map)
  marker.bindPopup(`<strong>${escapeHtml(spot.name)}</strong>`)
  // Detaliile (parcare, facilitati) se cer abia cand userul deschide locul
  marker.once('popupopen', async () => {
    const details = await api.get(`/spots/${spot.id}`)
    marker.setPopupContent(`
      <strong>${escapeHtml(details.name)}</strong>
      <p>${escapeHtml(details.description ?? '')}</p>
      ${details.parkingFree === null ? '' : `<p>Parcare: ${details.parkingFree} din ${details.parkingTotal ?? '?'} locuri libere</p>`}
      <p>${details.facilities.map((name) => facilities[name]).join(' · ')}</p>`)
  })
  markers[`spots-${spot.id}`] = marker
}

// ---------- Incidente ----------

function addIncident(incident, me) {
  const marker = pin([incident.latitude, incident.longitude], 'incident', icon('triangle-alert')).addTo(map)
  const popup = document.createElement('div')
  popup.innerHTML = `
    <strong>${incidentTypes[incident.type]}</strong>
    <p>${escapeHtml(incident.description ?? '')}</p>
    <p>@${escapeHtml(incident.reportedByUsername)} · ${timeAgo(incident.createdAt)}</p>
    ${incident.reportedByUsername === me.username ? '<button type="button" class="btn">Marchează rezolvat</button>' : ''}`
  popup.querySelector('button')?.addEventListener('click', async () => {
    await api.post(`/incidents/${incident.id}/resolve`)
    marker.remove()
    toast('Incident rezolvat')
  })
  marker.bindPopup(popup)
  markers[`incidents-${incident.id}`] = marker
}

// ---------- Prietenii aflati in Live Ride ----------

const friends = new Map()

function showFriend({ user, ride }) {
  const marker = friends.get(user.id)
  if (!ride.active || ride.latitude === null) {
    marker?.remove()
    friends.delete(user.id)
    return
  }
  const position = [ride.latitude, ride.longitude]
  if (marker) return marker.setLatLng(position)
  friends.set(user.id, pin(position, 'friend', escapeHtml(nameOf(user)[0].toUpperCase()))
    .bindPopup(`<strong>${escapeHtml(nameOf(user))}</strong><p>Este pe drum acum</p>`).addTo(map))
}

listen('rides', showFriend, async () => {
  const rides = await api.get('/rides/friends')
  for (const marker of friends.values()) marker.remove()
  friends.clear()
  rides.forEach(showFriend)
})

// ---------- Pozitia mea ----------

let myMarker = null
navigator.geolocation?.watchPosition(({ coords }) => {
  const position = [coords.latitude, coords.longitude]
  if (myMarker) myMarker.setLatLng(position)
  else myMarker = dot(position, 'me').bindPopup('Locația mea').addTo(map)
}, () => {}, { enableHighAccuracy: true, timeout: 15000 })

$('#locate').addEventListener('click', () =>
  myMarker ? map.setView(myMarker.getLatLng(), 15) : toast('Locația ta nu este disponibilă. Verifică permisiunea GPS.'))

// ---------- Pornire ----------

const [me, loadedRoutes, spots, incidents] = await Promise.all([
  meReady, loadRoutes(), api.get('/spots'), api.get('/incidents'),
])
routes = loadedRoutes
spots.forEach(addSpot)
incidents.forEach((incident) => addIncident(incident, me))
showRoutes() // deseneaza si iconitele semnelor

// Locul din adresa paginii, ex. harta.html#routes-4 (linkul "Vezi pe harta")
const target = window.location.hash.slice(1)
const route = routes.find(({ id }) => target === `routes-${id}`)
if (route) selectRoute(route)
if (markers[target]) {
  map.setView(markers[target].getLatLng(), 14, { animate: false })
  markers[target].openPopup()
}
