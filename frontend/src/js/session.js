import { api } from './api.js'

// Userul logat. In pagini: const me = await meReady
// Daca nimeni nu e logat, api.js deschide pagina de login.
export const meReady = api.get('/users/me')
