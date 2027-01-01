// Live Ride. Cursa e tinuta de backend: el calculeaza distanta si anunta prietenii.
// Aici doar citim GPS-ul si trimitem pozitia. Ruleaza pe toate paginile (vezi shell.js),
// deci cursa continua cand userul navigheaza prin aplicatie.
import { api } from './api.js'

const MAX_ACCURACY_METERS = 50
const SEND_EVERY_MS = 3000

const IDLE = { active: false, startedAt: null, distanceKm: 0, speed: 0, position: null, path: [], gps: 'off' }
let ride = { ...IDLE } // gps: off | searching | ok | weak | denied | lost | offline
let watchId = null
let lastSent = 0
let sending = false
const listeners = []

export const getRide = () => ride
export const onRideChange = (listener) => { listeners.push(listener); listener(ride) }

function update(changes) {
  ride = { ...ride, ...changes }
  listeners.forEach((listener) => listener(ride))
}

// Cursa pornita pe alta pagina (sau pe alt dispozitiv) continua aici
async function resume() {
  try {
    const { id } = await api.get('/rides/current')
    const details = await api.get(`/rides/${id}`)
    const path = details.points.map((point) => [point.latitude, point.longitude])
    begin(details.ride, path)
  } catch (error) {
    if (error.status !== 404) throw error // 404 = nu am o cursa activa
  }
}

function begin({ startedAt, distanceKm }, path) {
  update({ ...IDLE, active: true, startedAt: Date.parse(startedAt), distanceKm, path, position: path.at(-1) ?? null })
  watch()
}

export async function startRide() {
  try {
    begin(await api.post('/rides'), [])
  } catch (error) {
    if (error.status !== 409) throw error
    await resume() // pornita deja in alta fereastra
  }
}

// Intoarce cursa incheiata
export async function stopRide() {
  const finished = await api.post('/rides/current/stop')
  end()
  return finished
}

function end() {
  navigator.geolocation?.clearWatch(watchId)
  watchId = null
  update({ active: false, startedAt: null, speed: 0, gps: 'off' })
}

function watch() {
  if (!navigator.geolocation) return update({ gps: 'lost' })
  if (watchId !== null) return
  update({ gps: 'searching' })
  watchId = navigator.geolocation.watchPosition(onPosition,
    (error) => update({ gps: error.code === error.PERMISSION_DENIED ? 'denied' : 'lost' }),
    { enableHighAccuracy: true, maximumAge: 1000, timeout: 20000 })
}

async function onPosition({ coords }) {
  if (coords.accuracy > MAX_ACCURACY_METERS) return update({ gps: 'weak' })

  const position = [coords.latitude, coords.longitude]
  const speed = coords.speed === null ? 0 : Math.max(0, coords.speed * 3.6) // m/s -> km/h
  update({ position, speed, gps: ride.gps === 'offline' ? 'offline' : 'ok' })

  // GPS-ul da pozitia cam o data pe secunda; serverului ii ajunge mai rar
  if (sending || Date.now() - lastSent < SEND_EVERY_MS) return
  sending = true
  lastSent = Date.now()
  try {
    const { distanceKm } = await api.post('/rides/current/location',
      { latitude: position[0], longitude: position[1], speedKmh: speed })
    if (ride.active) update({ distanceKm, path: [...ride.path, position], gps: 'ok' })
  } catch (error) {
    if (error.status === 404) end() // oprita din alta fereastra
    else if (ride.active) update({ gps: 'offline' }) // fara internet; urmatoarea pozitie reincearca
  } finally {
    sending = false
  }
}

export function formatElapsed(startedAt) {
  const seconds = startedAt ? Math.max(0, Math.floor((Date.now() - startedAt) / 1000)) : 0
  return [seconds / 3600, seconds / 60 % 60, seconds % 60]
    .map((part) => String(Math.floor(part)).padStart(2, '0')).join(':')
}

resume()
