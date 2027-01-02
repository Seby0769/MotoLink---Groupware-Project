import '../shell.js'
import { createMap, dot, L, ROUTE_STYLE } from '../map.js'
import { formatElapsed, getRide, onRideChange, startRide, stopRide } from '../ride.js'
import { $, drawIcons, formatKm, icon, toast } from '../ui.js'

const map = createMap('map')
const line = L.polyline([], ROUTE_STYLE).addTo(map)
let marker = null

// Bannerele din Design System, dupa starea GPS-ului: [culoare, iconita, titlu, text]
const banners = {
  searching: ['warning', 'refresh-cw', 'Căutăm semnal GPS…', 'Ține telefonul cu ecranul în sus, sub cer liber.'],
  weak: ['warning', 'refresh-cw', 'Semnal GPS slab', 'Poziția se actualizează când semnalul devine precis.'],
  lost: ['danger', 'map-pin-off', 'Semnal GPS pierdut', 'Poziția ta nu se mai actualizează.'],
  denied: ['danger', 'map-pin-off', 'Acces la locație refuzat', 'Permite locația din setările browserului.'],
  offline: ['danger', 'wifi-off', 'Fără conexiune', 'Prietenii nu îți văd poziția. Reîncercăm automat.'],
}

function showBanner(gps) {
  const banner = banners[gps]
  $('#banner').hidden = !banner
  if (!banner) return
  const [color, iconName, title, text] = banner
  $('#banner').className = `banner banner-${color}`
  $('#banner').innerHTML = `${icon(iconName)}<div><strong>${title}</strong><p>${text}</p></div>`
  drawIcons()
}

const showTime = () => { $('#time').textContent = formatElapsed(getRide().startedAt) }
let shown = {} // ultima stare afisata, ca sa redesenam doar ce s-a schimbat

onRideChange((ride) => {
  $('#speed').textContent = ride.speed.toFixed(0)
  $('#distance').textContent = formatKm(ride.distanceKm, 2)
  showTime()

  $('#pill').hidden = !ride.active
  $('#toggle').textContent = ride.active ? 'Oprește cursa' : 'Pornește cursa'
  $('#toggle').className = ride.active ? 'btn btn-outline' : 'btn btn-primary'
  $('#hint').hidden = ride.active
  if (ride.gps !== shown.gps) showBanner(ride.gps)
  if (ride.path !== shown.path) line.setLatLngs(ride.path)

  if (ride.position !== shown.position) {
    if (!ride.position) {
      marker?.remove()
      marker = null
    } else if (marker) {
      marker.setLatLng(ride.position)
      map.panTo(ride.position)
    } else {
      marker = dot(ride.position, 'me').addTo(map)
      map.setView(ride.position, 16)
    }
  }
  shown = ride
})

setInterval(showTime, 1000)

$('#toggle').addEventListener('click', async ({ target }) => {
  target.disabled = true
  try {
    if (getRide().active) toast(`Cursă salvată: ${formatKm((await stopRide()).distanceKm, 2)} km`)
    else await startRide()
  } finally {
    target.disabled = false
  }
})
