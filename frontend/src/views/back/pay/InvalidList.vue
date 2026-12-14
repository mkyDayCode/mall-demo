<template>
  <div>
    <!--    搜索框-->
    <el-form :inline="true" :model="pageData" class="demo-form-inline">
      <el-form-item label="搜索支付信息">
        <el-input v-model="pageData.param" placeholder="请输入购买人或商品名称"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="selectPay" icon="el-icon-search"></el-button>
      </el-form-item>
    </el-form>
<!--    表格-->
    <el-table
      :data="tableData"
      border
      style="width: 100%">
      <el-table-column
        prop="payId"
        label="编号"
        align="center"
        width="130">
      </el-table-column>
      <el-table-column
        prop="outTradeNo"
        label="商户订单号"
        align="center"
        width="130">
      </el-table-column>
      <el-table-column
        prop="tradeNo"
        label="支付宝交易号"
        align="center"
        width="130">
      </el-table-column>
      <el-table-column
        prop="productName"
        label="商品名称"
        align="center"
        width="130">
      </el-table-column>
      <el-table-column
        prop="totalAmount"
        label="商品总价格"
        align="center"
        width="130">
      </el-table-column>
      <el-table-column
        prop="username"
        label="购买人"
        align="center"
        width="130">
      </el-table-column>
      <el-table-column
        prop="createTime"
        label="支付时间"
        align="center"
        width="160">
      </el-table-column>
      <el-table-column
        label="状态"
        align="center"
        width="120">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.payState"
            active-color="#13ce66"
            inactive-color="#ff4949"
            :active-value=0
            :inactive-value=1
            @change="enablePay(scope.row.payId,scope.row.outTradeNo)">

          </el-switch>
        </template>
      </el-table-column>
      <el-table-column
        fixed="right"
        label="操作"
        align="center"
        width="130">
        <template slot-scope="scope">
          <el-button @click="deletePay(scope.row.payId,scope.row.outTradeNo)" type="danger" size="small" icon=el-icon-delete></el-button>
        </template>
      </el-table-column>
    </el-table>
    <!--    分页-->
    <div class="block">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageData.page"
        :page-sizes="[5, 10, 15, 20]"
        :page-size="pageData.size"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </div>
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
          param: null,
        },
        total: 0,
      }
    },
    methods: {
      loadTableData() {
        let _this = this;
        _this.$axios({
          url: 'pay/invalidList',
          method: 'get',
          params: _this.pageData,
        }).then(res => {
          _this.tableData = res.data.data.records;
          _this.total = res.data.data.total;

        }).catch(error => {
          console.log(error);
          _this.$message.error('logout table data error');
        });
      },
      enablePay(payId,outTradeNo){
        let _this=this;
        this.$confirm('此操作将启用'+outTradeNo+', 是否继续?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
          center: true
        }).then(() => {
          this.$axios({
            url:'pay/enablePay/'+payId,
            method: 'get'
          }).then(res => {
            if (res.data.status === 200) {
              _this.$message.success(res.data.msg);
              setTimeout(() => {
                //对应path属性的值
                _this.loadTableData();
              }, 500);
            } else {
              _this.$message.error(res.data.msg);
            }
        }).catch(error => {
            console.log(error);
            _this.$message.error('enable pay error');
          }).catch(error => {
            _this.loadTableData();
          })
        });

      },
      //新加参数
      deletePay(payId,outTradeNo) {
        let _this=this;
        this.$confirm('此操作将删除'+outTradeNo+', 是否继续?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        }).then(() => {
          this.$axios({
            url:'pay/deletePay/'+payId,
            method: 'delete'
          }).then(res=> {
            if (res.data.status === 200) {
              _this.$message.success(res.data.msg);
              setTimeout(() => {
                //对应path属性的值
                _this.loadTableData();
              }, 500);
            } else {
              _this.$message.error(res.data.msg);
            }
          }).catch(error => {
            console.log(error);
            _this.$message.error('delete pay error');
          }).catch(error => {
            _this.loadTableData();
          })
        });
      },
      handleSizeChange(val) {
        this.pageData.size=val;
        this.loadTableData();
      },
      handleCurrentChange(val) {
        this.pageData.page=val;
        this.loadTableData();
      },
      selectPay(){
        this.pageData.page=1;
        this.loadTableData();
      }

    },
    created() {
      this.loadTableData();
    }
  }
</script>

<style scoped>

</style>
