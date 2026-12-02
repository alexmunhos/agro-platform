export class ApiError extends Error {
  campos: Record<string, string>

  constructor(message: string, campos: Record<string, string> = {}) {
    super(message)
    this.campos = campos
  }
}

async function request<T>(method: string, url: string, body?: unknown): Promise<T> {
  const response = await fetch(url, {
    method,
    headers: body !== undefined ? { 'Content-Type': 'application/json' } : undefined,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  })

  if (!response.ok) {
    const erro = await response.json().catch(() => null)
    throw new ApiError(erro?.detail ?? `Erro ${response.status}`, erro?.campos ?? {})
  }

  if (response.status === 204) {
    return undefined as T
  }
  return response.json()
}

export const http = {
  get: <T>(url: string) => request<T>('GET', url),
  post: <T>(url: string, body?: unknown) => request<T>('POST', url, body),
  put: <T>(url: string, body: unknown) => request<T>('PUT', url, body),
  delete: (url: string) => request<void>('DELETE', url),
}
