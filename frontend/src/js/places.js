// Locurile si traseele din backend, afisate ca aceleasi carduri
import { api } from './api.js'
import { drawIcons, escapeHtml, formatKm, icon } from './ui.js'

// Backend-ul nu are poze pentru locuri; le avem aici, dupa id-ul din data.sql
const photoNames = {
  spots: { 1: 'lacul-rosu', 2: 'cheile-bicazului', 3: 'cheile-turzii', 4: 'cazanele-dunarii', 5: 'izvorul-muntelui' },
  routes: { 1: 'transfagarasan', 2: 'transalpina', 3: 'pasul-tihuta' },
}
const files = import.meta.glob('../images/*.webp', { eager: true, import: 'default', query: '?url' })
const photo = (kind, id) => files[`../images/${photoNames[kind][id]}.webp`]

export const heroPhoto = photo('routes', 1)

// kind este 'spots' sau 'routes', la fel ca in adresele API-ului
const toPlaces = ({ spots, routes }) => [
  ...spots.map((spot) => ({ ...spot, kind: 'spots' })),
  ...routes.map((route) => ({ ...route, kind: 'routes' })),
].map((place) => ({ ...place, photo: photo(place.kind, place.id) }))

export async function getPlaces() {
  const [spots, routes] = await Promise.all([api.get('/spots'), api.get('/routes')])
  // Cele cu poza primele
  return toPlaces({ spots, routes }).sort((a, b) => Boolean(b.photo) - Boolean(a.photo))
}

export const getFavorites = async () => toPlaces(await api.get('/favorites'))

export const mapLink = (place) => `harta.html#${place.kind}-${place.id}`

// Afiseaza cardurile; onToggle(place) e apelat dupa ce inima a fost salvata pe server
export function renderPlaces(container, places, onToggle) {
  container.innerHTML = places.map((place) => `
    <article class="place">
      ${place.photo
        ? `<img src="${place.photo}" alt="" loading="lazy" width="600" height="375">`
        : `<div class="no-photo">${icon(place.kind === 'routes' ? 'route' : 'map-pin')}</div>`}
      <button type="button" class="heart" aria-pressed="${place.favorite}"
              aria-label="${escapeHtml(place.name)}, la favorite">${icon('heart')}</button>
      <div class="place-body">
        <h2>${escapeHtml(place.name)}</h2>
        <p class="meta">${icon('map-pin')}${escapeHtml(place.city ?? 'România')}${
          place.kind === 'routes' ? ` · traseu de ${formatKm(place.lengthKm)} km` : ''}</p>
        <a href="${mapLink(place)}">Vezi pe hartă</a>
      </div>
    </article>`).join('')
  drawIcons()

  container.querySelectorAll('.heart').forEach((button, index) => {
    const place = places[index]
    button.addEventListener('click', async () => {
      button.disabled = true
      try {
        await api[place.favorite ? 'delete' : 'put'](`/favorites/${place.kind}/${place.id}`)
        place.favorite = !place.favorite
        button.setAttribute('aria-pressed', place.favorite)
        onToggle(place)
      } finally {
        button.disabled = false
      }
    })
  })
}
