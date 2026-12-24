import { useEffect, useState } from 'react'
import { api } from './api.js'

// Loads something from the backend and loads it again when the path changes.
// While the new data is on its way, the old data stays on the screen (loading = true).
export function useApi(path) {
  const [state, setState] = useState({ path: null, data: null, error: null })

  useEffect(() => {
    let ignore = false   // true when the path changed again before this answer came
    api(path)
      .then((data) => !ignore && setState({ path, data, error: null }))
      .catch((error) => !ignore && setState({ path, data: null, error }))
    return () => { ignore = true }
  }, [path])

  // change the loaded data without asking the backend again
  function setData(change) {
    setState((old) => ({ ...old, data: change(old.data) }))
  }

  return { data: state.data, error: state.error, loading: state.path !== path, setData }
}
