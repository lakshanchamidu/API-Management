export type LoginResponse = {
  accessToken: string
  tokenType: string
  expiresIn: number
}

const TOKEN_KEY = 'nexusgate.access-token'

export async function login(email: string, password: string): Promise<LoginResponse> {
  const response = await fetch('/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password }),
  })

  if (!response.ok) {
    throw new Error(response.status === 401 ? 'Invalid email or password' : 'Unable to sign in')
  }

  const data = (await response.json()) as LoginResponse
  localStorage.setItem(TOKEN_KEY, data.accessToken)
  return data
}

export function getAccessToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function logout() {
  localStorage.removeItem(TOKEN_KEY)
}
