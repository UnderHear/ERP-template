<script setup lang="ts">
import { Button } from "@/components/ui/button"
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card"
import { Separator } from "@/components/ui/separator"
import { SidebarTrigger } from "@/components/ui/sidebar"
import {
  CalendarClock,
  CreditCard,
  DollarSign,
  Download,
  Filter,
  ShoppingCart,
  TrendingDown,
  TrendingUp,
  Users,
} from "lucide-vue-next"

type Trend = "up" | "down"
type StatItem = {
  title: string
  value: string
  change: string
  changeLabel: string
  trend: Trend
  icon: typeof DollarSign
}

const stats: StatItem[] = [
  {
    title: "Total revenue",
    value: "$128,450",
    change: "+12.5%",
    changeLabel: "from last month",
    trend: "up",
    icon: DollarSign,
  },
  {
    title: "New orders",
    value: "1,248",
    change: "+8.1%",
    changeLabel: "from last week",
    trend: "up",
    icon: ShoppingCart,
  },
  {
    title: "Active accounts",
    value: "8,642",
    change: "-2.1%",
    changeLabel: "from last month",
    trend: "down",
    icon: Users,
  },
  {
    title: "Chargebacks",
    value: "12",
    change: "+3.2%",
    changeLabel: "from last week",
    trend: "up",
    icon: CreditCard,
  },
]

const recentSales = [
  {
    name: "Olivia Martin",
    email: "olivia.martin@example.com",
    amount: "+$1,999.00",
    initials: "OM",
  },
  {
    name: "Jackson Lee",
    email: "jackson.lee@example.com",
    amount: "+$1,250.00",
    initials: "JL",
  },
  {
    name: "Isabella Nguyen",
    email: "isabella.nguyen@example.com",
    amount: "+$825.50",
    initials: "IN",
  },
  {
    name: "William Kim",
    email: "william.kim@example.com",
    amount: "+$642.75",
    initials: "WK",
  },
  {
    name: "Sofia Patel",
    email: "sofia.patel@example.com",
    amount: "+$512.25",
    initials: "SP",
  },
]

const orders = [
  {
    id: "SO-1021",
    customer: "Acme Industries",
    status: "Processing",
    total: "$2,140.00",
    date: "Jun 18, 2025",
  },
  {
    id: "SO-1022",
    customer: "Northwind",
    status: "Pending",
    total: "$987.00",
    date: "Jun 18, 2025",
  },
  {
    id: "SO-1023",
    customer: "Globex Corp",
    status: "Shipped",
    total: "$4,560.00",
    date: "Jun 17, 2025",
  },
  {
    id: "SO-1024",
    customer: "Aperture Labs",
    status: "Processing",
    total: "$1,760.00",
    date: "Jun 17, 2025",
  },
  {
    id: "SO-1025",
    customer: "Initech",
    status: "Failed",
    total: "$320.00",
    date: "Jun 16, 2025",
  },
  {
    id: "SO-1026",
    customer: "Stark Systems",
    status: "Shipped",
    total: "$3,210.00",
    date: "Jun 16, 2025",
  },
]

const trendClass = (trend: Trend) =>
  trend === "up"
    ? "text-emerald-600 dark:text-emerald-400"
    : "text-rose-600 dark:text-rose-400"

const trendIcon = (trend: Trend) => (trend === "up" ? TrendingUp : TrendingDown)

const statusStyles: Record<string, string> = {
  Processing: "bg-sky-500/10 text-sky-700 dark:text-sky-300",
  Shipped: "bg-emerald-500/10 text-emerald-700 dark:text-emerald-300",
  Pending: "bg-amber-500/10 text-amber-700 dark:text-amber-300",
  Failed: "bg-rose-500/10 text-rose-700 dark:text-rose-300",
}

const statusClass = (status: string) =>
  statusStyles[status] ?? "bg-muted text-muted-foreground"
</script>

<template>
  <div class="flex min-h-full flex-col">
    <header
      class="sticky top-0 z-10 border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60"
    >
      <div class="flex h-14 items-center gap-2 px-4 lg:px-6">
        <SidebarTrigger class="-ml-1" />
        <Separator orientation="vertical" class="mx-2 h-4" />
        <h1 class="text-base font-medium">Dashboard</h1>
        <div class="ml-auto flex items-center gap-2">
          <Button variant="outline" size="sm" class="hidden sm:inline-flex">
            View docs
          </Button>
        </div>
      </div>
    </header>

    <div class="flex flex-1 flex-col gap-6 px-4 py-6 lg:px-6">
      <div class="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
        <div class="space-y-1">
          <h2 class="text-2xl font-semibold tracking-tight">Overview</h2>
          <p class="text-sm text-muted-foreground">
            Monitor orders, revenue, and team health in one glance.
          </p>
        </div>
        <div class="flex flex-wrap items-center gap-2">
          <Button variant="outline" size="sm" class="gap-2">
            <CalendarClock class="h-4 w-4" />
            Last 30 days
          </Button>
          <Button variant="outline" size="sm" class="gap-2">
            <Filter class="h-4 w-4" />
            Filters
          </Button>
          <Button size="sm" class="gap-2">
            <Download class="h-4 w-4" />
            Export
          </Button>
        </div>
      </div>

      <section class="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        <Card v-for="stat in stats" :key="stat.title">
          <CardHeader class="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardDescription>{{ stat.title }}</CardDescription>
            <component :is="stat.icon" class="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div class="text-2xl font-semibold">{{ stat.value }}</div>
            <div class="mt-2 flex items-center gap-1 text-xs text-muted-foreground">
              <component
                :is="trendIcon(stat.trend)"
                :class="trendClass(stat.trend)"
                class="h-3.5 w-3.5"
              />
              <span :class="trendClass(stat.trend)" class="font-medium">
                {{ stat.change }}
              </span>
              <span>{{ stat.changeLabel }}</span>
            </div>
          </CardContent>
        </Card>
      </section>

      <section class="grid gap-6 lg:grid-cols-[2fr_1fr]">
        <Card class="overflow-hidden">
          <CardHeader
            class="flex flex-col gap-2 border-b pb-4 sm:flex-row sm:items-center sm:justify-between"
          >
            <div class="space-y-1">
              <CardTitle>Traffic overview</CardTitle>
              <CardDescription>Daily sessions for the last 30 days.</CardDescription>
            </div>
            <Button variant="outline" size="sm" class="gap-2">
              <CalendarClock class="h-4 w-4" />
              Last 30 days
            </Button>
          </CardHeader>
          <CardContent class="pt-4">
            <div class="h-64 rounded-lg border border-dashed bg-muted/40"></div>
            <div class="mt-4 grid gap-4 sm:grid-cols-2">
              <div class="rounded-lg border px-4 py-3">
                <p class="text-xs text-muted-foreground">Mobile share</p>
                <p class="text-lg font-semibold">68%</p>
                <p class="text-xs text-muted-foreground">+6.1% vs last period</p>
              </div>
              <div class="rounded-lg border px-4 py-3">
                <p class="text-xs text-muted-foreground">Desktop share</p>
                <p class="text-lg font-semibold">32%</p>
                <p class="text-xs text-muted-foreground">-2.4% vs last period</p>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Recent sales</CardTitle>
            <CardDescription>Latest revenue wins across channels.</CardDescription>
          </CardHeader>
          <CardContent class="space-y-4">
            <div v-for="sale in recentSales" :key="sale.email" class="flex items-center gap-4">
              <div
                class="flex h-10 w-10 items-center justify-center rounded-full bg-muted text-xs font-semibold text-muted-foreground"
              >
                {{ sale.initials }}
              </div>
              <div class="flex-1 space-y-1">
                <p class="text-sm font-medium leading-none">{{ sale.name }}</p>
                <p class="text-xs text-muted-foreground">{{ sale.email }}</p>
              </div>
              <div class="text-sm font-medium">{{ sale.amount }}</div>
            </div>
          </CardContent>
          <div class="border-t px-6 py-4">
            <Button variant="outline" size="sm" class="w-full">
              View all sales
            </Button>
          </div>
        </Card>
      </section>

      <section>
        <Card>
          <CardHeader class="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
            <div class="space-y-1">
              <CardTitle>Open orders</CardTitle>
              <CardDescription>Live queue across fulfillment hubs.</CardDescription>
            </div>
            <Button variant="outline" size="sm" class="gap-2">
              <Filter class="h-4 w-4" />
              Filter
            </Button>
          </CardHeader>
          <CardContent class="p-0">
            <div class="overflow-x-auto">
              <table class="w-full text-sm">
                <thead class="bg-muted/50 text-muted-foreground">
                  <tr>
                    <th class="px-6 py-3 text-left font-medium">Order</th>
                    <th class="px-6 py-3 text-left font-medium">Customer</th>
                    <th class="px-6 py-3 text-left font-medium">Status</th>
                    <th class="px-6 py-3 text-right font-medium">Total</th>
                    <th class="px-6 py-3 text-left font-medium">Date</th>
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="order in orders"
                    :key="order.id"
                    class="border-t transition-colors hover:bg-muted/40"
                  >
                    <td class="px-6 py-3 font-medium">{{ order.id }}</td>
                    <td class="px-6 py-3">{{ order.customer }}</td>
                    <td class="px-6 py-3">
                      <span
                        :class="statusClass(order.status)"
                        class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium"
                      >
                        {{ order.status }}
                      </span>
                    </td>
                    <td class="px-6 py-3 text-right font-medium">{{ order.total }}</td>
                    <td class="px-6 py-3 text-muted-foreground">{{ order.date }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </CardContent>
          <div class="flex items-center justify-between border-t px-6 py-3 text-sm text-muted-foreground">
            <span>Showing 1-6 of 24 orders</span>
            <div class="flex items-center gap-2">
              <Button variant="outline" size="sm" class="h-8 px-2">Previous</Button>
              <Button variant="outline" size="sm" class="h-8 px-2">Next</Button>
            </div>
          </div>
        </Card>
      </section>
    </div>
  </div>
</template>
