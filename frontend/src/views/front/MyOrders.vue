<template>
  <div class="orders-page">
    <front-header active="orders"></front-header>

    <div class="orders-body">
      <el-card shadow="never">
        <div slot="header" class="card-title">我的订单</div>

        <el-table v-loading="loading" :data="tableData" border style="width: 100%">
          <el-table-column prop="outTradeNo" label="订单号" width="170" align="center"></el-table-column>
          <el-table-column prop="productName" label="商品" align="center"></el-table-column>
          <el-table-column prop="itemCount" label="件数" width="90" align="center"></el-table-column>
          <el-table-column label="总价" width="130" align="center">
            <template slot-scope="scope">¥ {{ money(scope.row.totalAmount) }}</template>
          </el-table-column>
          <el-table-column prop="createTime" label="下单时间" width="180" align="center"></el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template slot-scope="scope">
              <el-tag :type="stateTag(scope.row.orderState)" size="small">
                {{ stateText(scope.row.orderState) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="170" align="center">
            <template slot-scope="scope">
              <template v-if="scope.row.orderState === 0">
                <el-button type="danger" size="mini" @click="goPay(scope.row)">去支付</el-button>
                <el-button size="mini" @click="cancel(scope.row)">取消</el-button>
              </template>
              <span v-else class="done">{{ scope.row.orderState === 1 ? '已完成' : '已关闭' }}</span>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="!loading && tableData.length === 0" description="还没有订单，去挑一件吧"></el-empty>

        <div class="pager">
          <el-pagination
            background
            layout="total, prev, pager, next"
            :total="totalCount"
            :page-size="pageData.size"
            :current-page="pageData.page"
            @current-change="handlePageChange"></el-pagination>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import FrontHeader from '@/components/FrontHeader'

export default {
  name: 'MyOrders',
  components: { FrontHeader },
  data() {
    return {
      loading: false,
      tableData: [],
      totalCount: 0,
      pageData: {
        page: 1,
        size: 5
      }
    }
  },
  methods: {
    money(value) {
      return Number(value || 0).toFixed(2)
    },
    stateText(state) {
      if (state === 1) {
        return '已支付'
      }
      if (state === 2) {
        return '已取消'
      }
      return '待支付'
    },
    stateTag(state) {
      if (state === 1) {
        return 'success'
      }
      if (state === 2) {
        return 'info'
      }
      return 'warning'
    },
    loadData() {
      let _this = this
      _this.loading = true
      _this.$axios({
        url: 'shop/myOrders',
        method: 'get',
        params: _this.pageData
      }).then(res => {
        if (res.data.status === 200) {
          _this.tableData = res.data.data.records
          _this.totalCount = res.data.data.total
        } else {
          _this.$message.error(res.data.msg)
        }
      }).catch(() => {
        _this.$message.error('获取订单失败')
      }).then(() => {
        _this.loading = false
      })
    },
    handlePageChange(page) {
      this.pageData.page = page
      this.loadData()
    },
    goPay(row) {
      this.$router.push({
        path: '/front/pay',
        query: { outTradeNo: row.outTradeNo }
      })
    },
    cancel(row) {
      let _this = this
      _this.$confirm('确定取消这笔订单吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '再想想',
        type: 'warning'
      }).then(() => {
        _this.$axios({
          url: 'shop/order/cancel',
          method: 'post',
          params: { outTradeNo: row.outTradeNo }
        }).then(res => {
          if (res.data.status === 200) {
            _this.$message.success(res.data.msg)
            _this.loadData()
          } else {
            _this.$message.error(res.data.msg)
          }
        }).catch(() => {
          _this.$message.error('取消失败')
        })
      }).catch(() => {})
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
.orders-page {
  min-height: 100vh;
  background-color: #f5f6fa;
}
.orders-body {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 16px 40px;
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
.done {
  font-size: 13px;
  color: #909399;
}
</style>
