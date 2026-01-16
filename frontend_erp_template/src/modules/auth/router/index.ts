import type { RouteRecordRaw } from 'vue-router'

export const authRoutes: Array<RouteRecordRaw> = [
    {
        path: '/auth',
        name: 'Auth',
        children: [
            {
                path: 'login',
                name: 'Login',
                component: () => import('../view/login.vue'),
            },
            {
                path: 'register',
                name: 'Register',
                component: () => import('../view/register.vue'),
            },
        ],
    }
]
