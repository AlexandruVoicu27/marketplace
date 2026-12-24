// The backend sends a new confirmation link only if the last one is over a minute old.
// We remember when we asked, so "Send again" can count down instead of doing nothing.
const WAIT_SECONDS = 60
const key = (email) => 'link-sent ' + email

export function rememberSent(email) {
  sessionStorage.setItem(key(email), Date.now())
}

export function secondsToWait(email) {
  const sentAt = Number(sessionStorage.getItem(key(email)))   // 0 if we never asked
  return Math.max(0, Math.ceil(WAIT_SECONDS - (Date.now() - sentAt) / 1000))
}
