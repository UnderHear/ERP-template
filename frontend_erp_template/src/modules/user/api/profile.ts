export interface ApiResponse<T> {
  code: string
  message: string
  data: T
}

export interface UserProfile {
  uuid: string
  nickName: string
  username: string
  avatarUrl?: string | null
}

export interface UpdatePasswordPayload {
  oldPassword: string
  newPassword: string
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

export const fetchProfile = async (token: string): Promise<UserProfile> => {
  const response = await fetch(`${API_BASE}/profile`, {
    method: "GET",
    headers: {
      Authorization: token,
    },
  })

  const data = await parseJson<UserProfile>(response)

  if (!response.ok) {
    throw new Error(data?.message || `Request failed: ${response.status}`)
  }

  return ensureSuccess(data)
}

export const updatePassword = async (
  token: string,
  payload: UpdatePasswordPayload,
): Promise<void> => {
  const response = await fetch(`${API_BASE}/update-password`, {
    method: "POST",
    headers: {
      Authorization: token,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(payload),
  })

  const data = await parseJson<null>(response)

  if (!response.ok) {
    throw new Error(data?.message || `Request failed: ${response.status}`)
  }

  ensureSuccess(data)
}
