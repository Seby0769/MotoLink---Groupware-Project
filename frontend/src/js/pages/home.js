import '../shell.js'
import { nameOf } from '../people.js'
import { getPlaces, heroPhoto, mapLink } from '../places.js'
import { formatElapsed, getRide, onRideChange, startRide, stopRide } from '../ride.js'
import { meReady } from '../session.js'
import { $, escapeHtml, formatKm, toast } from '../ui.js'

$('#ride-photo').src = heroPhoto

// ---------- Live Ride ----------

const toggle = $('#ride-toggle')

function showRide(ride) {
  toggle.checked = ride.active
  $('#ride-card').classList.toggle('active', ride.active)
  $('#ride-status').textContent = ride.active
    ? `${formatElapsed(ride.startedAt)} · ${formatKm(ride.distanceKm, 2)} km`
    : 'Înregistrează cursa și arată-le prietenilor unde ești'
}

toggle.addEventListener('change', async () => {
  toggle.disabled = true
  try {
    if (toggle.checked) await startRide()
    else toast(`Cursă salvată: ${formatKm((await stopRide()).distanceKm, 2)} km`)
  } finally {
    toggle.disabled = false
    showRide(getRide()) // daca serverul a refuzat, comutatorul revine la starea reala
  }
})
onRideChange(showRide)
setInterval(() => getRide().active && showRide(getRide()), 1000)

// ---------- Salut si sugestii ----------

meReady.then((me) => { $('#greeting').textContent = `Salut, ${nameOf(me)}!` })

const places = (await getPlaces()).filter((place) => place.photo)
$('#suggestions').innerHTML = places.map((place) => `
  <a href="${mapLink(place)}" class="suggestion">
    <img src="${place.photo}" alt="" loading="lazy" width="300" height="200">
    <strong>${escapeHtml(place.name)}</strong>
  </a>`).join('')
