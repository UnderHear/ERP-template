<script setup lang="ts">
import { reactive, ref } from "vue"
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
import { loginUser } from "@/modules/auth/api/login"
import { ArrowRight, BarChart3, Blocks, ShieldCheck } from "lucide-vue-next"

const router = useRouter()
const form = reactive({
  username: "",
  password: "",
})
const isSubmitting = ref(false)
const errorMessage = ref("")
const successMessage = ref("")

const handleSubmit = async () => {
  if (isSubmitting.value) {
    return
  }
  errorMessage.value = ""
  successMessage.value = ""

  if (!form.username.trim()) {
    errorMessage.value = "请输入账号"
    return
  }
  if (!form.password) {
    errorMessage.value = "请输入密码"
    return
  }

  isSubmitting.value = true
  try {
    const result = await loginUser({
      username: form.username.trim(),
      password: form.password,
    })
    if (result?.token) {
      localStorage.setItem("erp_token", result.token)
    }
    if (result?.userInfo) {
      localStorage.setItem("erp_user", JSON.stringify(result.userInfo))
    }
    successMessage.value = "登录成功"    
    // 延迟跳转到首页
    setTimeout(() => {
      router.push("/")
    }, 500)  } catch (error) {
    errorMessage.value =
      error instanceof Error ? error.message : "登录失败，请稍后重试"
  } finally {
    isSubmitting.value = false
  }
}

const handleGoToRegister = () => {
  router.push("/auth/register")
}
</script>

<template>
  <div class="login-root relative min-h-screen overflow-hidden text-slate-900">
    <div class="login-bg absolute inset-0"></div>
    <div class="login-grid absolute inset-0"></div>
    <div class="login-orb login-orb--one"></div>
    <div class="login-orb login-orb--two"></div>

    <div
      class="relative mx-auto flex min-h-screen w-full max-w-6xl flex-col justify-center gap-12 px-6 py-12 lg:flex-row lg:items-stretch lg:gap-16"
    >
      <section class="flex flex-col justify-center gap-8 lg:w-1/2">
        <div class="motion-rise flex items-center gap-3" style="--delay: 0s">
          <div
            class="grid h-12 w-12 place-items-center rounded-2xl border border-white/70 bg-white/80 text-base font-semibold shadow-sm"
          >
            <span class="text-base">ERP</span>
          </div>
          <div class="text-xs uppercase tracking-[0.35em] text-slate-500">
            Aurora Desk
          </div>
        </div>
        <div class="motion-rise space-y-4" style="--delay: 0.08s">
          <p class="text-sm font-medium text-emerald-700">一体化业务中枢</p>
          <h1
            class="login-title text-4xl font-semibold leading-tight text-slate-900 sm:text-5xl"
          >
            把采购、库存、财务放进同一张画布
          </h1>
          <p class="max-w-lg text-base text-slate-600">
            统一数据口径，自动触发审批，实时掌握资金与供应链节奏。
          </p>
        </div>
        <div class="motion-rise grid gap-4 sm:grid-cols-2" style="--delay: 0.16s">
          <div class="stat-card">
            <div class="flex items-center gap-2 text-sm font-medium text-slate-700">
              <ShieldCheck class="h-4 w-4 text-emerald-600" />
              风险守护
            </div>
            <p class="mt-3 text-3xl font-semibold text-slate-900">99.9%</p>
            <p class="text-xs text-slate-500">异常预警覆盖</p>
          </div>
          <div class="stat-card">
            <div class="flex items-center gap-2 text-sm font-medium text-slate-700">
              <BarChart3 class="h-4 w-4 text-sky-600" />
              流程效率
            </div>
            <p class="mt-3 text-3xl font-semibold text-slate-900">+34%</p>
            <p class="text-xs text-slate-500">平均周转提升</p>
          </div>
        </div>
        <div class="motion-rise flex flex-wrap gap-3 text-xs text-slate-500" style="--delay: 0.24s">
          <span class="tag-chip">智能审批</span>
          <span class="tag-chip">多组织权限</span>
          <span class="tag-chip">预算控制</span>
          <span class="tag-chip">移动端随行</span>
        </div>
      </section>
      <section class="flex items-center lg:w-[26rem]">
        <Card class="login-card motion-rise w-full" style="--delay: 0.12s">
          <CardHeader class="space-y-2">
            <div class="flex items-center gap-2 text-xs font-medium text-amber-700">
              <Blocks class="h-4 w-4" />
              系统入口
            </div>
            <CardTitle class="text-2xl">欢迎回来</CardTitle>
            <CardDescription>请输入账号密码登录</CardDescription>
          </CardHeader>
          <CardContent>
            <form class="grid gap-4" @submit.prevent="handleSubmit">
              <div class="grid gap-2">
                <Label for="account">账号</Label>
                <Input
                  id="account"
                  v-model="form.username"
                  autocomplete="username"
                  placeholder="工号 / 邮箱 / 手机号"
                />
              </div>
              <div class="grid gap-2">
                <div class="flex items-center justify-between">
                  <Label for="password">密码</Label>
                  <Button
                    variant="link"
                    class="h-auto p-0 text-xs text-slate-500"
                    type="button"
                  >
                    
                  </Button>
                </div>
                <Input
                  id="password"
                  v-model="form.password"
                  type="password"
                  autocomplete="current-password"
                  placeholder="输入登录密码"
                />
              </div>
              <div class="flex items-center justify-between text-xs text-slate-500">
                <label class="flex items-center gap-2">
                  <input
                    type="checkbox"
                    class="h-4 w-4 rounded border-slate-300 text-emerald-600 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-emerald-500/50"
                  />
                  7 天内免登录
                </label>
                <span></span>
              </div>
              <p v-if="errorMessage" class="text-xs text-rose-600">
                {{ errorMessage }}
              </p>
              <p v-if="successMessage" class="text-xs text-emerald-600">
                {{ successMessage }}
              </p>
              <Button class="h-11 text-base" :disabled="isSubmitting">
                登录
                <ArrowRight class="h-4 w-4" />
              </Button>
              <Button variant="outline" class="h-11" type="button">
                使用其他方式登录
              </Button>
            </form>
          </CardContent>
          <CardFooter class="flex flex-col gap-3 text-xs text-slate-500">
            <div class="flex items-center justify-between gap-3">
              <span>还没有账号？</span>
              <Button
                variant="link"
                class="h-auto p-0 text-xs text-slate-600"
                type="button"
                @click="handleGoToRegister"
              >
                点击注册新账号
              </Button>
            </div>
            <p class="text-[11px]">登录即表示你同意企业数据合规与隐私条款。</p>
          </CardFooter>
        </Card>
      </section>
    </div>
  </div>
</template>

<style scoped>
@import url("https://fonts.googleapis.com/css2?family=Noto+Sans+SC:wght@400;500;600;700&family=Noto+Serif+SC:wght@600;700&display=swap");

.login-root {
  font-family: "Noto Sans SC", "PingFang SC", "Microsoft YaHei", sans-serif;
  --login-ink: #0f172a;
  --login-warm: #f5e6d4;
  --login-pearl: #faf6f0;
  --login-teal: #1f7a7a;
  --login-sky: #70a4d6;
}

.login-title {
  font-family: "Noto Serif SC", "Songti SC", serif;
}

.login-bg {
  background:
    radial-gradient(50rem 32rem at 8% 12%, rgba(112, 164, 214, 0.35), transparent 60%),
    radial-gradient(42rem 30rem at 88% 18%, rgba(31, 122, 122, 0.28), transparent 58%),
    linear-gradient(120deg, var(--login-pearl) 0%, var(--login-warm) 46%, #fdf8f1 100%);
}

.login-grid {
  background-image:
    linear-gradient(rgba(15, 23, 42, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(15, 23, 42, 0.04) 1px, transparent 1px);
  background-size: 36px 36px;
  opacity: 0.6;
}

.login-orb {
  position: absolute;
  border-radius: 999px;
  filter: blur(10px);
  opacity: 0.7;
  animation: float 8s ease-in-out infinite;
  pointer-events: none;
}

.login-orb--one {
  height: 220px;
  width: 220px;
  top: 8%;
  left: 56%;
  background: radial-gradient(
    circle at 30% 30%,
    rgba(245, 201, 122, 0.75),
    rgba(245, 201, 122, 0)
  );
}

.login-orb--two {
  height: 180px;
  width: 180px;
  bottom: 12%;
  left: 8%;
  background: radial-gradient(
    circle at 30% 30%,
    rgba(112, 164, 214, 0.6),
    rgba(112, 164, 214, 0)
  );
  animation-delay: -3s;
}

.login-card {
  border-color: rgba(15, 23, 42, 0.08);
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(12px);
  box-shadow: 0 30px 60px rgba(15, 23, 42, 0.12);
}

.stat-card {
  border-radius: 18px;
  border: 1px solid rgba(255, 255, 255, 0.7);
  background: rgba(255, 255, 255, 0.72);
  padding: 16px;
  box-shadow: 0 18px 30px rgba(15, 23, 42, 0.08);
}

.tag-chip {
  border-radius: 999px;
  border: 1px solid rgba(15, 23, 42, 0.12);
  background: rgba(255, 255, 255, 0.65);
  padding: 6px 12px;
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
    transform: translateY(-18px);
  }
}
</style>
