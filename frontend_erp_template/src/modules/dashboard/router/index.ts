import type { RouteRecordRaw } from "vue-router"

export const dashboardRoutes: Array<RouteRecordRaw> = [
  {
    path: "/dashboard",
    name: "Dashboard",
    component: () => import("@/layout/Layout.vue"),
    children: [
      {
        path: "",
        name: "DashboardHome",
        component: () => import("../view/index.vue"),
      },
    ],
  },
]
