import '../shell.js'
import { getPlaces, renderPlaces } from '../places.js'
import { $, toast } from '../ui.js'

// Cautarea nu tine cont de diacritice: "fagarasan" gaseste "Transfăgărășan"
const normalize = (text) => text.toLowerCase().normalize('NFD').replace(/\p{M}/gu, '')

const places = await getPlaces()

function show() {
  const query = normalize($('#search').value.trim())
  const found = places.filter((place) => normalize(`${place.name} ${place.city ?? ''}`).includes(query))
  renderPlaces($('#places'), found, (place) =>
    toast(place.favorite ? 'Adăugat la favorite' : 'Scos de la favorite'))
  $('#empty').hidden = found.length > 0
}

$('#search').addEventListener('input', show)
show()
