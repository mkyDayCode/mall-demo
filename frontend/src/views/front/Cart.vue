<template>
  <div class="cart-page">
    <front-header active="cart"></front-header>

    <div class="cart-body">
      <el-card shadow="never">
        <div slot="header" class="card-title">我的购物车</div>

        <el-table
          v-loading="loading"
          :data="tableData"
          border
          style="width: 100%"
          @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="55" align="center"></el-table-column>
          <el-table-column prop="productName" label="商品" align="center"></el-table-column>
          <el-table-column label="单价" width="120" align="center">
            <template slot-scope="scope">¥ {{ money(scope.row.productPrice) }}</template>
          </el-table-column>
          <el-table-column label="数量" width="170" align="center">
            <template slot-scope="scope">
              <el-input-number
                v-model="scope.row.productNum"
                :min="1"
                :max="999"
                size="small"
                @change="changeNum(scope.row)"></el-input-number>
            </template>
          </el-table-column>
          <el-table-column label="小计" width="130" align="center">
            <template slot-scope="scope">
              <span class="subtotal">¥ {{ subtotal(scope.row) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="加入时间" width="180" align="center"></el-table-column>
          <el-table-column label="操作" width="110" align="center">
            <template slot-scope="scope">
              <el-button size="mini" @click="remove(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="!loading && tableData.length === 0" description="购物车还是空的，去挑一件吧"></el-empty>

        <div v-if="tableData.length > 0" class="summary">
          <span>已选 <b>{{ selectedCount }}</b> 件，合计：<b class="total">¥ {{ selectedAmount }}</b></span>
          <el-button
            type="danger"
            :disabled="selected.length === 0"
            :loading="checking"
            @click="checkout">结算已选商品</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import FrontHeader from '@/components/FrontHeader'

export default {
  name: 'Cart',
  components: { FrontHeader },
  data() {
    return {
      loading: false,
      checking: false,
      tableData: [],
      selected: []
    }
  },
  computed: {
    selectedCount() {
      let total = 0
      this.selected.forEach(row => {
        total += Number(row.productNum)
      })
      return total
    },
    selectedAmount() {
      let total = 0
      this.selected.forEach(row => {
        total += Number(row.productPrice) * Number(row.productNum)
      })
      return total.toFixed(2)
    }
  },
  methods: {
    money(value) {
      return Number(value || 0).toFixed(2)
    },
    subtotal(row) {
      return (Number(row.productPrice) * Number(row.productNum)).toFixed(2)
    },
    handleSelectionChange(rows) {
      this.selected = rows
    },
    loadData() {
      let _this = this
      _this.loading = true
      _this.$axios({
        url: 'shop/cart',
        method: 'get'
      }).then(res => {
        if (res.data.status === 200) {
          _this.tableData = res.data.data.records
        } else {
          _this.$message.error(res.data.msg)
        }
      }).catch(() => {
        _this.$message.error('获取购物车失败')
      }).then(() => {
        _this.loading = false
      })
    },
    changeNum(row) {
      let _this = this
      _this.$axios({
        url: 'shop/cart',
        method: 'put',
        params: {
          cartId: row.cartId,
          amount: row.productNum
        }
      }).then(res => {
        if (res.data.status !== 200) {
          _this.$message.error(res.data.msg)
        }
        _this.loadData()
      }).catch(() => {
        _this.$message.error('更新数量失败')
        _this.loadData()
      })
    },
    remove(row) {
      let _this = this
      _this.$confirm('确定把「' + row.productName + '」移出购物车吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        _this.$axios({
          url: 'shop/cart/' + row.cartId,
          method: 'delete'
        }).then(res => {
          if (res.data.status === 200) {
            _this.$message.success(res.data.msg)
            _this.loadData()
          } else {
            _this.$message.error(res.data.msg)
          }
        }).catch(() => {
          _this.$message.error('删除失败')
        })
      }).catch(() => {})
    },
    checkout() {
      let _this = this
      if (_this.selected.length === 0) {
        _this.$message.warning('请先勾选要结算的商品')
        return
      }
      // 多个 cartId 用逗号拼成一个参数，后端一次事务里生成同一订单号下的多条明细
      let ids = _this.selected.map(row => row.cartId).join(',')
      _this.checking = true
      _this.$axios({
        url: 'shop/cart/checkout',
        method: 'post',
        params: { cartIds: ids }
      }).then(res => {
        if (res.data.status === 200) {
          _this.$router.push({
            path: '/front/pay',
            query: { outTradeNo: res.data.data.outTradeNo }
          })
        } else {
          _this.$message.error(res.data.msg)
          _this.loadData()
        }
      }).catch(() => {
        _this.$message.error('结算失败')
      }).then(() => {
        _this.checking = false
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
.cart-page {
  min-height: 100vh;
  background-color: #f5f6fa;
}
.cart-body {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 16px 40px;
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.subtotal {
  color: #e6463a;
  font-weight: 600;
}
.summary {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: 20px;
  font-size: 14px;
  color: #606266;
}
.summary .el-button {
  margin-left: 24px;
}
.total {
  font-size: 20px;
  color: #e6463a;
}
</style>
