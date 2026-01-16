<script setup lang="ts">
import { computed, reactive, ref } from "vue"
import { useRouter } from "vue-router"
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
import { registerUser } from "@/modules/auth/api/login"
import { Building2, CheckCircle2, Mail, Shield } from "lucide-vue-next"

interface RegisterForm {
  nickName: string
  username: string
  password: string
  confirmPassword: string
}

const router = useRouter()
const form = reactive<RegisterForm>({
  nickName: "",
  username: "",
  password: "",
  confirmPassword: "",
})
const isSubmitting = ref(false)
const errorMessage = ref("")
const successMessage = ref("")

const isPasswordMismatch = computed(
  () =>
    Boolean(form.password) &&
    Boolean(form.confirmPassword) &&
    form.password !== form.confirmPassword,
)

const handleSubmit = async () => {
  if (isSubmitting.value) {
    return
  }
  errorMessage.value = ""
  successMessage.value = ""

  const payload = {
    nickName: form.nickName.trim(),
    username: form.username.trim(),
    password: form.password,
  }

  if (!payload.nickName) {
    errorMessage.value = "请输入昵称"
    return
  }
  if (!payload.username) {
    errorMessage.value = "请输入账号"
    return
  }
  if (!payload.password) {
    errorMessage.value = "请输入密码"
    return
  }
  if (form.confirmPassword !== payload.password) {
    errorMessage.value = "两次输入的密码不一致"
    return
  }

  isSubmitting.value = true
  try {
    const result = await registerUser(payload)
    successMessage.value = "注册成功，账号已创建。"
    if (result?.token) {
      localStorage.setItem("erp_token", result.token)
    }
    if (result?.userInfo) {
      localStorage.setItem("erp_user", JSON.stringify(result.userInfo))
    }
  } catch (error) {
    errorMessage.value =
      error instanceof Error ? error.message : "注册失败，请稍后重试"
  } finally {
    isSubmitting.value = false
  }
}

const handleBackToLogin = () => {
  router.push("/auth/login")
}
</script>

<template>
  <div class="register-root relative min-h-screen overflow-hidden text-slate-900">
    <div class="register-bg absolute inset-0"></div>
    <div class="register-grid absolute inset-0"></div>
    <div class="register-orb register-orb--one"></div>
    <div class="register-orb register-orb--two"></div>

    <div class="relative mx-auto flex min-h-screen w-full max-w-6xl flex-col justify-center gap-10 px-6 py-12 lg:flex-row lg:items-center lg:gap-16">
      <section class="flex flex-col gap-6 lg:w-[26rem]">
        <div class="motion-rise flex items-center gap-3" style="--delay: 0s">
          <div class="grid h-12 w-12 place-items-center rounded-2xl border border-white/70 bg-white/80 text-base font-semibold shadow-sm">
            <span class="text-base">ERP</span>
          </div>
          <div class="text-xs uppercase tracking-[0.35em] text-slate-500">
            Onboard
          </div>
        </div>
        <div class="motion-rise space-y-3" style="--delay: 0.08s">
          <p class="text-sm font-medium text-rose-700">企业注册申请</p>
          <h1 class="register-title text-4xl font-semibold leading-tight text-slate-900">
            创建企业空间，配置你的组织结构
          </h1>
          <p class="text-base text-slate-600">
            提交后会生成企业账号，管理员可为员工分配普通用户权限。
          </p>
        </div>
        <div class="motion-rise grid gap-3 text-sm text-slate-600" style="--delay: 0.16s">
          <div class="feature-item">
            <Shield class="h-4 w-4 text-rose-600" />
            企业资料校验，快速审核
          </div>
          <div class="feature-item">
            <Building2 class="h-4 w-4 text-amber-600" />
            支持多组织与多事业部配置
          </div>
          <div class="feature-item">
            <CheckCircle2 class="h-4 w-4 text-emerald-600" />
            通过后自动生成审批模板
          </div>
        </div>
        <div class="motion-rise rounded-2xl border border-white/80 bg-white/70 p-4 text-xs text-slate-500 shadow-sm" style="--delay: 0.24s">
          <div class="flex items-center gap-2">
            <Mail class="h-4 w-4 text-slate-400" />
            注册完成后，我们会发送企业专属开通指南。
          </div>
        </div>
      </section>

      <section class="flex items-center lg:w-[28rem]">
        <Card class="register-card motion-rise w-full" style="--delay: 0.12s">
          <CardHeader class="space-y-2">
            <div class="text-xs font-medium text-rose-700">创建企业账户</div>
            <CardTitle class="text-2xl">填写基本信息</CardTitle>
            <CardDescription>注册账号。</CardDescription>
          </CardHeader>
          <CardContent>
            <form class="grid gap-4" @submit.prevent="handleSubmit">
              <div class="grid gap-2">
                <Label for="nick-name">昵称</Label>
                <Input
                  id="nick-name"
                  autocomplete="nickname"
                  placeholder="用于展示的昵称"
                  v-model="form.nickName"
                />
              </div>
              <div class="grid gap-2">
                <Label for="username">账号</Label>
                <Input
                  id="username"
                  autocomplete="username"
                  placeholder="手机号或邮箱"
                  v-model="form.username"
                />
              </div>
              <div class="grid gap-2">
                <Label for="password">设置密码</Label>
                <Input
                  id="password"
                  type="password"
                  autocomplete="new-password"
                  placeholder="设置登录密码"
                  v-model="form.password"
                />
              </div>
              <div class="grid gap-2">
                <Label for="confirm-password">确认密码</Label>
                <Input
                  id="confirm-password"
                  type="password"
                  autocomplete="new-password"
                  placeholder="再次输入密码"
                  v-model="form.confirmPassword"
                />
                <p v-if="isPasswordMismatch" class="text-xs text-rose-600">
                  两次输入的密码不一致
                </p>
              </div>
              <p v-if="errorMessage" class="text-xs text-rose-600">
                {{ errorMessage }}
              </p>
              <p v-if="successMessage" class="text-xs text-emerald-600">
                {{ successMessage }}
              </p>
              <Button class="h-11 text-base" :disabled="isSubmitting">
                {{ isSubmitting ? "提交中..." : "注册" }}
              </Button>
              <Button
                variant="outline"
                class="h-11"
                type="button"
                @click="handleBackToLogin"
              >
                返回登录
              </Button>
            </form>
          </CardContent>
          <CardFooter class="flex flex-col gap-3 text-xs text-slate-500">
            <p>提交即表示你同意企业服务协议与数据合规条款。</p>
            <div class="flex items-center justify-between text-[11px] text-slate-400">
              <span>需要帮助？</span>
              <span>support@erp.example</span>
            </div>
          </CardFooter>
        </Card>
      </section>
    </div>
  </div>
</template>

<style scoped>
@import url("https://fonts.googleapis.com/css2?family=Noto+Sans+SC:wght@400;500;600;700&family=Noto+Serif+SC:wght@600;700&display=swap");

.register-root {
  font-family: "Noto Sans SC", "PingFang SC", "Microsoft YaHei", sans-serif;
}

.register-title {
  font-family: "Noto Serif SC", "Songti SC", serif;
}

.register-bg {
  background:
    radial-gradient(52rem 32rem at 12% 10%, rgba(252, 177, 131, 0.35), transparent 60%),
    radial-gradient(48rem 34rem at 88% 18%, rgba(158, 209, 215, 0.32), transparent 58%),
    linear-gradient(120deg, #fdf2eb 0%, #fff7ef 46%, #fbf9f5 100%);
}

.register-grid {
  background-image:
    linear-gradient(rgba(15, 23, 42, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(15, 23, 42, 0.04) 1px, transparent 1px);
  background-size: 34px 34px;
  opacity: 0.55;
}

.register-orb {
  position: absolute;
  border-radius: 999px;
  filter: blur(10px);
  opacity: 0.7;
  animation: float 8s ease-in-out infinite;
  pointer-events: none;
}

.register-orb--one {
  height: 200px;
  width: 200px;
  top: 12%;
  right: 16%;
  background: radial-gradient(
    circle at 30% 30%,
    rgba(253, 174, 142, 0.65),
    rgba(253, 174, 142, 0)
  );
}

.register-orb--two {
  height: 180px;
  width: 180px;
  bottom: 10%;
  left: 12%;
  background: radial-gradient(
    circle at 30% 30%,
    rgba(124, 195, 204, 0.6),
    rgba(124, 195, 204, 0)
  );
  animation-delay: -3s;
}

.register-card {
  border-color: rgba(15, 23, 42, 0.08);
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
  box-shadow: 0 28px 60px rgba(15, 23, 42, 0.12);
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.7);
  border: 1px solid rgba(255, 255, 255, 0.9);
  padding: 8px 12px;
  box-shadow: 0 16px 26px rgba(15, 23, 42, 0.06);
}

.motion-rise {
  animation: rise 0.7s ease both;
  animation-delay: var(--delay, 0s);
}

@keyframes rise {
  from {
    opacity: 0;
    transform: translateY(18px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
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
