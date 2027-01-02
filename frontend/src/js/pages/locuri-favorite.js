import '../shell.js'
import { getFavorites, renderPlaces } from '../places.js'
import { $, toast } from '../ui.js'

let places = await getFavorites()

function show() {
  renderPlaces($('#places'), places, (removed) => {
    places = places.filter((place) => place !== removed)
    show()
    toast('Scos de la favorite')
  })
  $('#empty').hidden = places.length > 0
  $('#count').textContent = places.length === 1 ? 'Un loc salvat' : `${places.length} locuri salvate`
}
show()
