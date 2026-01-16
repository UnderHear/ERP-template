<script setup lang="ts">
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import {
  BarChart3,
  Bell,
  Blocks,
  CreditCard,
  Package,
  ShieldCheck,
  Sparkles,
  TrendingUp,
  Users,
} from "lucide-vue-next"

type MetricTone = "emerald" | "sky" | "amber"
type MetricCard = {
  label: string
  value: string
  change: string
  note: string
  tone: MetricTone
  icon: typeof Package
}

const metrics: MetricCard[] = [
  {
    label: "Open orders",
    value: "128",
    change: "+8.2%",
    note: "since yesterday",
    tone: "emerald",
    icon: Package,
  },
  {
    label: "Inbound value",
    value: "$82.4k",
    change: "+3.4%",
    note: "new purchase plans",
    tone: "sky",
    icon: TrendingUp,
  },
  {
    label: "Spend guardrail",
    value: "92%",
    change: "-1.1%",
    note: "budget utilization",
    tone: "amber",
    icon: ShieldCheck,
  },
]

const quickActions = [
  { label: "Create purchase order", icon: Blocks },
  { label: "Approve supplier invoice", icon: CreditCard },
  { label: "Sync warehouse counts", icon: Package },
  { label: "Assign fulfillment team", icon: Users },
]

const focusBoards = [
  {
    title: "Supply chain pulse",
    detail: "4 vendors awaiting confirmation",
    progress: 68,
  },
  {
    title: "Cashflow checkpoint",
    detail: "Next payout in 2 days",
    progress: 54,
  },
  {
    title: "Customer fulfillment",
    detail: "15 shipments leave tonight",
    progress: 82,
  },
]

const activityFeed = [
  {
    title: "Pricing review completed",
    meta: "Finance team updated 12 SKUs",
    time: "12 min ago",
  },
  {
    title: "Inventory variance resolved",
    meta: "Warehouse A reconciled count",
    time: "45 min ago",
  },
  {
    title: "New vendor onboarded",
    meta: "Yutong Logistics signed SLA",
    time: "2 hours ago",
  },
]

const toneClass = (tone: MetricTone) => `metric-tone metric-tone--${tone}`
</script>

<template>
  <div class="dashboard-root relative min-h-screen overflow-hidden text-slate-900">
    <div class="dashboard-bg absolute inset-0"></div>
    <div class="dashboard-grid absolute inset-0"></div>
    <div class="dashboard-orb dashboard-orb--one"></div>
    <div class="dashboard-orb dashboard-orb--two"></div>

    <div
      class="relative mx-auto flex min-h-screen w-full max-w-6xl flex-col gap-10 px-6 py-12"
    >
      <header class="flex flex-col gap-6 lg:flex-row lg:items-center lg:justify-between">
        <div class="space-y-3">
          <p class="text-xs uppercase tracking-[0.32em] text-slate-500">
            Operations command center
          </p>
          <h1 class="dashboard-title text-4xl font-semibold sm:text-5xl">
            Keep every workflow on one canvas.
          </h1>
          <p class="max-w-2xl text-base text-slate-600">
            Track procurement, inventory, and finance signals in a single live
            cockpit. Prioritize what needs action, then orchestrate the rest.
          </p>
        </div>
        <div class="flex flex-wrap gap-3">
          <Button class="h-10 px-5">Create order</Button>
          <Button variant="outline" class="h-10 px-5">Review alerts</Button>
        </div>
      </header>

      <section class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        <Card
          v-for="metric in metrics"
          :key="metric.label"
          class="metric-card motion-rise"
        >
          <CardHeader class="space-y-3">
            <div class="flex items-center justify-between">
              <span class="text-xs uppercase tracking-[0.24em] text-slate-500">{{
                metric.label
              }}</span>
              <span :class="toneClass(metric.tone)">
                <component :is="metric.icon" class="h-4 w-4" />
              </span>
            </div>
            <CardTitle class="text-3xl font-semibold text-slate-900">
              {{ metric.value }}
            </CardTitle>
          </CardHeader>
          <CardContent class="flex items-center justify-between text-sm">
            <span class="font-medium text-emerald-600">
              {{ metric.change }}
            </span>
            <span class="text-slate-500">{{ metric.note }}</span>
          </CardContent>
        </Card>
      </section>

      <section class="grid gap-6 lg:grid-cols-[1.4fr_1fr]">
        <Card class="panel-card motion-rise">
          <CardHeader class="flex items-center justify-between">
            <div class="space-y-2">
              <p class="text-xs uppercase tracking-[0.24em] text-slate-500">
                Focus board
              </p>
              <CardTitle class="text-2xl">Workflow momentum</CardTitle>
            </div>
            <span class="pulse-chip">
              <Sparkles class="h-4 w-4" />
              Live
            </span>
          </CardHeader>
          <CardContent class="grid gap-4">
            <div
              v-for="board in focusBoards"
              :key="board.title"
              class="focus-card"
            >
              <div class="flex items-center justify-between text-sm">
                <span class="font-medium text-slate-800">{{ board.title }}</span>
                <span class="text-xs text-slate-500">{{ board.progress }}%</span>
              </div>
              <p class="text-xs text-slate-500">{{ board.detail }}</p>
              <div class="progress-track">
                <div
                  class="progress-bar"
                  :style="{ width: `${board.progress}%` }"
                ></div>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card class="panel-card motion-rise">
          <CardHeader class="flex items-center justify-between">
            <div class="space-y-2">
              <p class="text-xs uppercase tracking-[0.24em] text-slate-500">
                Quick actions
              </p>
              <CardTitle class="text-2xl">Launch tasks</CardTitle>
            </div>
            <Bell class="h-5 w-5 text-slate-400" />
          </CardHeader>
          <CardContent class="grid gap-3">
            <Button
              v-for="action in quickActions"
              :key="action.label"
              variant="outline"
              class="h-11 justify-between"
            >
              <span class="flex items-center gap-2">
                <component :is="action.icon" class="h-4 w-4 text-slate-500" />
                {{ action.label }}
              </span>
              <span class="text-xs text-slate-400">Open</span>
            </Button>
          </CardContent>
        </Card>
      </section>

      <section class="grid gap-6 lg:grid-cols-[1.2fr_1fr]">
        <Card class="panel-card motion-rise">
          <CardHeader class="flex items-center justify-between">
            <div class="space-y-2">
              <p class="text-xs uppercase tracking-[0.24em] text-slate-500">
                Activity stream
              </p>
              <CardTitle class="text-2xl">Recent signals</CardTitle>
            </div>
            <Button variant="ghost" class="h-8 text-xs">View all</Button>
          </CardHeader>
          <CardContent class="grid gap-4">
            <div
              v-for="activity in activityFeed"
              :key="activity.title"
              class="activity-row"
            >
              <div class="activity-dot"></div>
              <div class="space-y-1">
                <p class="text-sm font-medium text-slate-800">
                  {{ activity.title }}
                </p>
                <p class="text-xs text-slate-500">{{ activity.meta }}</p>
              </div>
              <span class="text-xs text-slate-400">{{ activity.time }}</span>
            </div>
          </CardContent>
        </Card>

        <Card class="panel-card motion-rise">
          <CardHeader class="space-y-2">
            <p class="text-xs uppercase tracking-[0.24em] text-slate-500">
              Intelligence
            </p>
            <CardTitle class="text-2xl">Decision highlights</CardTitle>
          </CardHeader>
          <CardContent class="grid gap-4">
            <div class="insight-card">
              <div class="flex items-center gap-2 text-sm font-medium">
                <BarChart3 class="h-4 w-4 text-sky-600" />
                Forecast variance
              </div>
              <p class="text-sm text-slate-600">
                West region demand is trending 12% higher than last quarter.
              </p>
            </div>
            <div class="insight-card">
              <div class="flex items-center gap-2 text-sm font-medium">
                <ShieldCheck class="h-4 w-4 text-emerald-600" />
                Compliance lane
              </div>
              <p class="text-sm text-slate-600">
                Audit trail is complete for 96% of active purchase orders.
              </p>
            </div>
          </CardContent>
        </Card>
      </section>
    </div>
  </div>
</template>

<style scoped>
@import url("https://fonts.googleapis.com/css2?family=Manrope:wght@400;500;600;700&family=Playfair+Display:wght@600;700&display=swap");

.dashboard-root {
  font-family: "Manrope", "Noto Sans SC", "PingFang SC", "Microsoft YaHei",
    sans-serif;
  --dash-ink: #0f172a;
  --dash-cream: #f7f3ea;
  --dash-rose: #f6e6ea;
  --dash-mist: #e7f1f5;
}

.dashboard-title {
  font-family: "Playfair Display", "Noto Serif SC", "Songti SC", serif;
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

.metric-card,
.panel-card {
  border-color: rgba(15, 23, 42, 0.08);
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(14px);
  box-shadow: 0 22px 48px rgba(15, 23, 42, 0.08);
}

.metric-tone {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 32px;
  width: 32px;
  border-radius: 12px;
  border: 1px solid rgba(15, 23, 42, 0.08);
}

.metric-tone--emerald {
  background: rgba(16, 185, 129, 0.15);
  color: #059669;
}

.metric-tone--sky {
  background: rgba(14, 165, 233, 0.18);
  color: #0284c7;
}

.metric-tone--amber {
  background: rgba(245, 158, 11, 0.18);
  color: #d97706;
}

.pulse-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  border-radius: 999px;
  border: 1px solid rgba(15, 23, 42, 0.12);
  padding: 6px 12px;
  font-size: 12px;
  color: #0f172a;
  background: rgba(255, 255, 255, 0.7);
}

.focus-card {
  display: grid;
  gap: 8px;
  border-radius: 16px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  background: rgba(255, 255, 255, 0.8);
  padding: 14px;
}

.progress-track {
  height: 6px;
  border-radius: 999px;
  background: rgba(148, 163, 184, 0.2);
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #0ea5e9, #10b981);
}

.activity-row {
  display: grid;
  grid-template-columns: 10px 1fr auto;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 14px;
  border: 1px solid rgba(15, 23, 42, 0.06);
  background: rgba(255, 255, 255, 0.8);
}

.activity-dot {
  height: 8px;
  width: 8px;
  border-radius: 999px;
  background: #38bdf8;
  box-shadow: 0 0 0 4px rgba(56, 189, 248, 0.18);
}

.insight-card {
  display: grid;
  gap: 8px;
  border-radius: 16px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  padding: 14px;
  background: rgba(255, 255, 255, 0.75);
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
