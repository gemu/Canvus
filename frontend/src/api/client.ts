import axios from 'axios'

const baseURL = (import.meta.env.VITE_API_BASE_URL as string | undefined) ?? 'http://localhost:8080/api'

export const apiClient = axios.create({ baseURL })

// Backend responses (e.g. ArtikelBild.url) return absolute paths like "/api/artikel/.../bilder/...".
// The backend and frontend run on different origins, so those paths must resolve against the
// backend's origin, not the page's own origin - never treat them as browser-relative.
const apiOrigin = baseURL.replace(/\/api\/?$/, '')

export function resolveBackendUrl(path: string): string {
	return `${apiOrigin}${path}`
}
