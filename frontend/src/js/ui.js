// Functii mici, folosite de toate paginile
import { ApiError } from './api.js'
import {
  createIcons, Cctv, LogOut, Toilet, Trash2, WifiOff, Wind,
  ArrowLeft, Bot, Camera, CarFront, Check, ChevronRight, CircleAlert, CloudSun, Coffee, Copy,
  Fuel, Gauge, Heart, HeartPulse, House, Image, LocateFixed, Map as MapIcon, MapPin, MapPinOff, MapPinPlus,
  MessageCircle, Pencil, Phone, Plus, RefreshCw, Route, Search, Send, Shield, Siren, SlidersHorizontal,
  SquareParking, Timer, TriangleAlert, Construction, UserPlus, UserRound, Users, Waves, Wrench, X,
} from 'lucide'

// Importam doar iconitele folosite, ca aplicatia sa ramana mica.
// Pentru una noua, adaug-o si aici: https://lucide.dev/icons
const icons = {
  Cctv, LogOut, Toilet, Trash2, WifiOff, Wind,
  ArrowLeft, Bot, Camera, CarFront, Check, ChevronRight, CircleAlert, CloudSun, Coffee, Copy, Fuel, Gauge,
  Heart, HeartPulse, House, Image, LocateFixed, Map: MapIcon, MapPin, MapPinOff, MapPinPlus, MessageCircle,
  Pencil, Phone, Plus, RefreshCw, Route, Search, Send, Shield, Siren, SlidersHorizontal, SquareParking,
  Timer, TriangleAlert, Construction, UserPlus, UserRound, Users, Waves, Wrench, X,
}

export const $ = (selector, root = document) => root.querySelector(selector)
export const $$ = (selector, root = document) => [...root.querySelectorAll(selector)]

// Textul scris de useri trece mereu pe aici inainte sa ajunga in HTML (protectie XSS)
const entities = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }
export const escapeHtml = (text) => String(text ?? '').replace(/[&<>"']/g, (char) => entities[char])

export const icon = (name) => `<i data-lucide="${name}"></i>`

// Transforma <i data-lucide="..."> in iconite. Se apeleaza dupa orice HTML adaugat din JS.
export const drawIcons = () => createIcons({ icons, attrs: { 'aria-hidden': 'true' } })

// Mesaj scurt in partea de jos a ecranului
let toastTimer
export function toast(message) {
  let element = $('.toast')
  if (!element) {
    element = document.createElement('div')
    element.className = 'toast'
    element.setAttribute('role', 'status')
    document.body.append(element)
  }
  element.textContent = message
  requestAnimationFrame(() => element.classList.add('show'))
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => element.classList.remove('show'), 3500)
}

// Trimite un formular: blocheaza butonul cat asteapta serverul si arata eroarea in .form-error
export function onSubmit(form, action) {
  form.addEventListener('submit', async (event) => {
    event.preventDefault()
    const button = $('[type=submit]', form)
    const errorBox = $('.form-error', form)
    button.disabled = true
    errorBox.textContent = ''
    try {
      await action(new FormData(form))
    } catch (error) {
      if (!(error instanceof ApiError)) throw error
      errorBox.textContent = error.message
    } finally {
      button.disabled = false
    }
  })
}

// ---------- Formatare ----------

const relative = new Intl.RelativeTimeFormat('ro', { numeric: 'auto' })
export function timeAgo(date) {
  const minutes = Math.round((Date.parse(date) - Date.now()) / 60000)
  if (minutes > -1) return 'chiar acum'
  if (minutes > -60) return relative.format(minutes, 'minute')
  if (minutes > -1440) return relative.format(Math.round(minutes / 60), 'hour')
  return relative.format(Math.round(minutes / 1440), 'day')
}

export const formatKm = (km, digits = 0) =>
  km.toLocaleString('ro-RO', { minimumFractionDigits: digits, maximumFractionDigits: Math.max(digits, 1) })

export const mapsUrl = (latitude, longitude) => `https://www.google.com/maps?q=${latitude},${longitude}`
