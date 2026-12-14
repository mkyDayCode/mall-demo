<template>
  <div>
    <!--    搜索框-->
    <center>
      <el-form :inline="true" :model="pageData" class="demo-form-inline">
        <el-form-item label="搜索商品">
          <el-input v-model="pageData.param" placeholder="请输入查询用户名"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="selectBlackProduct" icon="el-icon-search"></el-button>
        </el-form-item>
      </el-form>
    </center>
    <!--    表格-->
    <el-table
      :data="tableData"
      border
      style="width: 100%">
      <!--      获取序号-->
      <el-table-column
        type="index"
        label="序号"
        width="60"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="productId"
        label="ID"
        width="60"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="productName"
        label="商品名"
        width="150"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="productPrice"
        label="价格（元）"
        width="150"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="ratingScore"
        label="评分"
        align="center"
        width="100">
      </el-table-column>
      <el-table-column
        prop="stockQuantity"
        label="数量"
        align="center"
        width="150">
      </el-table-column>
      <el-table-column
        prop="productState"
        label="状态"
        align="center"
        width="150">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.productState"
            active-color="#13ce66"
            inactive-color="#ff4949"
            :active-value=0
            :inactive-value=1
            @change="enableProduct(scope.row.productId, scope.row.productName)">
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column
        label="操作"
        align="center">
        <template slot-scope="scope">
          <el-button @click="deleteProduct(scope.row.productId, scope.row.productName)" type="danger" size="small" icon="el-icon-delete"></el-button>
        </template>
      </el-table-column>

    </el-table>
    <center>
      <div class="block">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pageData.page"
          :page-sizes="[3, 5, 8]"
          :page-size="pageData.size"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </center>

  </div>
</template>

<script>
export default {
  data() {
    return {
      tableData: [],
      pageData: {
        page: 1,
        size: 5,
        param: null
      },
      total: 0,


    }
  },
  methods: {
    loadTableData() {
      let _this = this
      _this.$axios({
        url: 'product/findBlackProductList',
        method: 'get',
        params: _this.pageData
      }).then(res => {
        _this.tableData = res.data.data.records
        _this.total = res.data.data.total
      }).catch(error => {
        console.log(error)
        _this.$message.error('获取数据失败')
      })
    },
    enableProduct(productId, productName) {
      let _this = this;
      _this.$confirm("此操作将启用" + productName + "是否继续?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        _this.$axios({
          url: 'product/enableProduct/' + productId,
          method: 'get'
        }).then(res => {
          if (res.data.status === 200) {
            _this.$message.success(res.data.msg)
            setTimeout(() => {
              _this.loadTableData()
            }, 500)
          } else {
            _this.$message.error(res.data.msg)
          }
        })
      }).catch(error => {
        console.log(error)
        _this.$message.error('enable product error');
      }).catch(() => {
          _this.loadTableData();
        }
      );
    },
    deleteProduct(productId, productName) {
      let _this = this;
      _this.$confirm("此操作将删除" + productName + "是否继续?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        _this.$axios({
          url: 'product/deleteProduct/' + productId,
          method: 'delete'
        }).then(res => {
          if (res.data.status === 200) {
            _this.$message.success(res.data.msg)
            setTimeout(() => {
              _this.loadTableData()
            }, 500)
          } else {
            _this.$message.error(res.data.msg)
          }
        })
      }).catch(error => {
        console.log(error)
        _this.$message.error('delete user error');
      }).catch(() => {
          _this.loadTableData();
        }
      );
    },
    handleSizeChange(val) {
      this.pageData.size = val;
      this.loadTableData();
    },
    handleCurrentChange(val) {
      this.pageData.page = val;
      this.loadTableData();
    },
    selectBlackProduct() {
      this.pageData.page = 1
      this.loadTableData()
    },
  },

  created() {
    this.loadTableData()
  }
}
</script>

<style scoped>

</style>
