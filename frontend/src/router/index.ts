import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: '/',
            component: () => import('@/components/Navi.vue'),
            meta: { requiresAuth: true }, // 添加需要登录的标记
            redirect: '/home',
            children: [
                {
                    path: 'home',
                    name: 'Home',
                    component: () => import('@/views/HomeView.vue'),
                },
                {
                    path: 'categories',
                    name: 'Categories',
                    component: () => import('@/views/CategoryView.vue'),
                    meta: { roles: [0, 2] }, // 普通用户、测试账号
                },
                {
                    path: 'stats',
                    name: 'Stats',
                    component: () => import('@/views/StatsView.vue'),
                    meta: { roles: [1, 2] }, // 管理员、测试账号
                },
                {
                    path: 'books',
                    name: 'Books',
                    component: () => import('@/views/BookView.vue'),
                    meta: { roles: [0, 2] },
                },
                {
                    path: 'book/:id',
                    name: 'BookDetail',
                    component: () => import('@/views/BookDetailView.vue'),
                    meta: { roles: [0, 2] },
                },
                {
                    path: 'borrow',
                    name: 'Borrow',
                    component: () => import('@/views/BorrowView.vue'),
                    meta: { roles: [0, 2] },
                },
                {
                    path: 'profile',
                    name: 'Profile',
                    component: () => import('@/views/ProfileView.vue'),
                },
                {
                    path: 'profile/name',
                    name: 'Name',
                    component: () => import('@/views/ProfileNameView.vue'),
                },
                {
                    path: 'profile/password',
                    name: 'Password',
                    component: () => import('@/views/ProfilePasswordView.vue'),
                },
                {
                    path: 'profile/email',
                    name: 'Email',
                    component: () => import('@/views/ProfileEmailView.vue'),
                },
                {
                    path: 'profile/avatar',
                    name: 'Avatar',
                    component: () => import('@/views/ProfileAvatarView.vue'),
                },
                {
                    path: 'users',
                    name: 'Users',
                    component: () => import('@/views/UserManageView.vue'),
                    meta: { roles: [1, 2] },
                },
                {
                    path: 'book-manage',
                    name: 'BookManage',
                    component: () => import('@/views/BookManage.vue'),
                    meta: { roles: [1, 2] },
                },
                {
                    path: 'book-copy',
                    name: 'BookCopyManage',
                    component: () => import('@/views/BookCopyManage.vue'),
                    meta: { roles: [1, 2] },
                },
                {
                    path: 'book-type-manage',
                    name: 'BookTypeManage',
                    component: () => import('@/views/BookTypeManageView.vue'),
                    meta: { roles: [1, 2] },
                },
                {
                    path: 'borrow-manage',
                    name: 'BorrowManage',
                    component: () => import('@/views/BorrowManageView.vue'),
                    meta: { roles: [1, 2] },
                },
                {
                    path: 'announcement',
                    name: 'Announcement',
                    component: () => import('@/views/AnnounceManage.vue')
                },
            ]
        },
        {
            path: '/login',
            name: 'Login',
            component: () => import('@/views/AuthView.vue'),
            meta: { requiresAuth: false }, // 登录页面不需要登录
        },
        {
            path: '/forgot-password',
            name: 'ForgotPassword',
            component: () => import('@/views/ForgotPasswordView.vue'),
            meta: { requiresAuth: false },
        },
    ]
})

router.beforeEach((to) => {
    const authStore = useAuthStore()
    if (to.meta.requiresAuth && !authStore.token) {
        return '/login'
    }
    const roles = to.meta.roles as number[] | undefined
    if (roles && !roles.includes(authStore.role)) {
        return '/home'
    }
})

export default router
