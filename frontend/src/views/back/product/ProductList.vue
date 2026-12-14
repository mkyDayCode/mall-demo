<template>
  <div>
    <!--    搜索框-->
    <center>
      <el-form :inline="true" :model="pageData" class="demo-form-inline">
        <el-form-item label="搜索商品">
          <el-input v-model="pageData.param" placeholder="请输入查询商品名"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="selectProduct" icon="el-icon-search"></el-button>
        </el-form-item>
      </el-form>
    </center>
    <!--    新增商品按钮-->
    <el-button type="primary" @click="dialogFormVisibleAdd = true">新增商品</el-button>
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
        width="200"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="productPrice"
        label="价格（元）"
        width="200"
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
        width="200">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.productState"
            active-color="#13ce66"
            inactive-color="#ff4949"
            :active-value=0
            :inactive-value=1
            @change="disabledProduct(scope.row.productId, scope.row.productName)">
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column
        label="操作"
        align="center">
        <template slot-scope="scope">
          <el-button @click="deleteProduct(scope.row.productId, scope.row.productName)" type="danger" size="small" icon="el-icon-delete"></el-button>
          <el-button  @click="openUpdateWindow(scope.row.productId, scope.row.productName, scope.row.productPrice, scope.row.ratingScore, scope.row.stockQuantity, scope.row.productState)" type="primary" size="small" icon="el-icon-edit" ></el-button>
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

    <!--    修改弹窗-->
    <el-dialog title="修改商品" :visible.sync="dialogFormVisibleUpdate">
      <el-form :model="updateProduct">
        <el-form-item label="ID" :label-width="formLabelWidth">
          <el-input v-model="updateProduct.productId" autocomplete="off" disabled></el-input>
        </el-form-item>
        <el-form-item label="名称" :label-width="formLabelWidth">
          <el-input v-model="updateProduct.productName" autocomplete="off" ></el-input>
        </el-form-item>
        <el-form-item label="价格" :label-width="formLabelWidth">
          <el-input v-model="updateProduct.productPrice" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="评分" :label-width="formLabelWidth">
          <el-input v-model="updateProduct.ratingScore" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="库存" :label-width="formLabelWidth">
          <el-input v-model="updateProduct.stockQuantity" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="状态" :label-width="formLabelWidth">
          <el-input v-model="updateProduct.productState" autocomplete="off" disabled></el-input>
        </el-form-item>
      </el-form>
      <center>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogFormVisibleUpdate = false">取 消</el-button>
          <el-button type="primary" @click="updateTheProduct">确 定</el-button>
        </div>
      </center>
    </el-dialog>

<!--    新增商品-->
    <!--    新增弹窗-->
    <el-dialog title="新增商品" :visible.sync="dialogFormVisibleAdd">
      <el-form :model="addProduct">
        <el-form-item label="名称" :label-width="formLabelWidth">
          <el-input v-model="addProduct.productName" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="价格" :label-width="formLabelWidth">
          <el-input v-model="addProduct.productPrice" autocomplete="off" type="number"></el-input>
        </el-form-item>
        <el-form-item label="评分" :label-width="formLabelWidth">
          <el-input v-model="addProduct.ratingScore" autocomplete="off" type="number"></el-input>
        </el-form-item>
        <el-form-item label="数量" :label-width="formLabelWidth">
          <el-input v-model="addProduct.stockQuantity" autocomplete="off" type="number"></el-input>
        </el-form-item>
        <el-form-item label="状态" :label-width="formLabelWidth">
          <el-input v-model="addProduct.productState" autocomplete="off" disabled></el-input>
        </el-form-item>
      </el-form>
      <center>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogFormVisibleAdd = false">取 消</el-button>
          <el-button type="primary" @click="addTheProduct">确 定</el-button>
        </div>
      </center>

    </el-dialog>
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
      updateProduct: {
        productId: 0,
        productName: null,
        productPrice: 0,
        ratingScore: 0,
        stockQuantity: 0,
        productState: 0
      },
      dialogFormVisibleUpdate: false,
      dialogFormVisibleAdd: false,
      addProduct: {
        productName: null,
        productPrice: 0,
        ratingScore: 0,
        stockQuantity: 0,
        productState: 0
      },
      formLabelWidth: '120px'
    }
  },
  methods: {
    loadTableData() {
      let _this = this
      _this.$axios({
        url: 'product/findProducts',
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
    disabledProduct(productId, productName) {
      let _this = this;
      _this.$confirm("此操作将禁用" + productName + "是否继续?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        _this.$axios({
          url: 'product/disabledProduct/' + productId,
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
        _this.$message.error('disabled user error');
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
    openUpdateWindow(productId, productName, productPrice, ratingScore, stockQuantity, productState) {
      this.updateProduct = {
        productId: productId,
        productName: productName,
        productPrice: productPrice,
        ratingScore: ratingScore,
        stockQuantity: stockQuantity,
        productState: productState
      }

      this.dialogFormVisibleUpdate = true
    },
    updateTheProduct() {
      let _this = this
      let updateData = _this.updateProduct
      _this.$axios({
        url: 'product/updateProduct',
        method: 'put',
        data: JSON.stringify(updateData)
      }).then(res => {
        if (res.data.status === 200) {
          _this.$message.success(res.data.msg)
          _this.dialogFormVisibleUpdate = false
          setTimeout(() => {
            _this.dialogFormVisibleUpdate = false
            _this.loadTableData()
          }, 500)
       } else {
          _this.$message.error(res.data.msg)
       }
     }).catch(error => {
       console.log(error)
       _this.$message.error('update product error')
      })
    },
    addTheProduct() {
      let _this = this
      let addData = _this.addProduct
      _this.$axios({
        url: 'product/addProduct',
        method: 'post',
        data: JSON.stringify(addData)
      }).then(res => {
        if (res.data.status === 200) {
          _this.$message.success(res.data.msg)
          _this.dialogFormVisibleAdd = false
          setTimeout(() => {
            _this.dialogFormVisibleAdd = false
            _this.loadTableData()
          }, 500)
        } else {
          _this.$message.error(res.data.msg)
        }
      }).catch(error => {
        console.log(error)
        _this.$message.error('add product error')
      })
    },
    handleSizeChange(val) {
      this.pageData.size = val;
      this.loadTableData();
    },
    handleCurrentChange(val) {
      this.pageData.page = val;
      this.loadTableData();
    },
    selectProduct() {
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
