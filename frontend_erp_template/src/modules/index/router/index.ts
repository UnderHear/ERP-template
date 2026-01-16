import type { RouteRecordRaw } from "vue-router"

export const indexRoutes: Array<RouteRecordRaw> = [
  {
    path: "/",
    name: "Index",
    component: () => import("@/layout/Layout.vue"),
    children: [
      {
        path: "",
        name: "IndexHome",
        component: () => import("../view/index.vue"),
      },
    ],
  },
]
