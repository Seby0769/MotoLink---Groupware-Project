// Mesajele trimise de server fara sa le cerem (WebSocket + STOMP).
// Canalele sunt descrise in WebSocketConfig.java.
import { Client } from '@stomp/stompjs'

const subscriptions = []
const client = new Client({
  brokerURL: `${window.location.protocol === 'https:' ? 'wss' : 'ws'}://${window.location.host}/ws`,
  reconnectDelay: 5000,
  onConnect: () => subscriptions.forEach(subscribe),
})

function subscribe({ channel, onMessage, refresh }) {
  client.subscribe(`/user/queue/${channel}`, (message) => onMessage(JSON.parse(message.body)))
  refresh() // ce s-a intamplat cat timp nu eram conectati
}

// refresh citeste starea curenta prin REST: acum, si dupa fiecare (re)conectare
export function listen(channel, onMessage, refresh) {
  const subscription = { channel, onMessage, refresh }
  subscriptions.push(subscription)
  if (client.connected) subscribe(subscription)
  else refresh()
  client.activate()
}
