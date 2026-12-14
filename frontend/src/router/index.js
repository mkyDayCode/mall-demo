import Vue from 'vue'
import Router from 'vue-router'
Vue.use(Router)

export default new Router({
  // 去掉访问路径中的 # 号，这个 # 号产生的原因
  mode: 'history',
  routes: [
    {
      path: '/',
      redirect : '/back/login'
    },
    {
      path: '/back/login',
      name: 'Login',
      component: () => import('@/views/back/Login'),
      meta: {
        title: '登录'
      }
    },
    {
      path: '/front/mall',
      name: 'Mall',
      component: () => import('@/views/front/Mall'),
      meta: {
        title: '商城首页'
      }
    },
    {
      path: '/front/pay',
      name: 'Pay',
      component: () => import('@/views/front/Pay'),
      meta: {
        title: '模拟支付'
      }
    },
    {
      path: '/front/myOrders',
      name: 'MyOrders',
      component: () => import('@/views/front/MyOrders'),
      meta: {
        title: '我的订单'
      }
    },
    {
      path: '/front/cart',
      name: 'Cart',
      component: () => import('@/views/front/Cart'),
      meta: {
        title: '购物车'
      }
    },
    {
      path: '/back/index',
      name: 'Index',
      component: () => import('@/views/back/Index'),
      children: [
        {
          path: 'userList', // 子路由
          name: 'UserList',
          component: () => import('@/views/back/user/UserList')
        },
        {
          path: 'blackList', // 子路由
          name: 'BlackList',
          component: () => import('@/views/back/user/BlackList')
        },
        {
          path: 'userSelf', // 子路由
          name: 'UserSelf',
          component: () => import('@/views/back/user/UserSelf')
        },
        {
          path: 'productList', // 子路由
          name: 'ProductList',
          component: () => import('@/views/back/product/ProductList')
        },
        {
          path: 'blackProductList', // 子路由
          name: 'BlackProductList',
          component: () => import('@/views/back/product/BlackProductList')
        },
        {
          path: 'hotList', // 子路由
          name: 'HotList',
          component: () => import('@/views/back/hot/HotList')
        },
        {
          path: 'commentList', // 子路由
          name: 'commentList',
          component: () => import('@/views/back/comment/CommentList')
        },
        {
          path: 'blackCommentList', // 子路由
          name: 'BlackCommentList',
          component: () => import('@/views/back/comment/BlackCommentList')
        },
        {
          path: 'payList', // 子路由
          name: 'PayList',
          component: () => import('@/views/back/pay/PayList')
        },
        {
          path: 'invalidList', // 子路由
          name: 'InvalidList',
          component: () => import('@/views/back/pay/InvalidList')
        },
        {
          path: 'orderList', // 子路由
          name: 'OrderList',
          component: () => import('@/views/back/order/OrderList')
        },
        {
          path: 'itemTypeList', // 子路由
          name: 'ItemTypeList',
          component: () => import('@/views/back/itemType/itemTypeList')
        },
      ]
    }
  ]
})
