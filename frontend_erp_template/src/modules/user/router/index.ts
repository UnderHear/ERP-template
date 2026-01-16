import type { RouteRecordRaw } from "vue-router"

export const userRoutes: Array<RouteRecordRaw> = [
  {
    path: "/user",
    name: "User",
    component: () => import("@/layout/Layout.vue"),
    children: [
      {
        path: "profile",
        name: "UserProfile",
        component: () => import("../view/profile.vue"),
      },
    ],
  },
]
