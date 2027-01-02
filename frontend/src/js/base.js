// Stilurile si antetul cu logo, folosite si de paginile fara meniu (login, inregistrare)
import '@fontsource-variable/inter'
import '@fontsource-variable/inter/wght-italic.css'
import '../styles/tokens.css'
import '../styles/base.css'
import '../styles/components.css'
import '../styles/pages.css'

document.body.insertAdjacentHTML('afterbegin', `
  <header class="topbar">
    <a href="index.html" class="logo" aria-label="MotoLink, acasă">
      <svg viewBox="0 0 34 16" aria-hidden="true">
        <path class="speed" d="M2 3h14M5 8h9M2 13h8"/>
        <path d="M14 14.5C16 7 21.5 2.5 32 3.5"/>
      </svg>
      <span>Moto<b>Link</b></span>
    </a>
  </header>`)
