// The letter on the email pages: addressed to you, and postmarked once your email is confirmed.
// Only a picture (aria-hidden): the page says the same thing in words.
export default function Letter({ to, confirmed }) {
  return (
    <div className="letter" aria-hidden="true">
      <span className="stamp"><img src="/favicon.svg" alt="" width="44" height="44" /></span>
      {confirmed && (
        <svg className="postmark" viewBox="0 0 150 80" width="150" height="80">
          <path d="M2 24q10-8 20 0t20 0 20 0M2 40q10-8 20 0t20 0 20 0M2 56q10-8 20 0t20 0 20 0" />
          <circle cx="108" cy="40" r="36" />
          <circle cx="108" cy="40" r="29" />
          <path className="postmark-check" d="m95 41 9 9 18-20" />
        </svg>
      )}
      <span className="letter-address">{to ?? <><i /><i /><i /></>}</span>
    </div>
  )
}
