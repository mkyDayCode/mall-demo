<template>
  <div class="pay-page">
    <front-header active="cart"></front-header>

    <div class="pay-body">
      <el-card v-loading="loading" class="pay-card" shadow="never">
        <div slot="header" class="card-title">
          {{ cancelled ? '订单状态' : (paid ? '支付结果' : '模拟支付') }}
        </div>

        <div v-if="order">
          <div class="line"><span>订单号</span><b>{{ order.outTradeNo }}</b></div>
          <div class="line"><span>下单时间</span><b>{{ order.createTime }}</b></div>

          <div class="items">
            <div class="item item-head">
              <span class="col-name">商品</span>
              <span class="col-num">数量</span>
              <span class="col-price">小计</span>
            </div>
            <div class="item" v-for="(item, index) in order.items" :key="index">
              <span class="col-name">{{ item.productName }}</span>
              <span class="col-num">× {{ item.productAmount }}</span>
              <span class="col-price">¥ {{ money(item.subtotal) }}</span>
            </div>
          </div>

          <div class="line amount">
            <span>共 {{ order.totalCount }} 件，应付金额</span>
            <b>¥ {{ money(order.totalAmount) }}</b>
          </div>

          <template v-if="cancelled">
            <el-result icon="warning" title="订单已取消" sub-title="该订单已关闭，无法继续支付"></el-result>
            <div class="paid-actions">
              <el-button type="primary" @click="$router.push('/front/mall')">继续购物</el-button>
              <el-button @click="$router.push('/front/myOrders')">返回订单列表</el-button>
            </div>
          </template>

          <template v-else-if="!paid">
            <div class="line pay-type">
              <span>支付方式</span>
              <el-radio-group v-model="payType">
                <el-radio label="alipay">支付宝（模拟）</el-radio>
                <el-radio label="wechat">微信（模拟）</el-radio>
              </el-radio-group>
            </div>
            <el-button type="danger" class="pay-btn" :loading="paying" @click="confirmPay">
              {{ paying ? '支付处理中…' : '确认支付 ¥ ' + money(order.totalAmount) }}
            </el-button>
            <div class="cancel-line">
              <el-button type="text" @click="cancelOrder">取消订单</el-button>
            </div>
            <div class="tip">这是课程设计中的模拟支付，不会产生任何真实扣款。</div>
          </template>

          <template v-else>
            <el-result icon="success" title="支付成功" :sub-title="'交易号：' + tradeNo"></el-result>
            <div class="paid-actions">
              <el-button type="primary" @click="$router.push('/front/myOrders')">查看我的订单</el-button>
              <el-button @click="$router.push('/front/mall')">继续购物</el-button>
            </div>
          </template>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import FrontHeader from '@/components/FrontHeader'

export default {
  name: 'Pay',
  components: { FrontHeader },
  data() {
    return {
      outTradeNo: null,
      order: null,
      loading: false,
      paying: false,
      paid: false,
      tradeNo: '',
      payType: 'alipay'
    }
  },
  computed: {
    cancelled() {
      return !!this.order && this.order.orderState === 2
    }
  },
  methods: {
    money(value) {
      return Number(value || 0).toFixed(2)
    },
    loadOrder() {
      let _this = this
      _this.loading = true
      _this.$axios({
        url: 'shop/order',
        method: 'get',
        params: { outTradeNo: _this.outTradeNo }
      }).then(res => {
        if (res.data.status === 200) {
          _this.order = res.data.data
          _this.paid = res.data.data.paid
          _this.tradeNo = res.data.data.tradeNo || ''
        } else {
          _this.$message.error(res.data.msg)
          _this.$router.replace('/front/mall')
        }
      }).catch(() => {
        _this.$message.error('获取订单失败')
      }).then(() => {
        _this.loading = false
      })
    },
    cancelOrder() {
      let _this = this
      _this.$confirm('取消后这笔订单将关闭，确定吗？', '提示', {
        confirmButtonText: '确定取消',
        cancelButtonText: '再想想',
        type: 'warning'
      }).then(() => {
        _this.$axios({
          url: 'shop/order/cancel',
          method: 'post',
          params: { outTradeNo: _this.outTradeNo }
        }).then(res => {
          if (res.data.status === 200) {
            _this.$message.success(res.data.msg)
            _this.order.orderState = 2
          } else {
            _this.$message.error(res.data.msg)
          }
        }).catch(() => {
          _this.$message.error('取消失败')
        })
      }).catch(() => {})
    },
    confirmPay() {
      let _this = this
      _this.paying = true
      // 留一点"正在请求支付网关"的观感，模拟支付不需要真实延迟
      setTimeout(() => {
        _this.$axios({
          url: 'shop/pay',
          method: 'post',
          params: { outTradeNo: _this.outTradeNo }
        }).then(res => {
          if (res.data.status === 200) {
            _this.paid = true
            _this.tradeNo = res.data.data.tradeNo
            _this.$message.success('支付成功')
          } else {
            _this.$message.error(res.data.msg)
          }
        }).catch(() => {
          _this.$message.error('支付失败')
        }).then(() => {
          _this.paying = false
        })
      }, 600)
    }
  },
  created() {
    if (!sessionStorage.getItem('loginBackUserToken')) {
      this.$router.replace('/back/login')
      return
    }
    this.outTradeNo = this.$route.query.outTradeNo
    if (!this.outTradeNo) {
      this.$message.error('缺少订单号')
      this.$router.replace('/front/mall')
      return
    }
    this.loadOrder()
  }
}
</script>

<style scoped>
.pay-page {
  min-height: 100vh;
  background-color: #f5f6fa;
}
.pay-body {
  max-width: 640px;
  margin: 0 auto;
  padding: 32px 16px 48px;
}
.pay-card {
  border-radius: 8px;
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.line {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f2f2f5;
  font-size: 14px;
  color: #606266;
}
.line.amount {
  border-bottom: none;
  font-size: 16px;
  color: #e6463a;
}
.line.pay-type {
  border-bottom: none;
}
.items {
  border-bottom: 1px solid #f2f2f5;
  padding: 8px 0;
}
.item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
}
.item-head {
  font-size: 13px;
  color: #909399;
}
.col-name {
  flex: 1;
}
.col-num {
  width: 80px;
  text-align: center;
}
.col-price {
  width: 100px;
  text-align: right;
}
.pay-btn {
  width: 100%;
  margin-top: 16px;
}
.cancel-line {
  text-align: center;
  margin-top: 4px;
}
.tip {
  margin-top: 12px;
  font-size: 12px;
  color: #c0c4cc;
  text-align: center;
}
.paid-actions {
  text-align: center;
  margin-top: 8px;
}
</style>
