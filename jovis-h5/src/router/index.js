import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue')
  },
  {
    path: '/auto-login',
    name: 'AutoLogin',
    component: () => import('@/views/login/AutoLoginView.vue')
  },
  {
    path: '/',
    redirect: '/conversation'
  },
  {
    path: '/conversation',
    name: 'Conversation',
    component: () => import('@/views/conversation/ConversationView.vue'),
    meta: { requiresAuth: true, showTabBar: true }
  },
  {
    path: '/contacts',
    name: 'Contacts',
    component: () => import('@/views/contacts/ContactsView.vue'),
    meta: { requiresAuth: true, showTabBar: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/profile/ProfileView.vue'),
    meta: { requiresAuth: true, showTabBar: true }
  },
  {
    path: '/profile/edit',
    name: 'ProfileEdit',
    component: () => import('@/views/profile/ProfileEdit.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/chat/:type/:targetId',
    name: 'Chat',
    component: () => import('@/views/chat/ChatView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/group/create',
    name: 'CreateGroup',
    component: () => import('@/views/group/CreateGroupView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/group/my',
    name: 'MyGroups',
    component: () => import('@/views/group/MyGroupsView.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userId = localStorage.getItem('userId')
  if (to.meta.requiresAuth && !userId) {
    next('/login')
  } else {
    next()
  }
})

export default router
