<script setup lang="ts">
import type { AcceptableValue } from "reka-ui"
import { computed, onMounted, reactive, ref, watch } from "vue"
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar"
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/components/ui/alert-dialog"
import { Button } from "@/components/ui/button"
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card"
import { Badge } from "@/components/ui/badge"
import { Checkbox } from "@/components/ui/checkbox"
import {
  DropdownMenu,
  DropdownMenuCheckboxItem,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuRadioGroup,
  DropdownMenuRadioItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog"
import { Skeleton } from "@/components/ui/skeleton"
import { Toaster } from "@/components/ui/sonner"
import {
  Table,
  TableBody,
  TableCell,
  TableEmpty,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table"
import {
  Tabs,
  TabsContent,
  TabsList,
  TabsTrigger,
} from "@/components/ui/tabs"
import {
  createUser,
  deleteUser,
  listLoginLogs,
  listUsers,
  updateUser,
  type LoginLogItem,
  type UserCreatePayload,
  type UserListItem,
  type UserUpdatePayload,
} from "@/modules/admin/api/users"
import {
  ArrowUpDown,
  ChevronLeft,
  ChevronRight,
  ChevronsLeft,
  ChevronsRight,
  Columns2,
  Filter,
  MoreVertical,
  Pencil,
  Plus,
  RefreshCcw,
  Search,
  Trash2,
} from "lucide-vue-next"
import { toast } from "vue-sonner"

const users = ref<UserListItem[]>([])
const isLoading = ref(false)
const isSaving = ref(false)
const deletingUuid = ref("")
const errorMessage = ref("")
const loginLogs = ref<LoginLogItem[]>([])
const isLogLoading = ref(false)
const logErrorMessage = ref("")

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0,
})

const logPagination = reactive({
  page: 1,
  size: 10,
  total: 0,
})

const filters = reactive({
  keyword: "",
  permission: "all",
  startAt: "",
  endAt: "",
  sortBy: "createdAt",
  order: "desc",
})

const logFilters = reactive({
  uuid: "",
  loginSource: "",
  startAt: "",
  endAt: "",
  sortBy: "loginAt",
  order: "desc",
})

const activeTab = ref("users")
const hasLoadedLoginLogs = ref(false)
const columnVisibility = reactive({
  username: true,
  uuid: true,
  permission: true,
  createdAt: true,
  updatedAt: true,
  lastLoginAt: true,
  lastLoginSource: true,
})
const logColumnVisibility = reactive({
  uuid: true,
  loginAt: true,
  loginSource: true,
})
const tableColspan = computed(() => {
  let count = 3
  if (columnVisibility.username) {
    count += 1
  }
  if (columnVisibility.uuid) {
    count += 1
  }
  if (columnVisibility.permission) {
    count += 1
  }
  if (columnVisibility.createdAt) {
    count += 1
  }
  if (columnVisibility.updatedAt) {
    count += 1
  }
  if (columnVisibility.lastLoginAt) {
    count += 1
  }
  if (columnVisibility.lastLoginSource) {
    count += 1
  }
  return count
})
const logTableColspan = computed(() => {
  let count = 2
  if (logColumnVisibility.uuid) {
    count += 1
  }
  if (logColumnVisibility.loginAt) {
    count += 1
  }
  if (logColumnVisibility.loginSource) {
    count += 1
  }
  return count
})
const pageSizeOptions = [10, 20, 30, 50]
const selectedUuids = ref<string[]>([])
const selectedLogIds = ref<number[]>([])

const sortOptions = [
  { label: "创建时间", value: "createdAt" },
  { label: "用户名", value: "username" },
  { label: "ID", value: "id" },
]

const logSortOptions = [
  { label: "登录时间", value: "loginAt" },
  { label: "登录来源", value: "loginSource" },
  { label: "UUID", value: "uuid" },
  { label: "ID", value: "id" },
]

const orderOptions = [
  { label: "最新优先", value: "desc" },
  { label: "最早优先", value: "asc" },
]

const permissionOptions = [
  { label: "权限 1", value: "1" },
  { label: "权限 2", value: "2" },
  { label: "权限 3", value: "3" },
  { label: "权限 4", value: "4" },
  { label: "权限 5", value: "5" },
  { label: "权限 6", value: "6" },
]

const permissionFilterOptions = [
  { label: "全部", value: "all" },
  ...permissionOptions,
]

const permissionFormOptions = [
  { label: "不设置", value: "unset" },
  ...permissionOptions,
]

const totalPages = computed(() => {
  return Math.max(1, Math.ceil(pagination.total / pagination.size))
})

const logTotalPages = computed(() => {
  return Math.max(1, Math.ceil(logPagination.total / logPagination.size))
})

const rangeStart = computed(() => {
  if (!pagination.total) {
    return 0
  }
  return (pagination.page - 1) * pagination.size + 1
})

const logRangeStart = computed(() => {
  if (!logPagination.total) {
    return 0
  }
  return (logPagination.page - 1) * logPagination.size + 1
})

const rangeEnd = computed(() => {
  return Math.min(pagination.page * pagination.size, pagination.total)
})

const logRangeEnd = computed(() => {
  return Math.min(logPagination.page * logPagination.size, logPagination.total)
})

const activeFiltersCount = computed(() => {
  const inputs = [
    filters.keyword.trim(),
    filters.permission === "all" ? "" : filters.permission.trim(),
    filters.startAt.trim(),
    filters.endAt.trim(),
  ]
  return inputs.filter(Boolean).length
})

const filtersSummary = computed(() => {
  if (!activeFiltersCount.value) {
    return "未应用筛选"
  }
  return `已应用 ${activeFiltersCount.value} 项筛选`
})

const logActiveFiltersCount = computed(() => {
  const inputs = [
    logFilters.uuid.trim(),
    logFilters.loginSource.trim(),
    logFilters.startAt.trim(),
    logFilters.endAt.trim(),
  ]
  return inputs.filter(Boolean).length
})

const logFiltersSummary = computed(() => {
  if (!logActiveFiltersCount.value) {
    return "未应用筛选"
  }
  return `已应用 ${logActiveFiltersCount.value} 项筛选`
})

const selectAllState = computed(() => {
  if (!users.value.length) {
    return false
  }
  if (selectedUuids.value.length === users.value.length) {
    return true
  }
  if (selectedUuids.value.length > 0) {
    return "indeterminate"
  }
  return false
})

const selectionSummary = computed(() => {
  return `已选 ${selectedUuids.value.length} / ${pagination.total} 条`
})

const logSelectAllState = computed(() => {
  if (!loginLogs.value.length) {
    return false
  }
  if (selectedLogIds.value.length === loginLogs.value.length) {
    return true
  }
  if (selectedLogIds.value.length > 0) {
    return "indeterminate"
  }
  return false
})

const logSelectionSummary = computed(() => {
  return `?? ${selectedLogIds.value.length} / ${logPagination.total} ?`
})

const isRowSelected = (uuid: string) => {
  return selectedUuids.value.includes(uuid)
}

const toggleSelectAll = (value: boolean | "indeterminate") => {
  if (value === true) {
    selectedUuids.value = users.value.map((user) => user.uuid)
    return
  }
  selectedUuids.value = []
}

const toggleSelect = (uuid: string, value: boolean | "indeterminate") => {
  if (value === true) {
    if (!selectedUuids.value.includes(uuid)) {
      selectedUuids.value = [...selectedUuids.value, uuid]
    }
    return
  }
  selectedUuids.value = selectedUuids.value.filter((item) => item !== uuid)
}

const isLogRowSelected = (id: number) => {
  return selectedLogIds.value.includes(id)
}

const toggleLogSelectAll = (value: boolean | "indeterminate") => {
  if (value === true) {
    selectedLogIds.value = loginLogs.value.map((log) => log.id)
    return
  }
  selectedLogIds.value = []
}

const toggleLogSelect = (id: number, value: boolean | "indeterminate") => {
  if (value === true) {
    if (!selectedLogIds.value.includes(id)) {
      selectedLogIds.value = [...selectedLogIds.value, id]
    }
    return
  }
  selectedLogIds.value = selectedLogIds.value.filter((item) => item !== id)
}

const flashSuccess = (message: string) => {
  toast.success(message)
}

const normalizeDateTime = (value: string) => {
  const trimmed = value.trim()
  if (!trimmed) {
    return undefined
  }
  if (trimmed.length === 16) {
    return `${trimmed}:00`
  }
  return trimmed
}

const buildListParams = () => {
  const keyword = filters.keyword.trim()
  const permissionInput = filters.permission === "all" ? "" : filters.permission
  const permissionValue = Number.parseInt(permissionInput, 10)
  return {
    page: pagination.page,
    size: pagination.size,
    keyword: keyword ? keyword : undefined,
    permission: Number.isNaN(permissionValue) ? undefined : permissionValue,
    startAt: normalizeDateTime(filters.startAt),
    endAt: normalizeDateTime(filters.endAt),
    sortBy: filters.sortBy,
    order: filters.order,
  }
}

const buildLoginLogParams = () => {
  const uuid = logFilters.uuid.trim()
  const loginSource = logFilters.loginSource.trim()
  return {
    page: logPagination.page,
    size: logPagination.size,
    uuid: uuid ? uuid : undefined,
    loginSource: loginSource ? loginSource : undefined,
    startAt: normalizeDateTime(logFilters.startAt),
    endAt: normalizeDateTime(logFilters.endAt),
    sortBy: logFilters.sortBy,
    order: logFilters.order,
  }
}

const loadUsers = async () => {
  if (isLoading.value) {
    return
  }
  isLoading.value = true
  errorMessage.value = ""
  try {
    const data = await listUsers(buildListParams())
    users.value = data.items || []
    pagination.page = data.page || pagination.page
    pagination.size = data.size || pagination.size
    pagination.total = data.total || 0
    selectedUuids.value = []
  } catch (error) {
    errorMessage.value =
      error instanceof Error ? error.message : "加载用户失败"
  } finally {
    isLoading.value = false
  }
}

const loadLoginLogs = async () => {
  if (isLogLoading.value) {
    return
  }
  isLogLoading.value = true
  logErrorMessage.value = ""
  try {
    const data = await listLoginLogs(buildLoginLogParams())
    loginLogs.value = data.items || []
    logPagination.page = data.page || logPagination.page
    logPagination.size = data.size || logPagination.size
    logPagination.total = data.total || 0
    selectedLogIds.value = []
  } catch (error) {
    logErrorMessage.value =
      error instanceof Error ? error.message : "加载登录日志失败"
  } finally {
    isLogLoading.value = false
  }
}

const applyFilters = () => {
  pagination.page = 1
  loadUsers()
}

const applyLogFilters = () => {
  logPagination.page = 1
  loadLoginLogs()
}

const resetFilters = () => {
  filters.keyword = ""
  filters.permission = "all"
  filters.startAt = ""
  filters.endAt = ""
  filters.sortBy = "createdAt"
  filters.order = "desc"
  pagination.page = 1
  loadUsers()
}

const resetLogFilters = () => {
  logFilters.uuid = ""
  logFilters.loginSource = ""
  logFilters.startAt = ""
  logFilters.endAt = ""
  logFilters.sortBy = "loginAt"
  logFilters.order = "desc"
  logPagination.page = 1
  loadLoginLogs()
}

const handlePageSizeChange = (value: AcceptableValue) => {
  if (value === null || typeof value === "object") {
    return
  }
  const nextSize = Number.parseInt(String(value), 10)
  if (Number.isNaN(nextSize) || nextSize < 1) {
    return
  }
  pagination.size = Math.min(nextSize, 100)
  pagination.page = 1
  loadUsers()
}

const handleLogPageSizeChange = (value: AcceptableValue) => {
  if (value === null || typeof value === "object") {
    return
  }
  const nextSize = Number.parseInt(String(value), 10)
  if (Number.isNaN(nextSize) || nextSize < 1) {
    return
  }
  logPagination.size = Math.min(nextSize, 100)
  logPagination.page = 1
  loadLoginLogs()
}

const setPermissionFilter = (value: AcceptableValue) => {
  if (value === null || typeof value === "object") {
    return
  }
  filters.permission = String(value)
}

const setFormPermission = (value: AcceptableValue) => {
  if (value === null || typeof value === "object") {
    return
  }
  formState.permission = String(value)
}

const goPrev = () => {
  if (pagination.page <= 1) {
    return
  }
  pagination.page -= 1
  loadUsers()
}

const goLogPrev = () => {
  if (logPagination.page <= 1) {
    return
  }
  logPagination.page -= 1
  loadLoginLogs()
}

const goNext = () => {
  if (pagination.page >= totalPages.value) {
    return
  }
  pagination.page += 1
  loadUsers()
}

const goLogNext = () => {
  if (logPagination.page >= logTotalPages.value) {
    return
  }
  logPagination.page += 1
  loadLoginLogs()
}

const goFirst = () => {
  if (pagination.page <= 1) {
    return
  }
  pagination.page = 1
  loadUsers()
}

const goLogFirst = () => {
  if (logPagination.page <= 1) {
    return
  }
  logPagination.page = 1
  loadLoginLogs()
}

const goLast = () => {
  if (pagination.page >= totalPages.value) {
    return
  }
  pagination.page = totalPages.value
  loadUsers()
}

const goLogLast = () => {
  if (logPagination.page >= logTotalPages.value) {
    return
  }
  logPagination.page = logTotalPages.value
  loadLoginLogs()
}

const setSortBy = (value: string) => {
  filters.sortBy = value
  pagination.page = 1
  loadUsers()
}

const setOrder = (value: string) => {
  filters.order = value
  pagination.page = 1
  loadUsers()
}

const setLogSortBy = (value: string) => {
  logFilters.sortBy = value
  logPagination.page = 1
  loadLoginLogs()
}

const setLogOrder = (value: string) => {
  logFilters.order = value
  logPagination.page = 1
  loadLoginLogs()
}

const getInitial = (user: UserListItem) => {
  const base = user.nickName || user.username || "用户"
  return base.slice(0, 1).toUpperCase()
}

const shortUuid = (uuid: string) => {
  if (!uuid) {
    return "-"
  }
  if (uuid.length <= 12) {
    return uuid
  }
  return `${uuid.slice(0, 6)}...${uuid.slice(-4)}`
}

const formatDateTime = (value?: string | null) => {
  if (!value) {
    return "-"
  }
  return value.replace("T", " ")
}

const formMode = ref<"create" | "edit">("create")
const isDialogOpen = ref(false)
const formError = ref("")
const isEditMode = computed(() => formMode.value === "edit")
const deleteTarget = ref<UserListItem | null>(null)
const isDeleteOpen = ref(false)

const formState = reactive({
  uuid: "",
  nickName: "",
  username: "",
  password: "",
  avatarUrl: "",
  permission: "unset",
})

const resetForm = () => {
  formState.uuid = ""
  formState.nickName = ""
  formState.username = ""
  formState.password = ""
  formState.avatarUrl = ""
  formState.permission = "unset"
  formError.value = ""
}

const openCreate = () => {
  formMode.value = "create"
  resetForm()
  isDialogOpen.value = true
}

const openEdit = (user: UserListItem) => {
  formMode.value = "edit"
  resetForm()
  formState.uuid = user.uuid
  formState.nickName = user.nickName || ""
  formState.username = user.username || ""
  formState.avatarUrl = user.avatarUrl || ""
  isDialogOpen.value = true
}

const buildPermissionValue = (value: string) => {
  if (!value.trim() || value === "unset") {
    return undefined
  }
  const parsed = Number.parseInt(value, 10)
  return Number.isNaN(parsed) ? undefined : parsed
}

const submitForm = async () => {
  if (isSaving.value) {
    return
  }
  formError.value = ""
  errorMessage.value = ""
  isSaving.value = true

  try {
    if (formMode.value === "create") {
      if (!formState.nickName.trim()) {
        formError.value = "请输入昵称"
        return
      }
      if (!formState.username.trim()) {
        formError.value = "请输入用户名"
        return
      }
      if (!formState.password.trim()) {
        formError.value = "请输入密码"
        return
      }
      const payload: UserCreatePayload = {
        nickName: formState.nickName.trim(),
        username: formState.username.trim(),
        password: formState.password.trim(),
        avatarUrl: formState.avatarUrl.trim() || undefined,
        permission: buildPermissionValue(formState.permission),
      }
      await createUser(payload)
      flashSuccess("用户已创建")
    } else {
      const payload: UserUpdatePayload = {}
      const nickName = formState.nickName.trim()
      const username = formState.username.trim()
      const password = formState.password.trim()
      const avatarUrl = formState.avatarUrl.trim()
      const permission = buildPermissionValue(formState.permission)

      if (nickName) {
        payload.nickName = nickName
      }
      if (username) {
        payload.username = username
      }
      if (password) {
        payload.password = password
      }
      if (avatarUrl) {
        payload.avatarUrl = avatarUrl
      }
      if (permission !== undefined) {
        payload.permission = permission
      }

      if (Object.keys(payload).length === 0) {
        formError.value = "请至少填写一个需要更新的字段"
        return
      }
      await updateUser(formState.uuid, payload)
      flashSuccess("用户已更新")
    }
    isDialogOpen.value = false
    await loadUsers()
  } catch (error) {
    formError.value =
      error instanceof Error ? error.message : "请求失败"
  } finally {
    isSaving.value = false
  }
}

const handleDelete = (user: UserListItem) => {
  deleteTarget.value = user
  isDeleteOpen.value = true
}

const confirmDelete = async () => {
  if (!deleteTarget.value || deletingUuid.value) {
    return
  }

  deletingUuid.value = deleteTarget.value.uuid
  errorMessage.value = ""
  try {
    await deleteUser(deleteTarget.value.uuid)
    flashSuccess("用户已删除")
    if (users.value.length <= 1 && pagination.page > 1) {
      pagination.page -= 1
    }
    await loadUsers()
  } catch (error) {
    errorMessage.value =
      error instanceof Error ? error.message : "删除用户失败"
  } finally {
    deletingUuid.value = ""
    isDeleteOpen.value = false
    deleteTarget.value = null
  }
}

onMounted(() => {
  loadUsers()
})

watch(activeTab, (value) => {
  if (value !== "login-logs" || hasLoadedLoginLogs.value) {
    return
  }
  hasLoadedLoginLogs.value = true
  loadLoginLogs()
})
</script>

<template>
  <div class="dashboard-surface relative flex min-h-full flex-col overflow-hidden">
    <div class="dashboard-bg absolute inset-0"></div>
    <div class="dashboard-grid absolute inset-0"></div>
    <div class="dashboard-orb dashboard-orb--one"></div>
    <div class="dashboard-orb dashboard-orb--two"></div>
    <Toaster position="top-center" />
    <div class="relative flex flex-1 flex-col gap-6 px-4 py-6 lg:px-6">
      <div class="space-y-1">
        <h2 class="text-2xl font-semibold tracking-tight">用户中心</h2>
        <p class="text-sm text-muted-foreground">
          用于创建账号、分配权限并维护用户目录。
        </p>
      </div>

      <Tabs v-model="activeTab" class="space-y-4">
        <div class="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
          <TabsList class="w-full justify-start lg:w-auto">
            <TabsTrigger value="users" class="flex-none px-3">
              用户管理
            </TabsTrigger>
            <TabsTrigger value="login-logs" class="flex-none gap-2 px-3">
              登录日志
            </TabsTrigger>
          </TabsList>
        </div>

        <TabsContent value="users" class="space-y-4">
          <Card>
            <CardHeader class="space-y-3">
              <div class="flex flex-col gap-1 sm:flex-row sm:items-center sm:justify-between">
                <div class="space-y-1">
                  <CardTitle>用户列表</CardTitle>
                  <CardDescription>
                    显示 {{ rangeStart }}-{{ rangeEnd }} / 共 {{ pagination.total }} 个用户
                  </CardDescription>
                </div>
                <div class="flex flex-1 justify-end">
                  <div class="flex flex-wrap items-center gap-2">
                  <DropdownMenu>
                    <DropdownMenuTrigger as-child>
                      <Button variant="outline" size="sm" class="gap-2">
                        <Columns2 class="h-4 w-4" />
                        自定义列
                      </Button>
                    </DropdownMenuTrigger>
                    <DropdownMenuContent align="end" class="w-44">
                      <DropdownMenuLabel>显示列</DropdownMenuLabel>
                      <DropdownMenuSeparator />
                      <DropdownMenuCheckboxItem
                        :model-value="columnVisibility.username"
                        @update:model-value="(value) => columnVisibility.username = value"
                      >
                        用户名
                      </DropdownMenuCheckboxItem>
                      <DropdownMenuCheckboxItem
                        :model-value="columnVisibility.uuid"
                        @update:model-value="(value) => columnVisibility.uuid = value"
                      >
                        UUID
                      </DropdownMenuCheckboxItem>
                      <DropdownMenuCheckboxItem
                        :model-value="columnVisibility.permission"
                        @update:model-value="(value) => columnVisibility.permission = value"
                      >
                        权限
                      </DropdownMenuCheckboxItem>
                      <DropdownMenuCheckboxItem
                        :model-value="columnVisibility.createdAt"
                        @update:model-value="(value) => columnVisibility.createdAt = value"
                      >
                        创建时间
                      </DropdownMenuCheckboxItem>
                      <DropdownMenuCheckboxItem
                        :model-value="columnVisibility.updatedAt"
                        @update:model-value="(value) => columnVisibility.updatedAt = value"
                      >
                        更新时间
                      </DropdownMenuCheckboxItem>
                      <DropdownMenuCheckboxItem
                        :model-value="columnVisibility.lastLoginAt"
                        @update:model-value="(value) => columnVisibility.lastLoginAt = value"
                      >
                        最近登录
                      </DropdownMenuCheckboxItem>
                      <DropdownMenuCheckboxItem
                        :model-value="columnVisibility.lastLoginSource"
                        @update:model-value="(value) => columnVisibility.lastLoginSource = value"
                      >
                        登录来源
                      </DropdownMenuCheckboxItem>
                    </DropdownMenuContent>
                  </DropdownMenu>
                  <DropdownMenu>
                    <DropdownMenuTrigger as-child>
                      <Button variant="outline" size="sm" class="gap-2">
                        <ArrowUpDown class="h-4 w-4" />
                        排序
                      </Button>
                    </DropdownMenuTrigger>
                    <DropdownMenuContent align="end" class="w-48">
                      <DropdownMenuLabel>排序字段</DropdownMenuLabel>
                      <DropdownMenuRadioGroup
                        :model-value="filters.sortBy"
                        @update:model-value="setSortBy"
                      >
                        <DropdownMenuRadioItem
                          v-for="option in sortOptions"
                          :key="option.value"
                          :value="option.value"
                        >
                          {{ option.label }}
                        </DropdownMenuRadioItem>
                      </DropdownMenuRadioGroup>
                      <DropdownMenuSeparator />
                      <DropdownMenuLabel>顺序</DropdownMenuLabel>
                      <DropdownMenuRadioGroup
                        :model-value="filters.order"
                        @update:model-value="setOrder"
                      >
                        <DropdownMenuRadioItem
                          v-for="option in orderOptions"
                          :key="option.value"
                          :value="option.value"
                        >
                          {{ option.label }}
                        </DropdownMenuRadioItem>
                      </DropdownMenuRadioGroup>
                    </DropdownMenuContent>
                  </DropdownMenu>
                  <Button size="sm" class="gap-2" @click="openCreate">
                    <Plus class="h-4 w-4" />
                    新建用户
                  </Button>
                  </div>
                </div>
              </div>
              <div class="flex flex-col gap-3 lg:flex-row lg:items-end lg:justify-between">
                <div class="flex gap-2">
                  <div class="relative max-w-sm">
                    <Label for="keyword" class="sr-only">关键字</Label>
                    <Search
                      class="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground"
                    />
                    <Input
                      id="keyword"
                      v-model="filters.keyword"
                      class="pl-9"
                      placeholder="搜索用户名或昵称"
                      @keydown.enter="applyFilters"
                    />
                  </div>
                  <div class="max-w-sm">
                    <Label for="permission" class="sr-only">权限</Label>
                    <Select
                      :model-value="filters.permission"
                      @update:model-value="setPermissionFilter"
                    >
                      <SelectTrigger id="permission" class="w-full">
                        <SelectValue placeholder="权限" />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem
                          v-for="option in permissionFilterOptions"
                          :key="option.value"
                          :value="option.value"
                        >
                          {{ option.label }}
                        </SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>
                <div class="flex items-center gap-2">
                  <span class="text-sm text-muted-foreground">
                    {{ filtersSummary }}
                  </span>
                  <Button size="sm" class="gap-2" @click="applyFilters">
                    <Filter class="h-4 w-4" />
                    应用筛选
                  </Button>
                  <Button variant="ghost" size="sm" @click="resetFilters">
                    重置
                  </Button>
                  <Button
                    variant="outline"
                    size="sm"
                    class="gap-2"
                    :disabled="isLoading"
                    @click="loadUsers"
                  >
                    <RefreshCcw class="h-4 w-4" />
                    刷新
                  </Button>
                </div>
              </div>
            </CardHeader>
            <CardContent class="space-y-4">
              <div class="max-h-[60vh] overflow-auto rounded-lg border">
                <Table class="min-w-max">
                  <TableHeader class="bg-muted/50">
                    <TableRow>
                      <TableHead class="w-10">
                        <div class="flex items-center justify-center">
                          <Checkbox
                            :model-value="selectAllState"
                            aria-label="Select all"
                            @update:model-value="toggleSelectAll"
                          />
                        </div>
                      </TableHead>
                      <TableHead class="text-xs uppercase tracking-wider text-muted-foreground">
                        用户
                      </TableHead>
                      <TableHead
                        v-if="columnVisibility.username"
                        class="text-xs uppercase tracking-wider text-muted-foreground"
                      >
                        用户名
                      </TableHead>
                      <TableHead
                        v-if="columnVisibility.uuid"
                        class="text-xs uppercase tracking-wider text-muted-foreground"
                      >
                        UUID
                      </TableHead>
                      <TableHead
                        v-if="columnVisibility.permission"
                        class="text-xs uppercase tracking-wider text-muted-foreground"
                      >
                        权限
                      </TableHead>
                      <TableHead
                        v-if="columnVisibility.createdAt"
                        class="text-xs uppercase tracking-wider text-muted-foreground"
                      >
                        创建时间
                      </TableHead>
                      <TableHead
                        v-if="columnVisibility.updatedAt"
                        class="text-xs uppercase tracking-wider text-muted-foreground"
                      >
                        更新时间
                      </TableHead>
                      <TableHead
                        v-if="columnVisibility.lastLoginAt"
                        class="text-xs uppercase tracking-wider text-muted-foreground"
                      >
                        最近登录
                      </TableHead>
                      <TableHead
                        v-if="columnVisibility.lastLoginSource"
                        class="text-xs uppercase tracking-wider text-muted-foreground"
                      >
                        登录来源
                      </TableHead>
                      <TableHead class="text-right text-xs uppercase tracking-wider text-muted-foreground">
                        操作
                      </TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody v-if="isLoading">
                    <TableRow v-for="index in 5" :key="index">
                      <TableCell class="py-3">
                        <div class="flex items-center justify-center">
                          <Skeleton class="h-4 w-4 rounded-sm" />
                        </div>
                      </TableCell>
                      <TableCell class="py-3">
                        <div class="flex items-center gap-3">
                          <Skeleton class="h-9 w-9 rounded-full" />
                          <div class="space-y-2">
                            <Skeleton class="h-3 w-24" />
                            <Skeleton class="h-3 w-16" />
                          </div>
                        </div>
                      </TableCell>
                      <TableCell v-if="columnVisibility.username" class="py-3">
                        <Skeleton class="h-3 w-20" />
                      </TableCell>
                      <TableCell v-if="columnVisibility.uuid" class="py-3">
                        <Skeleton class="h-3 w-28" />
                      </TableCell>
                      <TableCell v-if="columnVisibility.permission" class="py-3">
                        <Skeleton class="h-3 w-12" />
                      </TableCell>
                      <TableCell v-if="columnVisibility.createdAt" class="py-3">
                        <Skeleton class="h-3 w-28" />
                      </TableCell>
                      <TableCell v-if="columnVisibility.updatedAt" class="py-3">
                        <Skeleton class="h-3 w-28" />
                      </TableCell>
                      <TableCell v-if="columnVisibility.lastLoginAt" class="py-3">
                        <Skeleton class="h-3 w-28" />
                      </TableCell>
                      <TableCell v-if="columnVisibility.lastLoginSource" class="py-3">
                        <Skeleton class="h-3 w-20" />
                      </TableCell>
                      <TableCell class="py-3 text-right">
                        <Skeleton class="ml-auto h-8 w-8" />
                      </TableCell>
                    </TableRow>
                  </TableBody>
                  <TableBody v-else>
                    <TableEmpty
                      v-if="users.length === 0"
                      :colspan="tableColspan"
                      class="text-muted-foreground"
                    >
                      未找到用户，请调整筛选或新建用户。
                    </TableEmpty>
                    <template v-else>
                      <TableRow v-for="user in users" :key="user.uuid">
                        <TableCell class="py-3">
                          <div class="flex items-center justify-center">
                            <Checkbox
                              :model-value="isRowSelected(user.uuid)"
                              aria-label="Select row"
                              @update:model-value="(value) => toggleSelect(user.uuid, value)"
                            />
                          </div>
                        </TableCell>
                        <TableCell class="py-3">
                          <div class="flex items-center gap-3">
                            <Avatar class="h-9 w-9">
                              <AvatarImage
                                v-if="user.avatarUrl"
                                :src="user.avatarUrl"
                                :alt="user.nickName || user.username"
                              />
                              <AvatarFallback class="bg-muted text-xs font-semibold text-muted-foreground">
                                {{ getInitial(user) }}
                              </AvatarFallback>
                            </Avatar>
                            <div>
                              <p class="font-medium leading-none">
                                {{ user.nickName || "未知用户" }}
                              </p>
                              <p class="text-xs text-muted-foreground">
                                @{{ user.username }}
                              </p>
                            </div>
                          </div>
                        </TableCell>
                        <TableCell
                          v-if="columnVisibility.username"
                          class="py-3 text-muted-foreground"
                        >
                          @{{ user.username }}
                        </TableCell>
                        <TableCell
                          v-if="columnVisibility.uuid"
                          class="py-3 text-muted-foreground"
                          :title="user.uuid"
                        >
                          {{ shortUuid(user.uuid) }}
                        </TableCell>
                        <TableCell
                          v-if="columnVisibility.permission"
                          class="py-3 text-muted-foreground"
                        >
                          {{ user.permission ?? "-" }}
                        </TableCell>
                        <TableCell
                          v-if="columnVisibility.createdAt"
                          class="py-3 text-muted-foreground"
                        >
                          {{ formatDateTime(user.createdAt) }}
                        </TableCell>
                        <TableCell
                          v-if="columnVisibility.updatedAt"
                          class="py-3 text-muted-foreground"
                        >
                          {{ formatDateTime(user.updatedAt) }}
                        </TableCell>
                        <TableCell
                          v-if="columnVisibility.lastLoginAt"
                          class="py-3 text-muted-foreground"
                        >
                          {{ formatDateTime(user.lastLoginAt) }}
                        </TableCell>
                        <TableCell
                          v-if="columnVisibility.lastLoginSource"
                          class="py-3 text-muted-foreground"
                        >
                          {{ user.lastLoginSource ?? "-" }}
                        </TableCell>
                        <TableCell class="py-3 text-right">
                          <DropdownMenu>
                            <DropdownMenuTrigger as-child>
                              <Button variant="ghost" size="icon" class="h-8 w-8">
                                <MoreVertical class="h-4 w-4" />
                              </Button>
                            </DropdownMenuTrigger>
                            <DropdownMenuContent align="end">
                              <DropdownMenuItem
                                class="flex items-center gap-2"
                                :disabled="deletingUuid === user.uuid"
                                @click="openEdit(user)"
                              >
                                <Pencil class="h-4 w-4" />
                                编辑
                              </DropdownMenuItem>
                              <DropdownMenuItem
                                class="flex items-center gap-2"
                                variant="destructive"
                                :disabled="deletingUuid === user.uuid"
                                @click="handleDelete(user)"
                              >
                                <Trash2 class="h-4 w-4" />
                                删除
                              </DropdownMenuItem>
                            </DropdownMenuContent>
                          </DropdownMenu>
                        </TableCell>
                      </TableRow>
                    </template>
                  </TableBody>
                </Table>
              </div>

              <div class="flex flex-col gap-3 text-sm text-muted-foreground lg:flex-row lg:items-center lg:justify-between">
                <span>{{ selectionSummary }}</span>
                <div class="flex flex-wrap items-center gap-4">
                  <div class="flex items-center gap-2">
                    <span>每页条数</span>
                    <Select
                      :model-value="String(pagination.size)"
                      @update:model-value="handlePageSizeChange"
                    >
                      <SelectTrigger size="sm" class="w-20">
                        <SelectValue :placeholder="String(pagination.size)" />
                      </SelectTrigger>
                      <SelectContent align="end">
                        <SelectItem
                          v-for="size in pageSizeOptions"
                          :key="size"
                          :value="String(size)"
                        >
                          {{ size }}
                        </SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div class="flex items-center gap-2">
                    <span>第 {{ pagination.page }} / {{ totalPages }} 页</span>
                    <div class="flex items-center gap-1">
                      <Button
                        variant="outline"
                        size="icon"
                        class="h-8 w-8"
                        :disabled="pagination.page <= 1 || isLoading"
                        @click="goFirst"
                      >
                        <ChevronsLeft class="h-4 w-4" />
                        <span class="sr-only">Go to first page</span>
                      </Button>
                      <Button
                        variant="outline"
                        size="icon"
                        class="h-8 w-8"
                        :disabled="pagination.page <= 1 || isLoading"
                        @click="goPrev"
                      >
                        <ChevronLeft class="h-4 w-4" />
                        <span class="sr-only">Go to previous page</span>
                      </Button>
                      <Button
                        variant="outline"
                        size="icon"
                        class="h-8 w-8"
                        :disabled="pagination.page >= totalPages || isLoading"
                        @click="goNext"
                      >
                        <ChevronRight class="h-4 w-4" />
                        <span class="sr-only">Go to next page</span>
                      </Button>
                      <Button
                        variant="outline"
                        size="icon"
                        class="h-8 w-8"
                        :disabled="pagination.page >= totalPages || isLoading"
                        @click="goLast"
                      >
                        <ChevronsRight class="h-4 w-4" />
                        <span class="sr-only">Go to last page</span>
                      </Button>
                    </div>
                  </div>
                </div>
              </div>

              <p v-if="errorMessage" class="text-sm text-destructive">
                {{ errorMessage }}
              </p>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="login-logs" class="space-y-4">
          <Card>
            <CardHeader class="space-y-3">
              <div class="flex flex-col gap-1 sm:flex-row sm:items-center sm:justify-between">
                <div class="space-y-1">
                  <CardTitle>登录日志</CardTitle>
                  <CardDescription>
                    显示 {{ logRangeStart }}-{{ logRangeEnd }} / 共 {{ logPagination.total }} 条
                  </CardDescription>
                </div>
                <div class="flex flex-1 justify-end">
                  <div class="flex flex-wrap items-center gap-2">
                    <DropdownMenu>
                      <DropdownMenuTrigger as-child>
                        <Button variant="outline" size="sm" class="gap-2">
                          <Columns2 class="h-4 w-4" />
                          自定义列
                        </Button>
                      </DropdownMenuTrigger>
                      <DropdownMenuContent align="end" class="w-44">
                        <DropdownMenuLabel>显示列</DropdownMenuLabel>
                        <DropdownMenuSeparator />
                        <DropdownMenuCheckboxItem
                          :model-value="logColumnVisibility.uuid"
                          @update:model-value="(value) => logColumnVisibility.uuid = value"
                        >
                          UUID
                        </DropdownMenuCheckboxItem>
                        <DropdownMenuCheckboxItem
                          :model-value="logColumnVisibility.loginAt"
                          @update:model-value="(value) => logColumnVisibility.loginAt = value"
                        >
                          登录时间
                        </DropdownMenuCheckboxItem>
                        <DropdownMenuCheckboxItem
                          :model-value="logColumnVisibility.loginSource"
                          @update:model-value="(value) => logColumnVisibility.loginSource = value"
                        >
                          登录来源
                        </DropdownMenuCheckboxItem>
                      </DropdownMenuContent>
                    </DropdownMenu>
                    <DropdownMenu>
                      <DropdownMenuTrigger as-child>
                        <Button variant="outline" size="sm" class="gap-2">
                          <ArrowUpDown class="h-4 w-4" />
                          排序
                        </Button>
                      </DropdownMenuTrigger>
                      <DropdownMenuContent align="end" class="w-48">
                        <DropdownMenuLabel>排序字段</DropdownMenuLabel>
                        <DropdownMenuRadioGroup
                          :model-value="logFilters.sortBy"
                          @update:model-value="setLogSortBy"
                        >
                          <DropdownMenuRadioItem
                            v-for="option in logSortOptions"
                            :key="option.value"
                            :value="option.value"
                          >
                            {{ option.label }}
                          </DropdownMenuRadioItem>
                        </DropdownMenuRadioGroup>
                        <DropdownMenuSeparator />
                        <DropdownMenuLabel>顺序</DropdownMenuLabel>
                        <DropdownMenuRadioGroup
                          :model-value="logFilters.order"
                          @update:model-value="setLogOrder"
                        >
                          <DropdownMenuRadioItem
                            v-for="option in orderOptions"
                            :key="option.value"
                            :value="option.value"
                          >
                            {{ option.label }}
                          </DropdownMenuRadioItem>
                        </DropdownMenuRadioGroup>
                      </DropdownMenuContent>
                    </DropdownMenu>
                  </div>
                </div>
              </div>
              <div class="flex flex-col gap-3 lg:flex-row lg:items-end lg:justify-between">
                <div class="flex gap-2">
                  <div class="relative max-w-sm">
                    <Label for="log-uuid" class="sr-only">UUID</Label>
                    <Search
                      class="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground"
                    />
                    <Input
                      id="log-uuid"
                      v-model="logFilters.uuid"
                      class="pl-9"
                      placeholder="搜索 UUID"
                      @keydown.enter="applyLogFilters"
                    />
                  </div>
                  <div class="max-w-sm">
                    <Label for="log-source" class="sr-only">登录来源</Label>
                    <Input
                      id="log-source"
                      v-model="logFilters.loginSource"
                      placeholder="登录来源"
                      @keydown.enter="applyLogFilters"
                    />
                  </div>
                  <div class="max-w-sm">
                    <Label for="log-start" class="sr-only">开始时间</Label>
                    <Input id="log-start" v-model="logFilters.startAt" type="datetime-local" />
                  </div>
                  <div class="max-w-sm">
                    <Label for="log-end" class="sr-only">结束时间</Label>
                    <Input id="log-end" v-model="logFilters.endAt" type="datetime-local" />
                  </div>
                </div>
                <div class="flex items-center gap-2">
                  <span class="text-sm text-muted-foreground">
                    {{ logFiltersSummary }}
                  </span>
                  <Button size="sm" class="gap-2" @click="applyLogFilters">
                    <Filter class="h-4 w-4" />
                    应用筛选
                  </Button>
                  <Button variant="ghost" size="sm" @click="resetLogFilters">
                    重置
                  </Button>
                  <Button
                    variant="outline"
                    size="sm"
                    class="gap-2"
                    :disabled="isLogLoading"
                    @click="loadLoginLogs"
                  >
                    <RefreshCcw class="h-4 w-4" />
                    刷新
                  </Button>
                </div>
              </div>
            </CardHeader>
            <CardContent class="space-y-4">
              <div class="max-h-[60vh] overflow-auto rounded-lg border">
                <Table class="min-w-max">
                  <TableHeader class="bg-muted/50">
                    <TableRow>
                      <TableHead class="w-10">
                        <div class="flex items-center justify-center">
                          <Checkbox
                            :model-value="logSelectAllState"
                            aria-label="Select all"
                            @update:model-value="toggleLogSelectAll"
                          />
                        </div>
                      </TableHead>
                      <TableHead
                        v-if="logColumnVisibility.uuid"
                        class="text-xs uppercase tracking-wider text-muted-foreground"
                      >
                        UUID
                      </TableHead>
                      <TableHead
                        v-if="logColumnVisibility.loginAt"
                        class="text-xs uppercase tracking-wider text-muted-foreground"
                      >
                        登录时间
                      </TableHead>
                      <TableHead
                        v-if="logColumnVisibility.loginSource"
                        class="text-xs uppercase tracking-wider text-muted-foreground"
                      >
                        登录来源
                      </TableHead>
                      <TableHead class="text-right text-xs uppercase tracking-wider text-muted-foreground">
                        操作
                      </TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody v-if="isLogLoading">
                    <TableRow v-for="index in 5" :key="index">
                      <TableCell class="py-3">
                        <div class="flex items-center justify-center">
                          <Skeleton class="h-4 w-4 rounded-sm" />
                        </div>
                      </TableCell>
                      <TableCell v-if="logColumnVisibility.uuid" class="py-3">
                        <Skeleton class="h-3 w-28" />
                      </TableCell>
                      <TableCell v-if="logColumnVisibility.loginAt" class="py-3">
                        <Skeleton class="h-3 w-28" />
                      </TableCell>
                      <TableCell v-if="logColumnVisibility.loginSource" class="py-3">
                        <Skeleton class="h-3 w-16" />
                      </TableCell>
                      <TableCell class="py-3 text-right">
                        <Skeleton class="ml-auto h-8 w-8" />
                      </TableCell>
                    </TableRow>
                  </TableBody>
                  <TableBody v-else>
                    <TableEmpty
                      v-if="loginLogs.length === 0"
                      :colspan="logTableColspan"
                      class="text-muted-foreground"
                    >
                      未找到登录日志，请调整筛选或刷新重试。
                    </TableEmpty>
                    <template v-else>
                      <TableRow v-for="log in loginLogs" :key="log.id">
                        <TableCell class="py-3">
                          <div class="flex items-center justify-center">
                            <Checkbox
                              :model-value="isLogRowSelected(log.id)"
                              aria-label="Select row"
                              @update:model-value="(value) => toggleLogSelect(log.id, value)"
                            />
                          </div>
                        </TableCell>
                        <TableCell
                          v-if="logColumnVisibility.uuid"
                          class="py-3 text-muted-foreground"
                          :title="log.uuid || ''"
                        >
                          {{ log.uuid ? shortUuid(log.uuid) : "-" }}
                        </TableCell>
                        <TableCell v-if="logColumnVisibility.loginAt" class="py-3 text-muted-foreground">
                          {{ formatDateTime(log.loginAt) }}
                        </TableCell>
                        <TableCell
                          v-if="logColumnVisibility.loginSource"
                          class="py-3 text-muted-foreground"
                        >
                          {{ log.loginSource ?? "-" }}
                        </TableCell>
                        <TableCell class="py-3 text-right">
                          <DropdownMenu>
                            <DropdownMenuTrigger as-child>
                              <Button variant="ghost" size="icon" class="h-8 w-8">
                                <MoreVertical class="h-4 w-4" />
                              </Button>
                            </DropdownMenuTrigger>
                            <DropdownMenuContent align="end">
                              <DropdownMenuItem disabled>暂无操作</DropdownMenuItem>
                            </DropdownMenuContent>
                          </DropdownMenu>
                        </TableCell>
                      </TableRow>
                    </template>
                  </TableBody>
                </Table>
              </div>

              <div class="flex flex-col gap-3 text-sm text-muted-foreground lg:flex-row lg:items-center lg:justify-between">
                <span>{{ logSelectionSummary }}</span>
                <div class="flex flex-wrap items-center gap-4">
                  <div class="flex items-center gap-2">
                    <span>每页条数</span>
                    <Select
                      :model-value="String(logPagination.size)"
                      @update:model-value="handleLogPageSizeChange"
                    >
                      <SelectTrigger size="sm" class="w-20">
                        <SelectValue :placeholder="String(logPagination.size)" />
                      </SelectTrigger>
                      <SelectContent align="end">
                        <SelectItem
                          v-for="size in pageSizeOptions"
                          :key="size"
                          :value="String(size)"
                        >
                          {{ size }}
                        </SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div class="flex items-center gap-2">
                    <span>第 {{ logPagination.page }} / {{ logTotalPages }} 页</span>
                    <div class="flex items-center gap-1">
                      <Button
                        variant="outline"
                        size="icon"
                        class="h-8 w-8"
                        :disabled="logPagination.page <= 1 || isLogLoading"
                        @click="goLogFirst"
                      >
                        <ChevronsLeft class="h-4 w-4" />
                        <span class="sr-only">Go to first page</span>
                      </Button>
                      <Button
                        variant="outline"
                        size="icon"
                        class="h-8 w-8"
                        :disabled="logPagination.page <= 1 || isLogLoading"
                        @click="goLogPrev"
                      >
                        <ChevronLeft class="h-4 w-4" />
                        <span class="sr-only">Go to previous page</span>
                      </Button>
                      <Button
                        variant="outline"
                        size="icon"
                        class="h-8 w-8"
                        :disabled="logPagination.page >= logTotalPages || isLogLoading"
                        @click="goLogNext"
                      >
                        <ChevronRight class="h-4 w-4" />
                        <span class="sr-only">Go to next page</span>
                      </Button>
                      <Button
                        variant="outline"
                        size="icon"
                        class="h-8 w-8"
                        :disabled="logPagination.page >= logTotalPages || isLogLoading"
                        @click="goLogLast"
                      >
                        <ChevronsRight class="h-4 w-4" />
                        <span class="sr-only">Go to last page</span>
                      </Button>
                    </div>
                  </div>
                </div>
              </div>

              <p v-if="logErrorMessage" class="text-sm text-destructive">
                {{ logErrorMessage }}
              </p>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>

    <Dialog v-model:open="isDialogOpen">
      <DialogContent class="gap-6">
        <DialogHeader class="space-y-1">
          <DialogTitle>
            {{ formMode === "create" ? "创建用户" : "更新用户" }}
          </DialogTitle>
          <DialogDescription>
            {{ formMode === "create"
              ? "新增用户到系统目录。"
              : "更新用户信息，密码留空表示不修改。" }}
          </DialogDescription>
        </DialogHeader>

        <div class="grid gap-4">
          <div class="flex items-center gap-3 rounded-lg border bg-muted/40 p-3">
            <Avatar class="h-12 w-12">
              <AvatarImage
                v-if="formState.avatarUrl"
                :src="formState.avatarUrl"
                :alt="formState.nickName || formState.username"
              />
              <AvatarFallback class="bg-muted text-sm font-semibold text-muted-foreground">
                {{ formState.nickName ? formState.nickName.slice(0, 1) : "N" }}
              </AvatarFallback>
            </Avatar>
            <div>
              <p class="text-sm font-medium">
                {{ formState.nickName || "新用户" }}
              </p>
              <p class="text-xs text-muted-foreground">
                {{ formState.username || "尚未填写用户名" }}
              </p>
            </div>
          </div>
          <div class="grid gap-2">
            <Label for="form-nick-name">昵称</Label>
            <Input id="form-nick-name" v-model="formState.nickName" />
          </div>
          <div class="grid gap-2">
            <Label for="form-username">用户名</Label>
            <Input id="form-username" v-model="formState.username" />
          </div>
          <div class="grid gap-2">
            <Label for="form-password">密码</Label>
            <Input
              id="form-password"
              v-model="formState.password"
              type="password"
              autocomplete="new-password"
            />
            <p v-if="isEditMode" class="text-xs text-muted-foreground">
              留空则不修改
            </p>
          </div>
          <div class="grid gap-2">
            <Label for="form-avatar">头像地址</Label>
            <Input id="form-avatar" v-model="formState.avatarUrl" />
          </div>
          <div class="grid gap-2">
            <Label for="form-permission">权限</Label>
            <Select
              :model-value="formState.permission"
              @update:model-value="setFormPermission"
            >
              <SelectTrigger id="form-permission" class="w-full">
                <SelectValue placeholder="请选择权限" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem
                  v-for="option in permissionFormOptions"
                  :key="option.value"
                  :value="option.value"
                >
                  {{ option.label }}
                </SelectItem>
              </SelectContent>
            </Select>
          </div>
          <p v-if="formError" class="text-sm text-destructive">
            {{ formError }}
          </p>
        </div>

        <DialogFooter class="mt-auto flex flex-col gap-2 sm:flex-row">
          <Button variant="outline" class="w-full sm:w-auto" @click="isDialogOpen = false">
            取消
          </Button>
          <Button class="w-full sm:w-auto" :disabled="isSaving" @click="submitForm">
            {{ formMode === "create" ? "创建用户" : "保存修改" }}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>

    <AlertDialog v-model:open="isDeleteOpen">
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>确认删除用户</AlertDialogTitle>
          <AlertDialogDescription>
            {{ deleteTarget?.nickName || deleteTarget?.username || "该用户" }}
            将被永久删除，且无法恢复。
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>取消</AlertDialogCancel>
          <AlertDialogAction
            class="bg-destructive text-white hover:bg-destructive/90"
            :disabled="!!deletingUuid"
            @click="confirmDelete"
          >
            删除
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
  </div>
</template>

<style scoped>
.dashboard-surface {
  --dash-cream: #f7f3ea;
}

.dashboard-bg {
  background:
    radial-gradient(46rem 30rem at 12% 12%, rgba(231, 241, 245, 0.9), transparent 60%),
    radial-gradient(42rem 30rem at 90% 20%, rgba(246, 230, 234, 0.75), transparent 58%),
    linear-gradient(120deg, var(--dash-cream) 0%, #fdfaf4 52%, #f8fbfc 100%);
}

.dashboard-grid {
  background-image:
    linear-gradient(rgba(15, 23, 42, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(15, 23, 42, 0.05) 1px, transparent 1px);
  background-size: 40px 40px;
  opacity: 0.5;
}

.dashboard-orb {
  position: absolute;
  border-radius: 999px;
  filter: blur(12px);
  opacity: 0.65;
  animation: float 9s ease-in-out infinite;
  pointer-events: none;
}

.dashboard-orb--one {
  height: 220px;
  width: 220px;
  top: 10%;
  left: 55%;
  background: radial-gradient(
    circle at 30% 30%,
    rgba(125, 211, 252, 0.55),
    rgba(125, 211, 252, 0)
  );
}

.dashboard-orb--two {
  height: 180px;
  width: 180px;
  bottom: 10%;
  left: 8%;
  background: radial-gradient(
    circle at 30% 30%,
    rgba(252, 211, 77, 0.5),
    rgba(252, 211, 77, 0)
  );
  animation-delay: -3s;
}

@keyframes float {
  0%,
  100% {
    transform: translateY(0px);
  }
  50% {
    transform: translateY(-16px);
  }
}
</style>
