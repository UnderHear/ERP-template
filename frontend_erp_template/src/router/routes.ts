import type { RouteRecordRaw } from 'vue-router'
import { authRoutes } from '../modules/auth/router'
import { indexRoutes } from '../modules/index/router'
import { dashboardRoutes } from '../modules/dashboard/router'
import { userRoutes } from '../modules/user/router'
import { adminRoutes } from '../modules/admin/router'

export const routes: Array<RouteRecordRaw> = [
    ...authRoutes,
    ...indexRoutes,
    ...dashboardRoutes,
    ...userRoutes,
    ...adminRoutes,
]
