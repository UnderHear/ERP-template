export interface ApiResponse<T> {
  code: string
  message: string
  data: T
}

export interface RegisterPayload {
  nickName: string
  username: string
  password: string
}

export interface LoginPayload {
  username: string
  password: string
}

export interface UserInfo {
  uuid: string
  nickName: string
  username: string
  avatarUrl?: string | null
}

export interface UserLoginResponse {
  token: string
  userInfo: UserInfo
}

const API_BASE = `${import.meta.env.VITE_BASE_API}/api/user`

const parseJson = async <T>(response: Response): Promise<ApiResponse<T>> => {
  try {
    return (await response.json()) as ApiResponse<T>
  } catch (error) {
    throw new Error("Invalid server response")
  }
}

const ensureSuccess = <T>(payload: ApiResponse<T>): T => {
  if (payload.code !== "OK") {
    throw new Error(payload.message || "Request failed")
  }
  return payload.data
}

export const registerUser = async (
  payload: RegisterPayload,
): Promise<UserLoginResponse> => {
  const response = await fetch(`${API_BASE}/register`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(payload),
  })

  const data = await parseJson<UserLoginResponse>(response)

  if (!response.ok) {
    throw new Error(data?.message || `Request failed: ${response.status}`)
  }

  return ensureSuccess(data)
}

export const loginUser = async (
  payload: LoginPayload,
): Promise<UserLoginResponse> => {
  const response = await fetch(`${API_BASE}/login`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(payload),
  })

  const data = await parseJson<UserLoginResponse>(response)

  if (!response.ok) {
    throw new Error(data?.message || `Request failed: ${response.status}`)
  }

  return ensureSuccess(data)
}
