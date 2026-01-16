import type { RouteRecordRaw } from "vue-router"

export const adminRoutes: Array<RouteRecordRaw> = [
  {
    path: "/admin",
    name: "Admin",
    component: () => import("@/layout/Layout.vue"),
    children: [
      {
        path: "users",
        name: "AdminUsers",
        component: () => import("../view/users.vue"),
      },
    ],
  },
]
