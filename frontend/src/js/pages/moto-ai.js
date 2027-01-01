import '../shell.js'
import { $, $$ } from '../ui.js'

const input = $('#question')

function addMessage(text, from) {
  const message = document.createElement('p')
  message.className = `message message-${from}`
  message.textContent = text
  $('#messages').append(message)
  message.scrollIntoView({ block: 'end' })
}

for (const button of $$('.suggest')) {
  button.addEventListener('click', () => { input.value = button.textContent.trim(); input.focus() })
}

$('#ask').addEventListener('submit', (event) => {
  event.preventDefault()
  const text = input.value.trim()
  if (!text) return
  $('#welcome').hidden = true
  addMessage(text, 'me')
  addMessage('Asistentul AI nu este încă conectat la server.', 'ai')
  input.value = ''
})
