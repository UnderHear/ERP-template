export interface ApiResponse<T> {
  code: string
  message: string
  data: T
}

export interface UserInfo {
  uuid: string
  nickName: string
  username: string
  avatarUrl?: string | null
}

export interface UserPage {
  page: number
  size: number
  total: number
  items: UserListItem[]
}

export interface UserListItem extends UserInfo {
  permission?: number | null
  createdAt?: string | null
  updatedAt?: string | null
  lastLoginAt?: string | null
  lastLoginSource?: string | null
}

export interface LoginLogItem {
  id: number
  uuid?: string | null
  loginAt?: string | null
  loginSource?: string | null
}

export interface LoginLogPage {
  page: number
  size: number
  total: number
  items: LoginLogItem[]
}

export interface ListUsersParams {
  page: number
  size: number
  keyword?: string
  permission?: number
  startAt?: string
  endAt?: string
  sortBy?: string
  order?: string
}

export interface ListLoginLogsParams {
  page: number
  size: number
  uuid?: string
  loginSource?: string
  startAt?: string
  endAt?: string
  sortBy?: string
  order?: string
}

export interface UserCreatePayload {
  nickName: string
  username: string
  password: string
  avatarUrl?: string | null
  permission?: number | null
}

export interface UserUpdatePayload {
  nickName?: string
  username?: string
  password?: string
  avatarUrl?: string | null
  permission?: number | null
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

const authHeaders = (): HeadersInit => {
  const token = localStorage.getItem("erp_token")
  return token ? { Authorization: token } : {}
}

const buildQuery = (params: Record<string, string | number | undefined>) => {
  const searchParams = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value === undefined || value === "") {
      return
    }
    searchParams.set(key, String(value))
  })
  return searchParams.toString()
}

export const listUsers = async (params: ListUsersParams): Promise<UserPage> => {
  const query = buildQuery({
    page: params.page,
    size: params.size,
    keyword: params.keyword,
    permission: params.permission,
    startAt: params.startAt,
    endAt: params.endAt,
    sortBy: params.sortBy,
    order: params.order,
  })

  const response = await fetch(`${API_BASE}/users${query ? `?${query}` : ""}`, {
    method: "GET",
    headers: {
      ...authHeaders(),
    },
  })

  const data = await parseJson<UserPage>(response)

  if (!response.ok) {
    throw new Error(data?.message || `Request failed: ${response.status}`)
  }

  return ensureSuccess(data)
}

export const listLoginLogs = async (
  params: ListLoginLogsParams,
): Promise<LoginLogPage> => {
  const query = buildQuery({
    page: params.page,
    size: params.size,
    uuid: params.uuid,
    loginSource: params.loginSource,
    startAt: params.startAt,
    endAt: params.endAt,
    sortBy: params.sortBy,
    order: params.order,
  })

  const response = await fetch(
    `${API_BASE}/login-logs${query ? `?${query}` : ""}`,
    {
      method: "GET",
      headers: {
        ...authHeaders(),
      },
    },
  )

  const data = await parseJson<LoginLogPage>(response)

  if (!response.ok) {
    throw new Error(data?.message || `Request failed: ${response.status}`)
  }

  return ensureSuccess(data)
}

export const getUser = async (uuid: string): Promise<UserInfo> => {
  const response = await fetch(`${API_BASE}/users/${uuid}`, {
    method: "GET",
    headers: {
      ...authHeaders(),
    },
  })

  const data = await parseJson<UserInfo>(response)

  if (!response.ok) {
    throw new Error(data?.message || `Request failed: ${response.status}`)
  }

  return ensureSuccess(data)
}

export const createUser = async (
  payload: UserCreatePayload,
): Promise<UserInfo> => {
  const response = await fetch(`${API_BASE}/users`, {
    method: "POST",
    headers: {
      ...authHeaders(),
      "Content-Type": "application/json",
    },
    body: JSON.stringify(payload),
  })

  const data = await parseJson<UserInfo>(response)

  if (!response.ok) {
    throw new Error(data?.message || `Request failed: ${response.status}`)
  }

  return ensureSuccess(data)
}

export const updateUser = async (
  uuid: string,
  payload: UserUpdatePayload,
): Promise<UserInfo> => {
  const response = await fetch(`${API_BASE}/users/${uuid}/update`, {
    method: "POST",
    headers: {
      ...authHeaders(),
      "Content-Type": "application/json",
    },
    body: JSON.stringify(payload),
  })

  const data = await parseJson<UserInfo>(response)

  if (!response.ok) {
    throw new Error(data?.message || `Request failed: ${response.status}`)
  }

  return ensureSuccess(data)
}

export const deleteUser = async (uuid: string): Promise<void> => {
  const response = await fetch(`${API_BASE}/users/${uuid}/delete`, {
    method: "POST",
    headers: {
      ...authHeaders(),
    },
  })

  const data = await parseJson<null>(response)

  if (!response.ok) {
    throw new Error(data?.message || `Request failed: ${response.status}`)
  }

  ensureSuccess(data)
}
