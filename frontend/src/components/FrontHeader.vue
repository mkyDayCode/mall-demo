<template>
  <div class="front-header">
    <div class="brand">动漫商城</div>
    <div class="nav">
      <span :class="['nav-item', { active: active === 'mall' }]" @click="go('/front/mall')">商品列表</span>
      <span :class="['nav-item', { active: active === 'cart' }]" @click="go('/front/cart')">购物车</span>
      <span :class="['nav-item', { active: active === 'orders' }]" @click="go('/front/myOrders')">我的订单</span>
    </div>
    <div class="right">
      <span class="user">你好，{{ username }}</span>
      <el-button type="text" class="logout" @click="logout">退出登录</el-button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'FrontHeader',
  props: {
    active: {
      type: String,
      default: 'mall'
    }
  },
  data() {
    return {
      username: sessionStorage.getItem('loginBackUsername') || ''
    }
  },
  methods: {
    go(path) {
      if (this.$route.path !== path) {
        this.$router.push(path)
      }
    },
    logout() {
      let _this = this
      _this.$axios({
        url: 'user/logout',
        method: 'get'
      }).catch(() => {}).then(() => {
        sessionStorage.clear()
        _this.$router.replace('/back/login')
      })
    }
  }
}
</script>

<style scoped>
.front-header {
  display: flex;
  align-items: center;
  height: 64px;
  padding: 0 40px;
  background-color: #112346;
  color: #fff;
}
.brand {
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 2px;
}
.nav {
  margin-left: 48px;
  flex: 1;
}
.nav-item {
  margin-right: 28px;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.7);
  font-size: 15px;
}
.nav-item.active {
  color: #fff;
  font-weight: 600;
  border-bottom: 2px solid #13ce66;
  padding-bottom: 4px;
}
.right {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
}
.user {
  margin-right: 12px;
}
.logout {
  color: #ffd04b;
}
</style>
