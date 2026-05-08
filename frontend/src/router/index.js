import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('../views/Cart.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/product/:id',
    name: 'ProductDetail',
    component: () => import('../views/ProductDetail.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/shop/detail/:id',
    name: 'ShopDetail',
    component: () => import('../views/ShopDetail.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/category/:categoryId',
    name: 'CategoryGoodsList',
    component: () => import('../views/CategoryGoodsList.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/search',
    name: 'SearchList',
    component: () => import('../views/SearchList.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('../views/OrderList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/address',
    name: 'AddressList',
    component: () => import('../views/AddressList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/collect',
    name: 'CollectList',
    component: () => import('../views/CollectList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/user',
    component: () => import('../views/user/UserLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'info',
        name: 'UserInfo',
        component: () => import('../views/user/UserInfo.vue')
      },
      {
        path: 'orders',
        name: 'UserOrderList',
        component: () => import('../views/OrderList.vue')
      },
      {
        path: 'address',
        name: 'UserAddressList',
        component: () => import('../views/AddressList.vue')
      },
      {
        path: 'collect',
        name: 'UserCollectList',
        component: () => import('../views/CollectList.vue')
      },
      {
        path: '',
        redirect: '/user/info'
      }
    ]
  },
  {
    path: '/merchant',
    component: () => import('../views/merchant/MerchantLayout.vue'),
    meta: { requiresAuth: true, requiresMerchant: true },
    children: [
      {
        path: '',
        name: 'MerchantDashboard',
        component: () => import('../views/merchant/ProductList.vue')
      },
      {
        path: 'products',
        name: 'MerchantProductList',
        component: () => import('../views/merchant/ProductList.vue')
      },
      {
        path: 'product/add',
        name: 'MerchantProductAdd',
        component: () => import('../views/merchant/ProductForm.vue')
      },
      {
        path: 'product/edit/:id',
        name: 'MerchantProductEdit',
        component: () => import('../views/merchant/ProductForm.vue')
      },
      {
        path: 'orders',
        name: 'MerchantOrderList',
        component: () => import('../views/merchant/MerchantOrderList.vue')
      },
      {
        path: 'shop',
        name: 'MerchantShopSettings',
        component: () => import('../views/merchant/ShopSettings.vue')
      },
      {
        path: 'analytics/preference',
        name: 'MerchantAnalytics',
        component: () => import('../views/merchant/MerchantAnalytics.vue')
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('../views/admin/Dashboard.vue')
      },
      {
        path: 'products',
        name: 'AdminProductList',
        component: () => import('../views/admin/ProductList.vue')
      },
      {
        path: 'orders',
        name: 'AdminOrderList',
        component: () => import('../views/admin/OrderList.vue')
      },
      {
        path: 'merchants',
        name: 'AdminMerchantList',
        component: () => import('../views/admin/MerchantList.vue')
      },
      {
        path: 'users',
        name: 'AdminUserList',
        component: () => import('../views/admin/UserList.vue')
      },
      {
        path: 'analytics/buyer-preference',
        name: 'AdminAnalytics',
        component: () => import('../views/admin/AdminAnalytics.vue')
      },
      {
        path: '', // Default redirect
        redirect: '/admin/dashboard'
      }
    ]
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue')
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const userToken = userStore.token
  
  // Determine if target route is admin
  const isAdminRoute = to.path.startsWith('/admin')
  
  if (isAdminRoute) {
    const adminToken = sessionStorage.getItem('adminToken')
    const adminUser = JSON.parse(sessionStorage.getItem('adminUser') || '{}')
    
    if (!adminToken) {
      next('/login')
    } else if (to.meta.requiresAdmin && adminUser.role !== 'ADMIN') {
      next('/') 
    } else {
      next()
    }
  } else {
    // Normal user / merchant routes
    if (to.meta.requiresAuth && !userToken) {
      next('/login')
    } else if (to.meta.requiresMerchant) {
       if (userStore.userInfo.role !== 'MERCHANT') {
           // Not a merchant, redirect to home
           next('/')
       } else {
           next()
       }
    } else {
      next()
    }
  }
})

export default router
