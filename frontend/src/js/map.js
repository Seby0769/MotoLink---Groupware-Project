import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

export const IASI = [47.1585, 27.6014]
export const ROUTE_STYLE = { color: '#e53935', weight: 5, opacity: 0.95, lineCap: 'round' }

// Harta OpenStreetMap; aspectul intunecat vine din CSS (.leaflet-tile-pane)
export function createMap(element) {
  const map = L.map(element, { zoomControl: false }).setView(IASI, 13)
  L.control.zoom({ position: 'bottomright', zoomInTitle: 'Mărește', zoomOutTitle: 'Micșorează' }).addTo(map)
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',
    maxZoom: 19,
  }).addTo(map)
  return map
}

// Semn rotund cu o iconita sau o litera: kind da culoarea ('spot', 'incident', 'friend')
export const pin = (position, kind, html) =>
  L.marker(position, { icon: L.divIcon({ className: `pin pin-${kind}`, html, iconSize: [34, 34] }), zIndexOffset: kind === 'spot' ? 0 : 1000 })

// Punct pe harta: 'me' = pozitia mea, 'route' = capatul unui traseu
export const dot = (position, kind) =>
  L.marker(position, { icon: L.divIcon({ className: `dot dot-${kind}`, iconSize: [18, 18] }), keyboard: false })

export { L }
