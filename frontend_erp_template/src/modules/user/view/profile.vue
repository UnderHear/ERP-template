<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue"
import { Button } from "@/components/ui/button"
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar"
import {
  fetchProfile,
  updatePassword,
  type UserProfile,
} from "@/modules/user/api/profile"

const profile = ref<UserProfile | null>(null)
const isLoading = ref(false)
const loadError = ref("")

const passwordForm = reactive({
  oldPassword: "",
  newPassword: "",
  confirmPassword: "",
})
const passwordError = ref("")
const passwordSuccess = ref("")
const isUpdating = ref(false)

const initials = computed(() => {
  const base = profile.value?.nickName || profile.value?.username || "用户"
  return base.slice(0, 1).toUpperCase()
})

const getToken = () => {
  return localStorage.getItem("erp_token") || ""
}

const loadProfile = async () => {
  if (isLoading.value) {
    return
  }
  loadError.value = ""
  isLoading.value = true
  try {
    const token = getToken()
    if (!token) {
      throw new Error("缺少登录凭证")
    }
    profile.value = await fetchProfile(token)
  } catch (error) {
    loadError.value =
      error instanceof Error ? error.message : "加载用户信息失败"
  } finally {
    isLoading.value = false
  }
}

const handlePasswordUpdate = async () => {
  if (isUpdating.value) {
    return
  }
  passwordError.value = ""
  passwordSuccess.value = ""

  if (!passwordForm.oldPassword || !passwordForm.oldPassword.trim()) {
    passwordError.value = "请输入原密码"
    return
  }
  if (!passwordForm.newPassword || !passwordForm.newPassword.trim()) {
    passwordError.value = "请输入新密码"
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    passwordError.value = "两次输入的密码不一致"
    return
  }

  isUpdating.value = true
  try {
    const token = getToken()
    if (!token) {
      throw new Error("缺少登录凭证")
    }
    await updatePassword(token, {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
    })
    passwordForm.oldPassword = ""
    passwordForm.newPassword = ""
    passwordForm.confirmPassword = ""
    passwordSuccess.value = "密码已更新"
  } catch (error) {
    passwordError.value =
      error instanceof Error ? error.message : "更新密码失败"
  } finally {
    isUpdating.value = false
  }
}

onMounted(() => {
  void loadProfile()
})
</script>

<template>
  <div class="profile-shell relative min-h-screen overflow-hidden text-slate-900">
    <div class="profile-bg absolute inset-0"></div>
    <div class="profile-grid absolute inset-0"></div>
    <div class="profile-orb profile-orb--one"></div>
    <div class="profile-orb profile-orb--two"></div>

    <div class="relative mx-auto flex w-full max-w-5xl flex-col gap-8 px-6 py-12">
      <header class="profile-header flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div class="space-y-3">
          <p class="profile-eyebrow text-xs uppercase tracking-[0.35em] text-slate-500">
            账户
          </p>
          <h1 class="profile-title text-4xl font-semibold sm:text-5xl">
            个人资料与安全
          </h1>
          <p class="max-w-xl text-base text-slate-600">
            查看个人信息，并在需要时修改密码。
          </p>
        </div>
        <Button
          variant="outline"
          class="h-10 px-5"
          :disabled="isLoading"
          @click="loadProfile"
        >
          刷新资料
        </Button>
      </header>

      <section class="profile-content grid gap-6 lg:grid-cols-[1.1fr_0.9fr]">
        <Card class="profile-card motion-rise">
          <CardHeader class="space-y-3">
            <CardTitle class="text-2xl">用户信息</CardTitle>
            <CardDescription>
              查看用户信息。
            </CardDescription>
          </CardHeader>
          <CardContent class="grid gap-6">
            <div class="flex items-center gap-4">
              <Avatar class="h-16 w-16">
                <AvatarImage
                  v-if="profile?.avatarUrl"
                  :src="profile.avatarUrl"
                  :alt="profile?.nickName || profile?.username || '用户'"
                />
                <AvatarFallback class="bg-slate-900 text-2xl font-semibold text-white">
                  {{ initials }}
                </AvatarFallback>
              </Avatar>
              <div class="space-y-1">
                <p class="text-lg font-semibold text-slate-900">
                  {{ profile?.nickName || "未知用户" }}
                </p>
                <p class="text-sm text-slate-500">
                  @{{ profile?.username || "-" }}
                </p>
              </div>
            </div>

            <div class="profile-meta grid gap-4 sm:grid-cols-2">
              <div class="meta-item">
                <span class="meta-label">UUID</span>
                <span class="meta-value">{{ profile?.uuid || "-" }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">账号</span>
                <span class="meta-value">{{ profile?.username || "-" }}</span>
              </div>
            </div>

            <p v-if="loadError" class="text-sm text-rose-600">
              {{ loadError }}
            </p>
          </CardContent>
        </Card>

        <Card class="profile-card motion-rise">
          <CardHeader class="space-y-3">
            <CardTitle class="text-2xl">修改密码</CardTitle>
            <CardDescription>
              修改密码。
            </CardDescription>
          </CardHeader>
          <CardContent>
            <form class="grid gap-4" @submit.prevent="handlePasswordUpdate">
              <div class="grid gap-2">
                <Label for="old-password">原密码</Label>
                <Input
                  id="old-password"
                  v-model="passwordForm.oldPassword"
                  type="password"
                  autocomplete="current-password"
                />
              </div>
              <div class="grid gap-2">
                <Label for="new-password">新密码</Label>
                <Input
                  id="new-password"
                  v-model="passwordForm.newPassword"
                  type="password"
                  autocomplete="new-password"
                />
              </div>
              <div class="grid gap-2">
                <Label for="confirm-password">确认新密码</Label>
                <Input
                  id="confirm-password"
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  autocomplete="new-password"
                />
              </div>
              <p v-if="passwordError" class="text-sm text-rose-600">
                {{ passwordError }}
              </p>
              <p v-if="passwordSuccess" class="text-sm text-emerald-600">
                {{ passwordSuccess }}
              </p>
            </form>
          </CardContent>
          <CardFooter>
            <Button class="h-10 w-full" :disabled="isUpdating" @click="handlePasswordUpdate">
              提交修改
            </Button>
          </CardFooter>
        </Card>
      </section>
    </div>
  </div>
</template>

<style scoped>
@import url("https://fonts.googleapis.com/css2?family=Noto+Sans+SC:wght@400;500;600;700&display=swap");

.profile-shell {
  font-family: "Noto Sans SC", "PingFang SC", "Microsoft YaHei", sans-serif;
  --profile-ink: #0f172a;
  --profile-cream: #f7f1e8;
  --profile-sage: #e3efe6;
  --profile-sky: #d7e7f5;
}

.profile-title {
  font-family: "Noto Sans SC", "PingFang SC", "Microsoft YaHei", sans-serif;
}

.profile-bg {
  background:
    radial-gradient(44rem 28rem at 12% 12%, rgba(227, 239, 230, 0.95), transparent 60%),
    radial-gradient(36rem 26rem at 88% 16%, rgba(215, 231, 245, 0.9), transparent 58%),
    linear-gradient(120deg, var(--profile-cream) 0%, #fbf7f2 50%, #f3f8fb 100%);
}

.profile-grid {
  background-image:
    linear-gradient(rgba(15, 23, 42, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(15, 23, 42, 0.04) 1px, transparent 1px);
  background-size: 36px 36px;
  opacity: 0.5;
}

.profile-orb {
  position: absolute;
  border-radius: 999px;
  filter: blur(14px);
  opacity: 0.6;
  pointer-events: none;
  animation: drift 10s ease-in-out infinite;
}

.profile-orb--one {
  height: 220px;
  width: 220px;
  top: 14%;
  left: 65%;
  background: radial-gradient(
    circle at 30% 30%,
    rgba(82, 196, 167, 0.5),
    rgba(82, 196, 167, 0)
  );
}

.profile-orb--two {
  height: 180px;
  width: 180px;
  bottom: 12%;
  left: 8%;
  background: radial-gradient(
    circle at 30% 30%,
    rgba(59, 130, 246, 0.45),
    rgba(59, 130, 246, 0)
  );
  animation-delay: -3s;
}

.profile-card {
  border-color: rgba(15, 23, 42, 0.08);
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(12px);
  box-shadow: 0 18px 44px rgba(15, 23, 42, 0.08);
}

.profile-meta {
  border-radius: 16px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  padding: 16px;
  background: rgba(255, 255, 255, 0.7);
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.meta-label {
  text-transform: uppercase;
  letter-spacing: 0.18em;
  font-size: 11px;
  color: #94a3b8;
}

.meta-value {
  font-size: 14px;
  font-weight: 600;
  color: #0f172a;
  word-break: break-all;
}

.motion-rise {
  animation: rise 0.7s ease both;
}

@keyframes rise {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes drift {
  0%,
  100% {
    transform: translateY(0px);
  }
  50% {
    transform: translateY(-16px);
  }
}
</style>
