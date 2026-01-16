<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Home, LayoutDashboard, Users, Settings, FileText, ChevronRight, ChevronsUpDown, User, LogOut } from 'lucide-vue-next'
import { SidebarTrigger } from '@/components/ui/sidebar'
import {
  Sidebar,
  SidebarContent,
  SidebarFooter,
  SidebarGroup,
  SidebarGroupContent,
  SidebarGroupLabel,
  SidebarHeader,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
  SidebarMenuSub,
  SidebarMenuSubButton,
  SidebarMenuSubItem,
  SidebarRail,
} from '@/components/ui/sidebar'
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from '@/components/ui/collapsible'
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu'
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar'

const router = useRouter()

// 用户信息
interface UserInfo {
  uuid: string
  nickName: string
  username: string
  avatarUrl: string | null
}

const userInfo = ref<UserInfo | null>(null)

// 计算头像 fallback 文本（nickName 的第一位）
const avatarFallback = computed(() => {
  const base = userInfo.value?.nickName || userInfo.value?.username || '用户'
  return base.slice(0, 1)
})

// 从 localStorage 加载用户信息
onMounted(() => {
  try {
    const storedUser = localStorage.getItem('erp_user')
    if (storedUser) {
      userInfo.value = JSON.parse(storedUser)
    }
  } catch (error) {
    console.error('Failed to load user info:', error)
  }
})

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('erp_token')
  localStorage.removeItem('erp_user')
  router.push('/auth/login')
}

// 菜单项配置
const menuItems = [
  {
    title: '首页',
    url: '/',
    icon: Home,
  },
  {
    title: '仪表板',
    url: '/dashboard',
    icon: LayoutDashboard,
  },
  {
    title: '管理',
    url: '/admin',
    icon: Users,
    items: [
      {
        title: '用户管理',
        url: '/admin/users',
      },
    ],
  }
]
</script>

<template>
  <Sidebar collapsible="icon">
    <SidebarHeader>
      <SidebarMenu>
        <SidebarMenuItem>
          <div class="flex w-full items-center gap-2 group-data-[state=collapsed]:justify-center">
            <SidebarMenuButton size="lg" as-child class="flex-1 group-data-[state=collapsed]:hidden">
              <a href="/" class="flex items-center gap-3">
                <div
                  class="flex aspect-square size-8 items-center justify-center rounded-lg bg-sidebar-primary text-sidebar-primary-foreground"
                >
                  <LayoutDashboard class="size-4" />
                </div>
                <div class="grid flex-1 text-left text-sm leading-tight">
                  <span class="truncate font-semibold">ERP System</span>
                  <span class="truncate text-xs">企业资源管理</span>
                </div>
              </a>
            </SidebarMenuButton>
            <SidebarTrigger />
          </div>
        </SidebarMenuItem>
      </SidebarMenu>
    </SidebarHeader>

    <SidebarContent>
      <SidebarGroup>
        <SidebarGroupLabel>主要功能</SidebarGroupLabel>
        <SidebarGroupContent>
          <SidebarMenu>
            <SidebarMenuItem v-for="item in menuItems" :key="item.title">
              <!-- 无子菜单的项 -->
              <template v-if="!item.items">
                <SidebarMenuButton :is-active="$route.path === item.url" as-child>
                  <a :href="item.url">
                    <component :is="item.icon" />
                    <span>{{ item.title }}</span>
                  </a>
                </SidebarMenuButton>
              </template>

              <!-- 有子菜单的项 -->
              <template v-else>
                <Collapsible as-child default-open class="group/collapsible">
                  <SidebarMenuItem>
                    <CollapsibleTrigger as-child>
                      <SidebarMenuButton>
                        <component :is="item.icon" />
                        <span>{{ item.title }}</span>
                        <ChevronRight
                          class="ml-auto transition-transform group-data-[state=open]/collapsible:rotate-90"
                        />
                      </SidebarMenuButton>
                    </CollapsibleTrigger>
                    <CollapsibleContent>
                      <SidebarMenuSub>
                        <SidebarMenuSubItem v-for="subItem in item.items" :key="subItem.title">
                          <SidebarMenuSubButton
                            :is-active="$route.path === subItem.url"
                            as-child
                          >
                            <a :href="subItem.url">
                              <span>{{ subItem.title }}</span>
                            </a>
                          </SidebarMenuSubButton>
                        </SidebarMenuSubItem>
                      </SidebarMenuSub>
                    </CollapsibleContent>
                  </SidebarMenuItem>
                </Collapsible>
              </template>
            </SidebarMenuItem>
          </SidebarMenu>
        </SidebarGroupContent>
      </SidebarGroup>
    </SidebarContent>

    <SidebarFooter>
      <SidebarMenu>
        <SidebarMenuItem>
          <DropdownMenu>
            <DropdownMenuTrigger as-child>
              <SidebarMenuButton size="lg" class="data-[state=open]:bg-sidebar-accent data-[state=open]:text-sidebar-accent-foreground">
                <Avatar class="h-8 w-8 rounded-lg">
                  <AvatarImage v-if="userInfo?.avatarUrl" :src="userInfo.avatarUrl" :alt="userInfo.nickName" />
                  <AvatarFallback class="rounded-lg bg-blue-500 text-base font-semibold text-white">
                    {{ avatarFallback }}
                  </AvatarFallback>
                </Avatar>
                <div class="grid flex-1 text-left text-sm leading-tight">
                  <span class="truncate font-semibold">{{ userInfo?.nickName || '用户名' }}</span>
                  <span class="truncate text-xs">{{ userInfo?.username || 'username' }}</span>
                </div>
                <ChevronsUpDown class="ml-auto size-4" />
              </SidebarMenuButton>
            </DropdownMenuTrigger>
            <DropdownMenuContent class="w-[--radix-dropdown-menu-trigger-width] min-w-56 rounded-lg" side="bottom" align="end" :side-offset="4">
              <DropdownMenuLabel class="p-0 font-normal">
                <div class="flex items-center gap-2 px-1 py-1.5 text-left text-sm">
                  <Avatar class="h-8 w-8 rounded-lg">
                    <AvatarImage v-if="userInfo?.avatarUrl" :src="userInfo.avatarUrl" :alt="userInfo.nickName" />
                    <AvatarFallback class="rounded-lg bg-blue-500 text-base font-semibold text-white">
                      {{ avatarFallback }}
                    </AvatarFallback>
                  </Avatar>
                  <div class="grid flex-1 text-left text-sm leading-tight">
                    <span class="truncate font-semibold">{{ userInfo?.nickName || '用户名' }}</span>
                    <span class="truncate text-xs">{{ userInfo?.username || 'username' }}</span>
                  </div>
                </div>
              </DropdownMenuLabel>
              <DropdownMenuSeparator />
              <DropdownMenuItem @click="router.push('/user/profile')">
                <User class="mr-2 size-4" />
                个人资料
              </DropdownMenuItem>
              <DropdownMenuItem>
                <Settings class="mr-2 size-4" />
                设置
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem @click="handleLogout">
                <LogOut class="mr-2 size-4" />
                退出登录
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </SidebarMenuItem>
      </SidebarMenu>
    </SidebarFooter>

    <SidebarRail />
  </Sidebar>
</template>

<style scoped>
a,
button,
[role='button'],
[role='menuitem'] {
  cursor: pointer;
}
</style>
