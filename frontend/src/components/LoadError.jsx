// 403 right after the admin approved a seller: the login still has the old role
export default function LoadError({ error }) {
  return (
    <p className="error" role="alert">
      {error.message}
      {error.status === 403 && '. If your account was just approved, log out and log in again.'}
    </p>
  )
}
