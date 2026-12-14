<template>
  <div class="mall-page">
    <front-header active="mall"></front-header>

    <div class="mall-body">
      <div class="toolbar">
        <el-input
          v-model="pageData.param"
          placeholder="搜索商品名称"
          clearable
          class="search-input"
          @keyup.enter.native="search"
          @clear="search"></el-input>
        <el-button type="primary" icon="el-icon-search" @click="search">搜索</el-button>
      </div>

      <div v-loading="loading" class="product-wrap">
        <el-row :gutter="16">
          <el-col :span="6" v-for="item in tableData" :key="item.productId">
            <el-card class="product-card" shadow="hover">
              <div class="thumb">{{ item.productName.charAt(0) }}</div>
              <div class="name" :title="item.productName">{{ item.productName }}</div>
              <div class="price">¥ {{ item.productPrice.toFixed(2) }}</div>
              <div class="rate">
                <el-rate :value="item.ratingScore" disabled show-score score-template="{value}"></el-rate>
              </div>
              <div class="stock">库存 {{ item.stockQuantity }} 件</div>
              <div class="actions">
                <el-button
                  size="small"
                  class="act-btn"
                  :disabled="item.stockQuantity <= 0"
                  @click="addCart(item)">加入购物车</el-button>
                <el-button
                  type="primary"
                  size="small"
                  class="act-btn"
                  :disabled="item.stockQuantity <= 0"
                  @click="openBuy(item)">
                  {{ item.stockQuantity > 0 ? '立即购买' : '已售罄' }}
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-empty v-if="!loading && tableData.length === 0" description="暂无上架商品"></el-empty>
      </div>

      <div class="pager">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageData.size"
          :current-page="pageData.page"
          @current-change="handlePageChange"></el-pagination>
      </div>
    </div>

    <el-dialog title="确认购买" :visible.sync="buyVisible" width="420px">
      <div v-if="currentProduct" class="confirm-box">
        <div class="confirm-line"><span>商品</span><b>{{ currentProduct.productName }}</b></div>
        <div class="confirm-line"><span>单价</span><b>¥ {{ currentProduct.productPrice.toFixed(2) }}</b></div>
        <div class="confirm-line">
          <span>数量</span>
          <el-input-number v-model="amount" :min="1" :max="currentProduct.stockQuantity" size="small"></el-input-number>
        </div>
        <div class="confirm-line total"><span>应付</span><b>¥ {{ totalAmount }}</b></div>
      </div>
      <span slot="footer">
        <el-button @click="buyVisible = false">取消</el-button>
        <el-button type="primary" :loading="buying" @click="submitBuy">去支付</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import FrontHeader from '@/components/FrontHeader'

export default {
  name: 'Mall',
  components: { FrontHeader },
  data() {
    return {
      loading: false,
      tableData: [],
      total: 0,
      pageData: {
        page: 1,
        size: 8,
        param: ''
      },
      buyVisible: false,
      buying: false,
      currentProduct: null,
      amount: 1
    }
  },
  computed: {
    totalAmount() {
      if (!this.currentProduct) {
        return '0.00'
      }
      return (this.currentProduct.productPrice * this.amount).toFixed(2)
    }
  },
  methods: {
    loadData() {
      let _this = this
      _this.loading = true
      _this.$axios({
        url: 'shop/products',
        method: 'get',
        params: _this.pageData
      }).then(res => {
        if (res.data.status === 200) {
          _this.tableData = res.data.data.records
          _this.total = res.data.data.total
        } else {
          _this.$message.error(res.data.msg)
        }
      }).catch(() => {
        _this.$message.error('获取商品失败')
      }).then(() => {
        _this.loading = false
      })
    },
    search() {
      this.pageData.page = 1
      this.loadData()
    },
    handlePageChange(page) {
      this.pageData.page = page
      this.loadData()
    },
    openBuy(product) {
      this.currentProduct = product
      this.amount = 1
      this.buyVisible = true
    },
    addCart(product) {
      let _this = this
      _this.$axios({
        url: 'shop/cart',
        method: 'post',
        params: {
          productId: product.productId,
          amount: 1
        }
      }).then(res => {
        if (res.data.status === 200) {
          _this.$message.success(res.data.msg)
        } else {
          _this.$message.error(res.data.msg)
        }
      }).catch(() => {
        _this.$message.error('加入购物车失败')
      })
    },
    submitBuy() {
      let _this = this
      if (!_this.currentProduct) {
        return
      }
      _this.buying = true
      _this.$axios({
        url: 'shop/buy',
        method: 'post',
        params: {
          productId: _this.currentProduct.productId,
          amount: _this.amount
        }
      }).then(res => {
        if (res.data.status === 200) {
          _this.buyVisible = false
          _this.$router.push({
            path: '/front/pay',
            query: { outTradeNo: res.data.data.outTradeNo }
          })
        } else {
          _this.$message.error(res.data.msg)
        }
      }).catch(() => {
        _this.$message.error('下单失败')
      }).then(() => {
        _this.buying = false
      })
    }
  },
  created() {
    if (!sessionStorage.getItem('loginBackUserToken')) {
      this.$router.replace('/back/login')
      return
    }
    this.loadData()
  }
}
</script>

<style scoped>
.mall-page {
  min-height: 100vh;
  background-color: #f5f6fa;
}
.mall-body {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 16px 40px;
}
.toolbar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}
.search-input {
  width: 280px;
  margin-right: 12px;
}
.product-wrap {
  min-height: 240px;
}
.product-card {
  margin-bottom: 16px;
  text-align: center;
}
.thumb {
  width: 100%;
  height: 120px;
  line-height: 120px;
  font-size: 40px;
  font-weight: 600;
  color: #112346;
  background-color: #e8eef7;
  border-radius: 6px;
}
.name {
  margin-top: 12px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.price {
  margin-top: 6px;
  font-size: 18px;
  font-weight: 600;
  color: #e6463a;
}
.rate {
  margin-top: 4px;
  display: flex;
  justify-content: center;
}
.stock {
  margin: 6px 0 10px;
  font-size: 13px;
  color: #909399;
}
.actions {
  display: flex;
}
.act-btn {
  flex: 1;
  padding-left: 0;
  padding-right: 0;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 8px;
}
.confirm-box {
  padding: 0 4px;
}
.confirm-line {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
  font-size: 14px;
  color: #606266;
}
.confirm-line.total {
  border-bottom: none;
  font-size: 16px;
  color: #e6463a;
}
</style>
