import '../shell.js'
import { api } from '../api.js'
import { avatar, nameOf } from '../people.js'
import { shrinkPhoto } from '../photo.js'
import { meReady } from '../session.js'
import { $, drawIcons, escapeHtml, icon, onSubmit, timeAgo, toast } from '../ui.js'

const PAGE_SIZE = 20 // la fel ca in PostService.java
const me = await meReady
let posts = []
let page = 0

const count = (number, one, many) => number === 1 ? `1 ${one}` : `${number} ${many}`

// post.comments exista doar dupa ce userul a deschis comentariile
function postHtml(post) {
  return `
    <article class="card post" data-id="${post.id}">
      <header>
        ${avatar(post.author)}
        <div class="grow"><strong>${escapeHtml(nameOf(post.author))}</strong><span class="meta">${timeAgo(post.createdAt)}</span></div>
        ${post.author.id === me.id
          ? `<button type="button" class="btn-ghost" data-action="delete" aria-label="Șterge postarea">${icon('trash-2')}</button>` : ''}
      </header>
      <p class="post-text">${escapeHtml(post.text)}</p>
      ${post.photo ? `<img src="/api/posts/${post.id}/photo" alt="Fotografie din postare" loading="lazy">` : ''}
      <footer>
        <button type="button" class="btn-ghost" data-action="like" aria-pressed="${post.likedByMe}">
          ${icon('heart')}${count(post.likeCount, 'apreciere', 'aprecieri')}</button>
        <button type="button" class="btn-ghost" data-action="comments" aria-expanded="${Boolean(post.comments)}">
          ${icon('message-circle')}${count(post.commentCount, 'comentariu', 'comentarii')}</button>
      </footer>
      ${post.comments ? `
        ${post.comments.map((comment) => `
          <div class="comment">
            <p><strong>${escapeHtml(nameOf(comment.author))}</strong> ${escapeHtml(comment.text)}</p>
            ${comment.author.id === me.id
              ? `<button type="button" data-action="delete-comment" data-comment="${comment.id}" aria-label="Șterge comentariul">${icon('x')}</button>` : ''}
          </div>`).join('')}
        <form class="comment-form">
          <input name="text" maxlength="500" required placeholder="Scrie un comentariu" aria-label="Comentariu" autocomplete="off">
          <button type="submit" class="btn-icon" aria-label="Trimite comentariul">${icon('send')}</button>
        </form>` : ''}
    </article>`
}

function show() {
  $('#feed').innerHTML = posts.map(postHtml).join('')
  $('#empty').hidden = posts.length > 0
  drawIcons()
}

async function loadPage() {
  const loaded = await api.get(`/posts?page=${page}`)
  page += 1
  // O postare noua muta restul cu un loc, deci pagina urmatoare poate repeta ce avem deja
  posts.push(...loaded.filter((post) => !posts.some(({ id }) => id === post.id)))
  $('#more').hidden = loaded.length < PAGE_SIZE
  show()
}
$('#more').addEventListener('click', loadPage)

// ---------- Postare noua ----------

let photo = null

function setPhoto(blob) {
  photo = blob
  $('#photo').value = ''
  $('#preview').hidden = !blob
  if (blob) $('#preview img').src = URL.createObjectURL(blob)
}
$('#photo').addEventListener('change', async ({ target }) => {
  const shrunk = await shrinkPhoto(target.files[0])
  if (!shrunk) toast('Fișierul ales nu este o imagine.')
  setPhoto(shrunk)
})
$('#remove-photo').addEventListener('click', () => setPhoto(null))

onSubmit($('#new-post'), async (data) => {
  if (photo) data.append('file', photo, 'postare.jpg')
  posts.unshift(await api.post('/posts', data))
  $('#new-post').reset()
  setPhoto(null)
  show()
})

// ---------- Aprecieri, comentarii, stergere ----------

const findPost = (element) => posts.find((post) => post.id === Number(element.closest('.post').dataset.id))
const focusIn = (post, selector) => $(`.post[data-id="${post.id}"] ${selector}`)?.focus()

const actions = {
  async like(post) {
    await api[post.likedByMe ? 'delete' : 'put'](`/posts/${post.id}/like`)
    post.likedByMe = !post.likedByMe
    post.likeCount += post.likedByMe ? 1 : -1
  },
  async comments(post) {
    post.comments = post.comments ? null : await api.get(`/posts/${post.id}/comments`)
    if (post.comments) post.commentCount = post.comments.length
  },
  async delete(post) {
    if (!window.confirm('Ștergi postarea?')) return
    await api.delete(`/posts/${post.id}`)
    posts = posts.filter((other) => other !== post)
  },
  async 'delete-comment'(post, button) {
    await api.delete(`/posts/${post.id}/comments/${button.dataset.comment}`)
    post.comments = post.comments.filter(({ id }) => id !== Number(button.dataset.comment))
    post.commentCount -= 1
  },
}

$('#feed').addEventListener('click', async ({ target }) => {
  const button = target.closest('[data-action]')
  if (!button) return
  const post = findPost(button)
  button.disabled = true // un dublu click nu trimite cererea de doua ori
  try {
    await actions[button.dataset.action](post, button)
  } finally {
    show()
    focusIn(post, button.dataset.action === 'comments' && post.comments ? 'input' : `[data-action=${button.dataset.action}]`)
  }
})

$('#feed').addEventListener('submit', async (event) => {
  event.preventDefault()
  const input = event.target.elements.text
  const text = input.value.trim()
  if (!text) return
  const post = findPost(event.target)
  input.disabled = true
  try {
    post.comments.push(await api.post(`/posts/${post.id}/comments`, { text }))
    post.commentCount += 1
    show()
    focusIn(post, 'input')
  } finally {
    input.disabled = false // la eroare, textul ramane in camp
  }
})

await loadPage()
