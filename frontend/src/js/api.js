// Toate cererile catre backend trec pe aici.

// Eroarea trimisa de backend (ErrorResponse.java). status 0 = serverul nu a raspuns.
export class ApiError extends Error {
  constructor(status, body) {
    super(Object.values(body?.fieldErrors ?? {})[0] ?? body?.message ?? 'Serverul nu răspunde. Încearcă din nou.')
    this.status = status
  }
}

const csrfToken = () => document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]+)/)?.[1]

async function request(method, path, body) {
  const options = { method, headers: {} }

  if (method !== 'GET') {
    // Backend-ul pune tokenul CSRF intr-un cookie la primul raspuns; il trimitem inapoi in header
    if (!csrfToken()) await fetch('/api/users/me').catch(() => {})
    options.headers['X-XSRF-TOKEN'] = csrfToken() ?? ''
  }
  if (body instanceof FormData) {
    options.body = body // pentru poze; browserul pune singur Content-Type
  } else if (body) {
    options.headers['Content-Type'] = 'application/json'
    options.body = JSON.stringify(body)
  }

  let response
  try {
    response = await fetch(`/api${path}`, options)
  } catch {
    throw new ApiError(0)
  }

  // Sesiune expirata sau user nelogat. Promisiunea nu se mai termina: pagina se schimba oricum.
  if (response.status === 401 && !path.startsWith('/auth/')) {
    window.location.href = 'login.html'
    return new Promise(() => {})
  }
  const json = await response.json().catch(() => null) // 204 nu are continut
  if (!response.ok) throw new ApiError(response.status, json)
  return json
}

export const api = {
  get: (path) => request('GET', path),
  post: (path, body) => request('POST', path, body),
  put: (path, body) => request('PUT', path, body),
  delete: (path) => request('DELETE', path),
}
