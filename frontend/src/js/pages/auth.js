// Login si inregistrare. Formularul spune prin data-action ce endpoint foloseste.
import '../base.js'
import { api } from '../api.js'
import { $, drawIcons, onSubmit } from '../ui.js'

drawIcons()

const form = $('form')
onSubmit(form, async (data) => {
  await api.post(`/auth/${form.dataset.action}`, {
    ...Object.fromEntries(data),
    rememberMe: data.has('rememberMe'),
  })
  window.location.replace(form.dataset.next)
})

// Cine e deja logat nu are ce cauta aici
if ((await fetch('/api/users/me')).ok) window.location.replace('index.html')
